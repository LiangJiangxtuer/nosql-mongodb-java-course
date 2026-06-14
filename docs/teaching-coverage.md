# 第10章 MongoDB 编程覆盖说明

本项目按附件大纲的模块组织代码，目标是让学生既能看到最小示例，也能看到完整项目结构。

| 大纲模块 | 项目位置 | 覆盖方式 |
| --- | --- | --- |
| 课程导入与环境 | `README.md`, `pom.xml` | JDK、Maven、MongoDB、本机运行命令 |
| MongoClient 与 MongoClients | `config`, `examples.connection` | 默认连接、显式 URI、生命周期、数据库列表 |
| ConnectionString | `MongoSettingsExamples`, `README.md` | 协议、host、port、database、options、认证 URI、副本集 URI |
| MongoClientSettings | `MongoClientFactory`, `MongoSettingsExamples` | Builder、连接池、Socket、Cluster、TLS、CodecRegistry |
| 认证与读写关注 | `MongoSettingsExamples`, `examples.auth`, `MongoClientFactory` | MongoCredential、SCRAM、ReadConcern、ReadPreference、WriteConcern |
| MongoDatabase | `examples.database` | getCollection、listCollectionNames、createCollection、读写配置 |
| runCommand | `CommandService`, `examples.command` | dbStats、collStats、find、insert、update、aggregate |
| MongoCollection 与 CRUD | `StudentDao`, `examples.collection`, `examples.crud` | insert、find、update、replace、delete、bulkWrite、分页、投影 |
| 索引 | `IndexService`, `examples.index` | 单字段、复合、唯一、文本、TTL、listIndexes、hint |
| 聚合管道 | `ScoreReportService`, `examples.aggregation` | match、project、group、lookup、unwind、bucket、bucketAuto |
| Filters | `StudentQueryFactory`, `examples.filters` | eq、ne、gt、gte、lt、lte、in、and、or、exists、type、regex、text |
| Updates 与辅助类 | `StudentQueryFactory`, `examples.updates` | set、unset、inc、mul、min、max、rename、currentDate、数组更新、Sorts、Projections |
| Document 与对象映射 | `domain.Student`, `examples.document` | Document 构造、parse、toJson、嵌套文档、数组、Map、POJO/Document 转换 |
| Java 项目实践 | `cli`, `dao`, `service` | 学生管理控制台、DAO 分层、成绩统计报表 |
| Python 访问 MongoDB | `python-examples` | PyMongo 连接、CRUD、索引/hint、聚合对照 |

高级环境说明：

- 事务需要副本集或分片集群，默认本机单节点只展示代码和失败提示。
- 认证和 TLS 代码默认只构造配置，不直接连接，避免课堂机器未配置账号或证书时阻塞主线。
