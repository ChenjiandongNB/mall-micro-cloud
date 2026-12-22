# 商城学习进度

## 下次从这里开始

**用户模块 · BCrypt 密码校验**。先看 [UserInfoServiceImpl.validate](mall-services/mall-user-service/src/main/java/com/example/mall/user/service/impl/UserInfoServiceImpl.java) 中的 `BCrypt.checkpw(password, userInfo.getPassword())`。下次第一问是「同一个密码用 BCrypt 处理两次，结果可能不同，登录时怎么判断密码对不对？」先解释这两个参数分别从哪里来，再讲盐和密码哈希。后续再看登录日志 `@Login4j` 和 AOP。

在公司先读代码、做小范围练习和独立单测。一次只讲一个问题，结合几行实际代码，先让学习者用自己的话复述。除非主动要求复习，不用重新讲项目介绍或从购物车第一问开始。

## 2026-12-23 购物车、网关与 JWT 续期交接

### 已学习和能复述的内容

- **购物车**。能解释同一用户按 SKU 合并加购，主键唯一仍可能丢失更新。数量原来是 2，两个请求各加 1，先查后写可能只得到 3。MongoDB 单文档 `$inc`、批量查询和数据归属校验是待改进项，本次没改购物车。
- **登录与网关**。能复述登录响应头返回 Token、后续请求头携带 Token、网关解析用户 ID 后核对 Redis 中当前凭证的过程。理解白名单、JWT 签名与过期、退出登录和新登录替换旧凭证。网关转发和 Feign 新建请求要分开理解，后者由 [HeaderInterceptor](mall-api/src/main/java/com/example/mall/api/interceptor/HeaderInterceptor.java) 复制允许的请求头。
- **续期并发**。三个请求带着同一个旧 Token 通过认证后，写 Redis 的顺序和前端收到响应的顺序可能不同。仅在 Redis 中更新成功的请求才能返回新 Token。

### 本次改动和验证范围

- [JwtUtil](mall-common/src/main/java/com/example/mall/common/util/JwtUtil.java) 给每次签发的 JWT 设置独立的 `jti`，避免同一秒内签发相同凭证。`renewTokenIfCurrent` 用 Lua 原子比较旧 Token 并替换新值，同时设置毫秒有效期。登录仍通过 `createTokenAndStore` 创建会话。
- [AuthGatewayFilterFactory](mall-gateway/src/main/java/com/example/mall/filter/AuthGatewayFilterFactory.java) 在提交成功响应前尝试续期。未更新成功时不下发新凭证。复习时依次看 `beforeCommit`、`renewTokenIfCurrent`、`redisTemplate.execute`，用一个旧值和三个候选新值解释 `KEYS[1]` 与 `ARGV[1..3]`。
- [网关测试](mall-gateway/src/test/java/com/example/mall/filter/AuthGatewayFilterFactoryTest.java) 的 6 个模拟用例通过，覆盖三个请求竞争、退出、重新登录、Redis 异常、非成功响应和登录白名单。测试使用实际序列化器和模拟 Redis 连接，没有执行真实 Redis Lua。另用前端请求脚本模拟 6 种响应顺序，下一次请求均带上唯一返回的新凭证。前端脚本不在本仓库。
- **回家待测**。获准后用隔离的 Redis 和测试账号，让三个携带同一凭证的请求都先通过认证，再并发完成。确认只有一个响应带新 Token，Redis 值和前端下一次请求一致，并检查 TTL。还要验证续期前退出或重新登录时旧请求不能覆盖新状态。响应丢失、旧请求在更新后才抵达仍是待处理的边界情况。购物车按下方用例另测，不把以上模拟测试当作真实联调结果。

## 2026-12-21 购物车学习交接

### 能独立讲清的内容

- **单个加购。** 已口头复述单条加购中的查旧、累加和写回。复习时从 [CartController.addToCar(Cart)](mall-services/mall-cart-service/src/main/java/com/example/mall/cart/controller/CartController.java) 跟到 [CartServiceImpl.addToCart(Cart)](mall-services/mall-cart-service/src/main/java/com/example/mall/cart/service/impl/CartServiceImpl.java)。用户 ID 和 SKU ID 拼成同一条购物车记录的主键。再次加购先用 `findById` 查旧记录，数量相加后用 `save` 写回。能解释为什么同一用户加同一 SKU 只保留一条记录。
- **批量查询思路。** 已主动指出 `forEach` 里逐条查库的问题，能提出收集 ID、一次查回已有记录、按 ID 匹配再累加。能判断 `HashMap` 同一个键再次 `put` 会覆盖旧值。还没有独立实现或测试优化方案。
- **用户身份。** 能举例说明请求体里的 `userId` 可被改成别人的 ID。后续读登录和网关时，再追踪用户身份如何传到业务服务。

### 需要复习和验证的内容

- **按代码走一遍。** 已看过批量加购、`page` 和 `list`。复习 `map(Cart::getId)` 取出的值、`id` 与 `user_id` 的区别、分页总数与当前页条数，以及 [JsonUtils.toList](mall-common/src/main/java/com/example/mall/common/util/JsonUtils.java) 如何把实体列表转成 DTO 列表。
- **并发与批量写入。** 主键唯一仍可能丢失数量更新。现有批量加购逐条 `findById`，再按 ID 批量 `remove` 和 `insertAll`。删除后插入失败有丢数据风险。批量查库、用 Map 匹配及原子累加都只讨论过，业务代码保持原样。
- **下单后清车。** 已定位订单发消息和消费者调用购物车删除接口的代码。首次删除失败时，30 秒去重键会不会拦住重试，留到消息消费部分验证。
- **回家先测。** 在获准使用的隔离环境里，用下表的同一组数据验证顺序加购，再测两次并发加购。此次仅核对代码和口头回答，没有调用接口、连接数据库或做并发测试。

## 购物车复盘用例

此前已区分品牌、SPU 和 SKU。能算出两款手机各有 3 × 2 和 4 × 3 种组合时，共有 2 个 SPU、18 个 SKU。

用户编号是字符串 `"1"`。同一 SPU 下，黑色款 SKU 为 `"101"`，白色款为 `"102"`。以下都是模拟输入和预期结果。

| 顺序 | 用户动作 | 看哪个变量 | 预期数据 |
| --- | --- | --- | --- |
| 1 | 黑色款加 2 件 | `cart.getId()`、`old` | ID 为 `1-101`。首次没有旧记录，数量为 2 |
| 2 | 黑色款再加 1 件 | `old.getQuantity()`、`cart.getQuantity()` | 同一条记录变为 3 件 |
| 3 | 白色款加 1 件 | 比较两次生成的 ID | 新记录 `1-102` 为 1 件，黑色仍为 3 件 |

对照 [Cart.java](mall-services/mall-cart-service/src/main/java/com/example/mall/cart/domain/entity/Cart.java) 找 `@Document`、`@Id`、`@Field`。这里的购物车存在 MongoDB 的 `cart` 集合里。分清购物车文档 ID、SKU ID、想买的数量 `quantity` 和商品库存 `num`。商品表映射见 [SpuInfo](mall-services/mall-product-service/src/main/java/com/example/mall/product/domain/entity/SpuInfo.java) 和 [SkuInfo](mall-services/mall-product-service/src/main/java/com/example/mall/product/domain/entity/SkuInfo.java)。

**复述进度。** 已能解释第二次加购时数量从 2 变成 3 的过程。面试时再追问「起始数量为 2，两个请求同时各加 1，为什么最后可能只看到 3？」先画读写顺序，之后再讨论原子更新。

## 后续阅读顺序与面试重点

| 业务 | 从哪段代码读 | 结合代码回答的面试问题 |
| --- | --- | --- |
| 普通下单 | [OrderCreateDTO](mall-api/src/main/java/com/example/mall/api/order/dto/OrderCreateDTO.java) → [OrderServiceImpl.create](mall-services/mall-order-service/src/main/java/com/example/mall/order/service/impl/OrderServiceImpl.java) | 明细和购物车 ID 分别在哪传入？为什么用 `Map<Long, Integer>`？把 `Collectors.toMap` 换成普通循环，重复 SKU 会怎样？ |
| 扣减商品库存 | [SkuInfoFeignClient](mall-api/src/main/java/com/example/mall/api/product/SkuInfoFeignClient.java) → [SkuInfoServiceImpl.decreaseStock](mall-services/mall-product-service/src/main/java/com/example/mall/product/service/impl/SkuInfoServiceImpl.java) | Feign 跨了哪个服务？先查再写有什么并发风险？事务回滚和防超卖各需要什么条件？ |
| 下单后清车与取消回库 | [MessageSendServiceImpl](mall-services/mall-order-service/src/main/java/com/example/mall/order/service/impl/MessageSendServiceImpl.java) → [DeleteCartHandler](mall-services/mall-consumer-service/src/main/java/com/example/mall/consumer/handler/DeleteCartHandler.java)。另看 `OrderServiceImpl.removeById` | 清车为什么走消息？消费失败后怎么重试？取消时如何拿到原 SKU 和数量？重复取消是否重复回库？ |
| 秒杀与异步同步 | [ProductServiceImpl.decreaseStock](mall-services/mall-seckill-service/src/main/java/com/example/mall/seckill/service/impl/ProductServiceImpl.java) → [StockSyncHandler.stockSyncInput](mall-services/mall-consumer-service/src/main/java/com/example/mall/consumer/handler/StockSyncHandler.java) → [SeckillGoodsServiceImpl.decreaseDbStock](mall-services/mall-seckill-service/src/main/java/com/example/mall/seckill/service/impl/SeckillGoodsServiceImpl.java) | 锁按什么粒度建立？Redis 扣了几件？消息携带几件？如何区分同一消息重投和两笔内容相同的购买？ |

一次只推进一行。先把普通交易讲通，再单独学秒杀。候选项目亮点是跨服务库存扣减和回库、消息清车、秒杀库存同步。面试时用「业务风险 → 自己负责的代码 → 方案取舍 → 验证证据 → 剩余限制」来讲，只写本人确实做过的部分。

## 回家待测清单

下表是验收目标，均未完成业务验证。每次记录使用的分支和提交、模拟输入、实际结果和能重复的步骤。不要直接在真实订单上测试。

- [ ] **先做购物车**。顺序执行上面三次加购，核对两条 MongoDB 记录的数量为 3 和 1，并核对商品库存未被加购扣减。再测试两个用户加同一 SKU 是否互相影响。
- [ ] **购物车并发修改**。起始数量 2，两个请求同时各加 1，预期 4。记录两个请求实际读取和写入的值，区分潜在风险与已复现问题。
- [ ] **下单与取消**。库存 10，购买 3，预期剩 7。核对订单、明细、购物车清理和取消后库存是否只恢复一次。模拟下单中途失败时核实跨服务回滚。
- [ ] **普通订单并发**。库存 10，两张不同订单各买 7，目标是仅一张成功且剩 3。重点检查先查库存、Java 计算、按 ID 写回这三个动作的顺序。
- [ ] **秒杀数量与消息重试**。先确认是否限购一件。若允许买 2 件，对比 Redis 的单次减一操作和消息里的 `quantity`。分别测重复投递、两笔相同内容的有效订单、首次消费中途失败。现有消费者用消息正文生成 60 秒去重键，结果需要逐项核实。

## 历史交接记录（c1aa29f）

- 本次保留已有的订单取消回库、秒杀库存同步、AI 搜索 Java 服务及相关配置改动。AI 搜索还需要独立的 Python 服务。已有实现的正确性留给上面的用例验证。
- 从 Git 暂存区导出独立副本，用 JDK 17、Maven 3.9.9 离线执行 `test-compile`，17 个模块均通过。此次使用兼容旧依赖来源名称的临时 Maven 设置，没有运行测试或连接业务服务。新电脑若缺少依赖，可先读代码。
- 下次交接时记录学到的类和方法、学习者能自己讲清的部分、还有疑问的地方、实际验证结果和下一道题。保留未测用例，方便换电脑继续。

## 换电脑时

直接打开含根 `pom.xml` 的 `mall-micro-cloud` 目录，先读 [AGENTS.md](AGENTS.md)。可对 Codex 说「继续学习，按进度先问我一道题」。代码阅读无需连接中间件。项目使用 JDK 17 和 Maven。依赖齐全时可用 `mvn -o test-compile` 离线编译主代码和测试代码，这一步不运行测试。

完整联调另需独立的 Nacos 配置和数据服务。不要在未核对连接目标时整套执行 Spring 集成测试。网关使用 `NACOS_SERVER_ADDR`、`SENTINEL_DASHBOARD`、`REDIS_HOST`、`REDIS_PASSWORD`、`JWT_SECRET_KEY`，AI 搜索服务使用 `NACOS_SERVER_ADDR`。环境值在运行机器上单独提供。仅拉取 Java 仓库无法还原运行环境。
