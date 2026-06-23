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
| MongoCollection 与 CRUD | `StudentDao`, `examples.collection`, `examples.crud`, `web.TeachingApiHandler` | insert、find、update、replace、delete、bulkWrite、分页、投影、Web 表单操作 |
| 索引 | `IndexService`, `examples.index`, `web.TeachingApiHandler` | 单字段、复合、唯一、文本、TTL、成绩索引、订单索引、listIndexes、dropIndex、hint、explain |
| 聚合管道 | `ScoreReportService`, `examples.aggregation`, `web.TeachingApiHandler` | match、project、group、lookup、unwind、bucket、bucketAuto、专业汇总、班级汇总、排名、通过率 |
| Filters | `StudentQueryFactory`, `examples.filters` | eq、ne、gt、gte、lt、lte、in、and、or、exists、type、regex、text |
| Updates 与辅助类 | `StudentQueryFactory`, `examples.updates` | set、unset、inc、mul、min、max、rename、currentDate、数组更新、Sorts、Projections |
| Document 与对象映射 | `domain.Student`, `examples.document` | Document 构造、parse、toJson、嵌套文档、数组、Map、POJO/Document 转换 |
| Java 项目实践 | `cli`, `dao`, `service`, `web`, `resources/web` | 学生管理控制台、DAO 分层、成绩统计报表、Web 教学工作台 |
| Python 访问 MongoDB | `python-examples` | PyMongo 连接、CRUD、索引/hint、聚合对照 |

## 大规模课堂数据

`SampleDataOptions.largeTeaching()` 是默认初始化规模：

| 集合 | 数量 | 教学用途 |
| --- | ---: | --- |
| `students` | 10000 | 分页、过滤、排序、文本索引、唯一索引 |
| `courses` | 30 | `lookup` 关联课程信息 |
| `scores` | 50000 | 聚合统计、分桶、排名、成绩索引 |
| `orders` | 2000 | 嵌套数组文档、学生订单索引 |
| `logs` | 2000 | TTL 索引、命令写入日志 |

Web 工作台入口：

```powershell
mvn "-Dmaven.repo.local=.m2\repository" exec:java `
  "-Dexec.mainClass=com.jiangliang.nosql.mongodb.web.WebApp" `
  "-Dweb.port=8080"
```

高级环境说明：

- 事务需要副本集或分片集群，默认本机单节点只展示代码和失败提示。
- 认证和 TLS 代码默认只构造配置，不直接连接，避免课堂机器未配置账号或证书时阻塞主线。
