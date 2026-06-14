# NoSQL MongoDB Java Course

第10章《MongoDB 编程》教学配套项目。项目主线是 Java 17 + Maven + MongoDB Java Sync Driver，统一使用 `student_demo` 数据库，贯穿学生信息、课程、成绩、订单和日志集合。

## 环境要求

- JDK 17
- Maven 3.9+
- 本机 MongoDB，默认地址：`mongodb://localhost:27017`
- 可选：Python 3.10+，用于 `python-examples/` 中的 PyMongo 对照脚本

当前机器如 Maven 因 `JAVA_HOME` 异常不能运行，可在 PowerShell 中临时执行：

```powershell
$env:JAVA_HOME='D:\soft\jdk17'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn "-Dmaven.repo.local=.m2\repository" test
```

## 快速运行

```powershell
mvn "-Dmaven.repo.local=.m2\repository" test
mvn "-Dmaven.repo.local=.m2\repository" exec:java
```

如 MongoDB 未启动，单元测试仍会运行，集成测试会被 JUnit assumption 跳过并提示“本机 MongoDB 未启动”。

## 目录结构

```text
src/main/java/com/jiangliang/nosql/mongodb
  config      连接字符串、MongoClientSettings、认证、TLS、POJO Codec 示例
  domain      Student、Course、ScoreRecord、OrderDocument、OperationLog 文档模型
  dao         StudentDao、CourseDao、ScoreDao、LogDao
  service     初始化样例数据、索引、runCommand、聚合报表、查询构造器
  cli         学生管理控制台
  examples    按章节知识点拆分的可运行示例
python-examples PyMongo 对照脚本
docs           教学覆盖说明
```

## Java 知识点覆盖

- MongoClient / MongoClients 生命周期、默认连接、显式 URI、认证 URI、副本集 URI
- ConnectionString 中的 host、port、database、authSource、readPreference、readConcern、writeConcern、连接池和超时参数
- MongoClientSettings Builder、连接池、Socket、Cluster、SSL/TLS、CodecRegistry、applicationName
- MongoCredential、SCRAM-SHA-256、ReadConcern、ReadPreference、WriteConcern
- MongoDatabase、getCollection、listCollectionNames、createCollection、runCommand
- MongoCollection CRUD、count、distinct、find、projection、sort、skip、limit、replace、findOneAndUpdate、bulkWrite
- 单字段、复合、唯一、文本、TTL 索引，listIndexes、dropIndex、hint
- 聚合管道 match、project、group、sum、avg、max、min、push、addToSet、first、last、sort、skip、limit、unwind、lookup、bucket、bucketAuto
- Filters、Updates、Sorts、Projections、Indexes 工具类
- Document 构造、append、put、parse、toJson、类型化 getter、嵌套文档、数组、Map、Document 与 POJO 的转换
- 可选事务示例：`examples.transaction.TransactionExample`，需要副本集或分片集群
- 旧参数修正：旧资料中的 `slaveOk`、`safe`、`getLastError` 不作为新项目主线，新代码使用 `readPreference`、`readConcern`、`writeConcern`

## 课堂建议

1. 先运行 `SampleDataSeeder` 或控制台菜单 `1` 初始化数据。
2. 讲 API 时运行 `examples/*` 中的单个 main 方法。
3. 讲项目结构时从 `ConsoleApp -> StudentService -> StudentDao -> MongoCollection` 的调用链展开。
4. 讲排错时对照 `serverSelectionTimeoutSeconds`、MongoDB 服务状态、连接 URI 和认证库。

## PyMongo 对照

Python 部分不是主项目依赖，只作为第141-150页内容的跨语言对照。

```powershell
cd python-examples
python -m venv .venv
.\.venv\Scripts\activate
pip install -r requirements.txt
python 01_connect.py
```

Java 与 PyMongo 的核心对应关系：

| 教学点 | Java Driver | PyMongo |
| --- | --- | --- |
| 创建客户端 | `MongoClients.create(uri)` | `MongoClient(uri)` |
| 选择库/集合 | `client.getDatabase("student_demo").getCollection("students")` | `client["student_demo"]["students"]` |
| 插入 | `insertOne`, `insertMany` | `insert_one`, `insert_many` |
| 查询 | `find(Filters.eq(...))` | `find({"field": value})` |
| 更新 | `Updates.set`, `updateOne` | `{"$set": {...}}`, `update_one` |
| 删除 | `deleteOne`, `deleteMany` | `delete_one`, `delete_many` |
| 索引 | `createIndex`, `hintString` | `create_index`, `hint` |
| 聚合 | `Aggregates.group(...)` | `collection.aggregate([...])` |
