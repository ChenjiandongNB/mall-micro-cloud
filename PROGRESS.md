# 商城学习进度

## 下次从这里开始

**第一问：同一款手机有黑色 256 GB 和白色 256 GB 两种规格。用户把黑色款加进购物车，购物车应该记 SPU ID 还是 SKU ID？为什么？**

先听回答。然后打开 [CartController.addToCar(Cart)](mall-services/mall-cart-service/src/main/java/com/example/mall/cart/controller/CartController.java) 的 `POST /cart/add`，跟进 [CartServiceImpl.addToCart(Cart)](mall-services/mall-cart-service/src/main/java/com/example/mall/cart/service/impl/CartServiceImpl.java)。这两个方法都有重载，先读参数是单个 `Cart` 的版本。第一轮只看生成购物车记录 ID、查询旧记录和更新数量的几行。

已经讲过品牌、SPU 和 SKU 的区别。能算出两款手机分别提供 3 × 2 和 4 × 3 种组合时，共有 2 个 SPU、18 个 SKU。尚未独立复述购物车的调用流程。暂时不用重讲虚拟机部署，也不用先启动项目。

## 第一课用同一组数据走两遍

用户编号是字符串 `"1"`。同一 SPU 下，黑色款 SKU 为 `"101"`，白色款为 `"102"`。以下都是模拟输入和预期结果。

| 顺序 | 用户动作 | 看哪个变量 | 预期数据 |
| --- | --- | --- | --- |
| 1 | 黑色款加 2 件 | `cart.getId()`、`old` | ID 为 `1-101`。首次没有旧记录，数量为 2 |
| 2 | 黑色款再加 1 件 | `old.getQuantity()`、`cart.getQuantity()` | 同一条记录变为 3 件 |
| 3 | 白色款加 1 件 | 比较两次生成的 ID | 新记录 `1-102` 为 1 件，黑色仍为 3 件 |

对照 [Cart.java](mall-services/mall-cart-service/src/main/java/com/example/mall/cart/domain/entity/Cart.java) 找 `@Document`、`@Id`、`@Field`。这里的购物车存在 MongoDB 的 `cart` 集合里。分清购物车文档 ID、SKU ID、想买的数量 `quantity` 和商品库存 `num`。商品表映射见 [SpuInfo](mall-services/mall-product-service/src/main/java/com/example/mall/product/domain/entity/SpuInfo.java) 和 [SkuInfo](mall-services/mall-product-service/src/main/java/com/example/mall/product/domain/entity/SkuInfo.java)。

**复述关卡**：不看代码，讲清第二次加购怎样找到旧记录、数量怎样从 2 变成 3、哪一步写入了 MongoDB。讲完再追问「起始数量为 2，两个请求同时各加 1，为什么最后可能只看到 3？」先画读写顺序，之后再讨论原子更新。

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

## 本次交接记录

- 本次保留已有的订单取消回库、秒杀库存同步、AI 搜索 Java 服务及相关配置改动。AI 搜索还需要独立的 Python 服务。已有实现的正确性留给上面的用例验证。
- 从 Git 暂存区导出独立副本，用 JDK 17、Maven 3.9.9 离线执行 `test-compile`，17 个模块均通过。此次使用兼容旧依赖来源名称的临时 Maven 设置，没有运行测试或连接业务服务。新电脑若缺少依赖，可先读代码。
- 下次交接时记录学到的类和方法、学习者能自己讲清的部分、还有疑问的地方、实际验证结果和下一道题。保留未测用例，方便换电脑继续。

## 换电脑时

直接打开含根 `pom.xml` 的 `mall-micro-cloud` 目录，先读 [AGENTS.md](AGENTS.md)。可对 Codex 说「继续学习，按进度先问我一道题」。代码阅读无需连接中间件。项目使用 JDK 17 和 Maven。依赖齐全时可用 `mvn -o test-compile` 离线编译主代码和测试代码，这一步不运行测试。

完整联调另需独立的 Nacos 配置和数据服务。不要在未核对连接目标时整套执行 Spring 集成测试。网关使用 `NACOS_SERVER_ADDR`、`SENTINEL_DASHBOARD`、`REDIS_HOST`、`REDIS_PASSWORD`、`JWT_SECRET_KEY`，AI 搜索服务使用 `NACOS_SERVER_ADDR`。环境值在运行机器上单独提供。仅拉取 Java 仓库无法还原运行环境。
