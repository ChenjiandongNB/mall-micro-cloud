# 🛒 mall-micro-cloud | 微服务商城系统

基于 **Spring Boot 3 + Spring Cloud Alibaba** 构建的微服务电商系统，采用 Maven 多模块架构。

---

## 📋 技术栈

| 类别     | 技术                                                         |
| -------- | ------------------------------------------------------------ |
| 后端框架 | Spring Boot 3.3.2、Spring Cloud 2023.0.1、Spring Cloud Alibaba 2023.0.1.0 |
| 网关     | Spring Cloud Gateway                                         |
| 搜索引擎 | Elasticsearch                                                |
| 数据库   | MySQL                                                        |
| 缓存     | Redis                                                        |
| 构建工具 | Maven（多模块）                                              |
| JDK      | Java 17                                                      |

---

## 🏗️ 项目结构

```
mall-micro-cloud/
├── mall-common/          # 公共模块（工具类、通用配置、异常处理、公共DTO）
├── mall-api/             # 接口模块（各服务间调用的Feign接口定义）
├── mall-gateway/         # 网关模块（统一路由、鉴权、请求转发）
└── mall-services/        # 业务服务模块
    ├── mall-user-service        # 用户服务
    ├── mall-product-service     # 商品服务
    ├── mall-order-service       # 订单服务
    ├── mall-cart-service        # 购物车服务
    ├── mall-pay-service         # 支付服务
    ├── mall-seckill-service     # 秒杀服务
    ├── mall-oss-service         # 对象存储服务
    ├── mall-es-service          # 搜索服务（Elasticsearch）
    ├── mall-scheduler-service   # 定时任务服务
    ├── mall-consumer-service    # 消息消费者服务
    └── mall-test-service        # 测试服务
```

---

## ✨ 核心模块说明

| 模块              | 说明                                                     |
| ----------------- | -------------------------------------------------------- |
| **mall-common**   | 公共工具类、统一响应结果封装、全局异常处理、公共依赖管理 |
| **mall-api**      | 定义各微服务间的 Feign 远程调用接口，实现服务间解耦      |
| **mall-gateway**  | 作为统一入口，负责请求路由、负载均衡、统一鉴权           |
| **mall-services** | 各业务微服务独立部署，单一职责                           |

---

## 🚀 设计理念

设计理念与技术选型
一、架构设计
微服务拆分：按业务领域（用户、商品、订单、秒杀、支付）拆分服务，独立部署、独立扩容，服务间通过 OpenFeign 远程通信，配合 Nacos 实现服务注册发现与配置统一管理。

分层解耦：公共能力（鉴权、异常处理、工具类）下沉 mall-common，业务服务遵循 Controller-Service-Mapper 分层，降低耦合，提升复用性。

二、核心中间件
流量治理：Gateway + Sentinel 实现网关限流与接口级熔断降级。

分布式事务：Seata AT 模式保障跨服务数据一致性（如下单扣库存），无侵入，自动回滚。

缓存与高并发：Redis 做分布式缓存（库存预扣、Token 滑动续期），Lua+Redisson 实现分布式锁防止超卖；布隆过滤器解决缓存穿透，互斥锁应对击穿，随机过期时间规避雪崩。

异步解耦：RocketMQ 处理购物车异步清理、支付状态回查，利用事务消息和延迟消息保证最终一致性。

检索与同步：Elasticsearch 商品全文检索，Canal 监听 MySQL binlog 准实时同步数据至 ES。

部署运维：Docker Compose 容器化部署所有中间件，降低环境搭建成本。

三、技术栈一览
Spring Boot 3.x、Spring Cloud Alibaba（Nacos、Sentinel、Seata）、Redis、RocketMQ、Elasticsearch、Canal、MySQL、MyBatis-Plus、Spring Cloud Gateway、JWT、Knife4j、Docker。

---

---

## 👤 作者

- GitHub: [ChenjiandongNB](https://github.com/ChenjiandongNB)
  | Email: 2975898147@qq.com

---

> 本项目为个人学习项目，欢迎交流指正 ⭐
