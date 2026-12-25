# 商城学习进度

## 下次从这里开始

**订单与库存 · 全局锁什么时候释放？** 张三和李四各下一笔订单，买的都是 SKU 101，各买 10 件。库存原有 100 件。张三的商品服务已经把库存改到 90 并提交本地事务，订单服务还没保存成功。假设两笔订单都正常加入 Seata AT，李四此时能提交对同一行库存的修改吗？先让学习者用自己的话说理由。

先看 [下单入口](mall-services/mall-order-service/src/main/java/com/example/mall/order/service/impl/OrderServiceImpl.java#L42) 和 [商品服务扣库存](mall-services/mall-product-service/src/main/java/com/example/mall/product/service/impl/SkuInfoServiceImpl.java#L58)。先区分本地提交和全局结束，再对照“下单中途失败”和“已下单但超时未付”分别由谁恢复库存。每次只讲一个问题。

## 2026-12-25 下单扣库存、RocketMQ 与 Seata AT

### 已能用自己的话讲清

- **下单顺序**。[创建订单](mall-services/mall-order-service/src/main/java/com/example/mall/order/service/impl/OrderServiceImpl.java#L58) 先通过 Feign 请求扣库存，再保存订单明细和主单，随后发送删除购物车和支付回查两条消息，最后返回支付所需的数据。能用最后一件商品被两个人下单的例子说明等付款后再扣库存的风险。
- **消息队列**。能解释异步、解耦、削峰。下单请求不用等消费者删除购物车。积压的消息仍要处理，增加消费者时也要考虑下游数据库的承载能力。能区分两笔内容相同的订单和同一笔操作的重复投递。
- **幂等与并发**。能指出先写 Redis 标记再执行业务时，进程中断会让后续重试误以为已经成功。能提出按 SKU ID 竞争同一把 Redis 锁的思路，并联想到回滚日志。Redis 加锁是讨论中的方案，商城普通下单的实现见下方源码。

### 仍需复述和验证

- **两种日志和两种锁**。InnoDB 的 undo log 可撤销未提交的本地修改。Seata AT 把修改前后的数据写入业务库的 `undo_log` 表，与本地修改一起提交。全局回滚时，分支校验当前值后用新的本地事务补偿。本地提交释放数据库行锁，AT 分支提交本地事务前要拿到全局锁，全局事务结束后才释放。当前只确认有 `@GlobalTransactional`，未验证运行时是否实际加入同一全局事务。
- **两种恢复库存的时机**。下单中途失败时关注全局回滚。已成功下单后，[支付回查消费者](mall-services/mall-consumer-service/src/main/java/com/example/mall/consumer/handler/OrderPaymentCallbackVerifyHandler.java#L63) 先查订单状态，再按需查支付结果。回查接口报错会抛异常。回查请求成功但结果非 `TRADE_SUCCESS` 时，代码调用 [removeById](mall-services/mall-order-service/src/main/java/com/example/mall/order/service/impl/OrderServiceImpl.java#L133)，先请求恢复库存再删除订单和明细。需验证重复处理时能否只恢复一次。
- **发送和消费分开判断**。[发送端](mall-services/mall-order-service/src/main/java/com/example/mall/order/service/impl/MessageSendServiceImpl.java#L24) 调用 `streamBridge.send`，两处都没有检查布尔返回值。[删除购物车消费者](mall-services/mall-consumer-service/src/main/java/com/example/mall/consumer/handler/DeleteCartHandler.java#L46) 先写 30 秒去重标记，再调用购物车服务并检查返回码，没有重新查询购物车。标记有效期内重试可能提前返回。消息表和定时补发只讨论了思路，未实施。
- **静态页复习**。已理解生成时按 SPU 汇集规格，同款 SKU 可以共用详情页链接。旧 HTML 中写入的 3999 元不会随数据库改价自动改变。前端是否使用该链接仍待实测。

### 回家待测

本次已用 JDK 17 和 Maven 编译通过 `mall-consumer-service` 及其依赖模块。未运行测试、启动服务或连接数据库。以下场景仅核对源码，回家后用隔离测试数据逐项验证。

- [ ] SKU 101 从 100 件开始，张三买 10 件。仅在测试环境模拟扣库存后保存订单失败，核对两个服务的全局事务 ID、订单和明细、库存是否恢复为 100。再让李四独立买 10 件并成功，预期最后剩 90 件。
- [ ] 另从 100 件开始，成功下单 10 件后不付款。观察支付回查触发时机、订单状态和库存。对同一订单重复回查，预期库存只恢复到 100，不能变成 110。
- [ ] 模拟首次删除购物车失败，在 30 秒内重试同一条消息，核对消费者是否再次调用购物车服务和购物车实际内容。

## 学到秒杀时再讲 · 库存同步可能漏扣（待复现）

- [ ] **进入秒杀模块时主动提醒，届时再讲怎么改。** [发送端](mall-services/mall-seckill-service/src/main/java/com/example/mall/seckill/service/impl/ProductServiceImpl.java#L125)只传活动 ID、SKU ID 和数量。[StockSyncHandler 第 38 行](mall-services/mall-consumer-service/src/main/java/com/example/mall/consumer/handler/StockSyncHandler.java#L38)用 `"stock:sync:" + body` 做 60 秒去重。两笔独立购买的消息正文完全相同时，第二笔可能被跳过，导致 MySQL 少扣库存。目前只核对了源码，未实测、未修改。
- **到时第一问**：同一个活动里，两个人各买一件相同 SKU，和同一笔购买的消息投递两次，库存分别应该扣几件？
- **回家验证**：两组测试各从 100 件开始。两笔购买应剩 98 件，检查是否出现 Redis 剩 98、MySQL 剩 99 的情况。同一笔购买重复投递应只扣一次，剩 99 件。

## 2026-12-24 商品分页、详情页静态化与 Nacos 实测

### 已能用自己的话讲清

- 筛选后有 23 个在售 SKU，每页 10 条，第 3 页的 `records` 有 3 条，`total` 仍是 23。[分页查询](mall-services/mall-product-service/src/main/java/com/example/mall/product/service/impl/ProductServiceImpl.java#L60) 用 `select` 选数据库字段，用 `ProductDTO` 定义接口字段。已认出 `Page` 实现了 `IPage`，复习了多态。
- 详情页按 SPU 展示一款手机的颜色、容量和所有 SKU，购物车按 SKU 记录用户选中的具体规格。[getBySpuId](mall-services/mall-product-service/src/main/java/com/example/mall/product/service/impl/ProductServiceImpl.java#L162) 返回一个详情对象，里面包含多个 SKU。[销售属性查询](mall-services/mall-product-service/src/main/java/com/example/mall/product/service/impl/SaleAttributeValueServiceImpl.java#L28) 一次查出该款的属性值，再按属性名分组、去重。

### 已核对的代码和运行结果

- **Nacos 实测**。商品服务启动后，`dev` 的配置快照已更新。查询注册中心确认 `public` 下有 1 个健康商品实例，`dev` 下有 0 个。[商品服务配置](mall-services/mall-product-service/src/main/resources/application.yml#L7) 指定了 `config.namespace`，未单独指定 `discovery.namespace`。网关按服务名查找实例，开发和生产环境需要分别隔离服务发现范围。
- **静态化只核对了源码**。[生成接口](mall-services/mall-product-service/src/main/java/com/example/mall/product/controller/PageController.java#L25) 接收 SPU ID，[生成方法](mall-services/mall-product-service/src/main/java/com/example/mall/product/service/impl/PageServiceImpl.java#L32) 用 Thymeleaf 把商品数据写入 HTML，经 Feign 上传到 OSS，再把[同一份页面地址写入该款的各个 SKU](mall-services/mall-product-service/src/main/java/com/example/mall/product/service/impl/SkuInfoServiceImpl.java#L41)。浏览器直接访问这份 HTML 时，可以免去每次浏览都重新查库组装公共详情的开销。尚未验证前端跳转、自动更新或实际性能收益。

### 回家待测

- [ ] 用测试商品生成一次详情页，核对同一 SPU 下各 SKU 的 `htmlUrl`。打开页面，观察浏览器网络请求，确认价格来自哪里。
- [ ] 只改测试商品价格，对比旧页面和重新生成的页面，核对列表指向的地址。再检查下单时后端如何确定应付价格。

## 2026-12-24 网关服务发现与商品筛选

### 已能用自己的话讲清

- **网关**。能判断同一服务名启动三份对应一个服务、三个实例，能说明轮询负责为一次请求选择一个实例。对照 [商品服务名](mall-services/mall-product-service/src/main/resources/application.yml#L5) 和 [网关路由](mall-gateway/src/main/resources/application.yml#L27)，区分商品服务向 Nacos 注册和网关按名称查找服务。
- **商品筛选**。能指出应按 SKU 价格筛选，读出 [价格条件](mall-services/mall-product-service/src/main/java/com/example/mall/product/service/impl/ProductServiceImpl.java#L127) 中的 `&&` 要求两个价格都非空。能解释为何三级分类优先，未传三级时才看二级、一级。
- **分类与集合**。能按一级 1 → 二级 2、5 → 三级 3、4、6、7 讲清查找顺序，并用多组商品合并为一个列表解释 `flatMap`。实际代码中合并的是三级分类 ID，随后给 SKU 查询添加 `category_id IN (...)`。能提出直接查 ID 或批量查子分类的思路。

### 复习时容易混淆的地方

- 三级分类共用一张 `category` 表，通过 `parent_id` 关联。SKU 的 `category_id` 表示所属分类，`spu_id` 表示所属款式。看 [listChildren](mall-services/mall-product-service/src/main/java/com/example/mall/product/service/impl/CategoryServiceImpl.java#L48) 和 [提取三级 ID](mall-services/mall-product-service/src/main/java/com/example/mall/product/service/impl/ProductServiceImpl.java#L139) 时，先用普通循环解释每个对象的值，再看 `map` 提取 ID、`flatMap` 合并多组 ID。
- **面试复习**。已能复述 BCrypt 从已保存的记录取盐再校验密码。用 MySQL 假设购物车例子讨论了普通快照读与加锁读，仍需区分单向等待和循环等待。实际购物车使用 MongoDB。

### 代码核对与回家待测

本次只读源码并更新学习记录。未改业务代码，未启动服务、连接数据库或实测以下场景。优化方案均待验证。

- [ ] 准备在售价为 1999、2499、2999 元的三个 SKU。筛选 2000～2600 元应只返回 2499 元。只传最低价 2000 或只传最高价 2600 时，应各返回两条。当前代码会跳过单边价格条件，可分别用 `ge`、`le` 处理。
- [ ] 分别按一级、二级、三级分类筛选，核对 SKU 归属。再选没有下级的二级分类，预期返回空列表。当前三级 ID 集合为空时会跳过分类条件，可能查出其他分类的商品。
- [ ] 查看一级分类查询的 SQL 次数。当前每个二级分类都会调用一次 `listChildren`，可比较批量按 `parent_id IN (...)` 查询的结果和次数。核对分页用例的当前页条数和总数。
- [ ] 在隔离环境注册三个同名商品服务实例，通过网关连续查询，核对 Nacos 实例列表和各实例收到的请求。轮询目前仅按本地依赖与配置推断。

## 2026-12-23 用户模块阶段复盘

用户模块的第一轮学习告一段落。先继续商品业务，待各模块学完后再统一复习和改进。算法只讨论了遍历、判断重复和时间复杂度的入门例子，暂不安排刷题。

### 已能用自己的话讲清

- 能说明反射可以按方法名和参数类型找到方法，并调用指定对象。已跟过 `proxy.eat("苹果")` 的执行顺序，能指出代理接口决定了可调用的业务方法。
- 能用“学校”和“公司”解释两个请求先后清空默认标记、再分别写入时为什么可能出现两个默认地址。对应 [ShippingAddressServiceImpl.saveOrUpdate](mall-services/mall-user-service/src/main/java/com/example/mall/user/service/impl/ShippingAddressServiceImpl.java#L39)。
- 能解释密码只需要校验，详细地址需要还原，也能提出从已校验的 Token 获取当前用户 ID。复习时对照 [ShippingAddress.detailAddress](mall-services/mall-user-service/src/main/java/com/example/mall/user/domain/entity/ShippingAddress.java#L84) 和 [EncryptHandler](mall-common/src/main/java/com/example/mall/common/util/EncryptHandler.java#L17)。

### 复习时还要区分

- **两个 invoke**。代理把调用交给 `handler.invoke()`，示例中的处理器用 `method.invoke(person, args)` 调用原对象。回到登录日志时，再解释 [LoginLogAspect.around](mall-services/mall-user-service/src/main/java/com/example/mall/user/aspect/LoginLogAspect.java#L50) 中的 `point.proceed()`。
- **原子性和隔离性**。一起提交或撤销是原子性。若两步写入在同一个生效的 InnoDB 事务中，第一次更新持有的排他锁会让修改同一批已有记录的请求等待。首次新增没有已有地址，需单独验证。
- **认证和授权**。验证登录身份后，仍要检查地址归属。查询本人地址、修改已有地址时，分别说明可信用户 ID 和地址 ID 应该来自哪里。

### 验证范围和回家待测

本次只核对源码和学习记录。默认地址事务、地址归属校验均为待改进项，未修改业务代码，未连接数据库或运行联调。后续获准后用隔离测试数据验证以下场景。

- 同一用户切换默认地址，分别模拟第二步失败、两个请求并发切换和首次并发新增。核对失败后原默认地址是否保留，成功后默认地址是否唯一。
- 两个测试用户各有一条地址。验证本人能正常查询和修改，跨用户操作被拒绝，双方原有默认标记保持不变。登录日志用例见下方记录。

## 2026-12-23 用户登录、AOP 与动态代理

### 已能用自己的话讲清

- **密码校验**。能复述 [注册](mall-services/mall-user-service/src/main/java/com/example/mall/user/controller/UserInfoController.java) 时生成随机盐、保存哈希，以及 [登录校验](mall-services/mall-user-service/src/main/java/com/example/mall/user/service/impl/UserInfoServiceImpl.java) 时从已保存的字符串读取原参数、用本次输入重新计算并比较的过程。
- **登录日志**。能指出 [`@Login4j`](mall-common/src/main/java/com/example/mall/common/annotation/Login4j.java) 标记登录方法，环绕通知在 `proceed()` 前准备日志，按正常返回或抛出异常填写备注并保存。能解释 Service 可以直接调用 Mapper 的 `insert`，并主动提出在登录结束后再构建日志。
- **代理的用途**。能说明静态代理持有原对象并转发调用，也能说出多个方法可以共用一段处理逻辑。仍需独立解释代理类何时生成、谁调用处理器。

### 卡住的地方和验证范围

- **通知类型**。已讨论、待复述。为什么仅用 @After 难以分辨成功与失败？如果密码错误时改为返回 false，返回通知和异常通知中哪一个会触发？

- **两个同名方法**。JDK 示例中，代理对象把方法和实参交给 `handler.invoke`，处理器再用 `method.invoke(target, args)` 调用原对象。商城中 `point.proceed()` 继续执行 Spring 的调用链。不要把示例里的 JDK 代理类当成商城控制器的运行时类型。
- **独立演示已运行**。在 JDK 17 中用 jBCrypt 0.4 验证了同一输入生成两条不同的记录，两条均能通过原输入校验，换成错误输入后校验失败。吃苹果示例中，直接调用和反射调用均执行了原方法，通过代理调用时还执行了喝水和洗碗。演示未写入仓库。本次没有改动商城源码、启动服务或连接数据库。
- **回家待测**。获准后在隔离环境用测试账号分别登录成功一次、输错密码一次。对照 `LoginLogAspect` 的断点、接口响应和 `login_log` 新增记录，核对每次是否只写一条、备注是否符合结果。再用模拟异常测试成功日志写入失败时是否进入失败分支并影响登录响应。该风险来自代码阅读，尚未复现。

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
