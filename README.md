# NoSQL 数据库技术：MongoDB Java 编程教学项目

本仓库是《第10章：MongoDB 编程》的配套代码项目，面向课堂教学、实验演示和学生课后练习。项目主线使用 **Java 17 + Maven + MongoDB Java Sync Driver 5.8.0**，围绕 `student_demo` 数据库构建“学生信息管理 + 课程成绩统计”的完整示例，同时在 `python-examples/` 中提供 PyMongo 对照脚本，覆盖课件后半部分的 Python 访问 MongoDB 内容。

## 一、项目目标

通过一个结构清晰、可运行、可测试的教学项目，覆盖 MongoDB 编程课程中的核心知识点：

- Java 程序连接 MongoDB、配置连接字符串和连接池。
- 使用 `MongoClient`、`MongoDatabase`、`MongoCollection` 完成数据库编程。
- 使用 `Document`、POJO、DAO、Service 分层组织项目代码。
- 完成学生信息 CRUD、分页、排序、投影、批量写入和安全删除。
- 创建和查看单字段索引、复合索引、唯一索引、文本索引、TTL 索引。
- 使用聚合管道完成课程平均分、最高分、最低分、分桶统计和关联查询。
- 使用 `Filters`、`Updates`、`Sorts`、`Projections`、`Indexes` 等工具类构造标准写法。
- 使用 `runCommand` 理解 Shell 命令和 Java 代码之间的对应关系。
- 提供 Web 教学工作台，在页面上完成数据初始化、CRUD、索引、聚合和命令操作。
- 对照 PyMongo 语法，理解不同语言访问同一个 MongoDB 数据库的共同思想。

## 二、技术栈

| 类别 | 技术 |
| --- | --- |
| 开发语言 | Java 17 |
| 构建工具 | Maven 3.9+ |
| MongoDB 驱动 | `org.mongodb:mongodb-driver-sync:5.8.0` |
| 测试框架 | JUnit 5 |
| 日志实现 | SLF4J Simple |
| Web 页面 | JDK 内置 `HttpServer` + 原生 HTML/CSS/JavaScript |
| Python 对照 | PyMongo 4.10.1 |
| 默认数据库 | `student_demo` |
| 默认连接地址 | `mongodb://localhost:27017` |

## 三、运行前准备

### 1. 准备 JDK 和 Maven

当前项目固定使用 Java 17。Windows PowerShell 中可以先确认版本：

```powershell
java -version
mvn -version
```

如果 Maven 因 `JAVA_HOME` 配置异常无法启动，可以临时指定本机 JDK 17 路径：

```powershell
$env:JAVA_HOME='D:\soft\jdk17'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -version
```

### 2. 启动本机 MongoDB

默认连接本机 MongoDB：

```text
mongodb://localhost:27017
```

如果 MongoDB 没有启动，普通单元测试仍可运行；需要真实数据库的集成测试会被 JUnit assumption 跳过，并提示“本机 MongoDB 未启动”。

### 3. 配置连接参数

默认配置在 `AppConfig` 中，也支持通过 JVM 参数或环境变量覆盖：

```powershell
mvn exec:java -Dmongo.uri="mongodb://localhost:27017" -Dmongo.database="student_demo"
```

也可以使用环境变量：

```powershell
$env:MONGODB_URI="mongodb://localhost:27017"
$env:MONGODB_DATABASE="student_demo"
```

## 四、快速运行

建议使用项目本地 Maven 缓存，避免写入系统用户目录：

```powershell
mvn "-Dmaven.repo.local=.m2\repository" test
mvn "-Dmaven.repo.local=.m2\repository" exec:java
```

启动 Web 教学工作台：

```powershell
mvn "-Dmaven.repo.local=.m2\repository" exec:java `
  "-Dexec.mainClass=com.jiangliang.nosql.mongodb.web.WebApp" `
  "-Dweb.port=8080"
```

打开：

```text
http://localhost:8080
```

Web 页面覆盖的课堂操作：

| 页面区域 | 覆盖知识点 |
| --- | --- |
| 数据初始化 | 默认生成 10000 名学生、30 门课程、50000 条成绩、2000 条订单、2000 条日志 |
| 学生 CRUD | 新增、按学号查询、组合过滤、分页、排序、投影、局部更新、删除、组合更新 |
| 索引操作 | 创建教学索引、查看索引、删除索引、`hint`、`explain` |
| 聚合报表 | 课程均分、专业汇总、班级汇总、学生排名、课程通过率、分数分桶、学生成绩单 |
| runCommand | `dbStats`、`buildInfo`、`collStats`、命令形式 `find` |

控制台菜单提供以下功能：

| 菜单 | 功能 |
| --- | --- |
| `1` | 初始化 10000 名学生的课堂样例数据 |
| `2` | 新增学生 |
| `3` | 按学号查询学生 |
| `4` | 按专业分页查询 |
| `5` | 修改手机号 |
| `6` | 完成实验并组合更新 |
| `7` | 删除学生 |
| `8` | 成绩聚合报表 |
| `9` | 查看索引 |
| `10` | 使用 `runCommand` 查看 `dbStats` |

## 五、项目结构

```text
src/main/java/com/jiangliang/nosql/mongodb
  cli         控制台入口、菜单和输入读取
  config      连接配置、MongoClient 工厂、认证/TLS/POJO Codec 示例
  dao         StudentDao、CourseDao、ScoreDao、LogDao
  domain      Student、Course、ScoreRecord、OrderDocument、OperationLog
  service     样例数据、索引、命令、聚合报表、查询构造器
  web         WebApp、JDK HttpServer、API 路由、静态资源处理
  examples    按知识点拆分的课堂演示 main 方法

src/main/resources/web
  教学工作台页面、样式、前端脚本、集合关系图

src/test/java/com/jiangliang/nosql/mongodb
  单元测试和本机 MongoDB 集成测试

python-examples
  PyMongo 连接、CRUD、索引、聚合对照脚本

docs
  课程知识点覆盖说明
```

## 六、样例数据库设计

项目统一使用 `student_demo` 数据库，包含以下集合：

| 集合 | 说明 |
| --- | --- |
| `students` | 学生基本信息、专业、班级、标签、联系方式 |
| `courses` | 课程编号、课程名称、学分、任课教师 |
| `scores` | 学生课程成绩、考试批次、录入时间 |
| `orders` | 校园订单示例，用于嵌套数组文档演示 |
| `logs` | 操作日志，用于 TTL 索引和命令写入演示 |

默认大规模样例数据由 `SampleDataOptions.largeTeaching()` 控制：

| 数据项 | 默认数量 |
| --- | ---: |
| 学生 `students` | 10000 |
| 课程 `courses` | 30 |
| 成绩 `scores` | 50000 |
| 订单 `orders` | 2000 |
| 日志 `logs` | 2000 |

集成测试使用 `SampleDataOptions.smallForTest()`，避免每次测试都写入完整课堂数据。

学生文档示例：

```json
{
  "_id": "S2026001",
  "name": "张三",
  "age": 20,
  "major": "大数据技术",
  "className": "大数据2301",
  "tags": ["班委", "MongoDB"],
  "contact": {
    "phone": "13800000000",
    "city": "长沙"
  },
  "status": "active",
  "points": 0,
  "practiceCount": 0
}
```

## 七、Java 知识点覆盖

### 1. 连接和配置

相关代码：

- `config/AppConfig.java`
- `config/MongoClientFactory.java`
- `config/MongoSettingsExamples.java`
- `examples/connection/ConnectionExamples.java`

覆盖内容：

- `MongoClients.create()`
- 显式连接字符串 `mongodb://localhost:27017`
- 用户名、密码、认证库 `authSource`
- `mongodb://` 和副本集 URI 示例
- `MongoClientSettings.builder()`
- 连接池 `minSize`、`maxSize`
- 连接超时、Socket 超时、服务器选择超时
- `applicationName`
- `ReadPreference`、`ReadConcern`、`WriteConcern`
- `MongoCredential`
- SSL/TLS 配置
- `CodecRegistry` 和 POJO Codec 示例

### 2. 数据库和集合操作

相关代码：

- `examples/database/DatabaseExamples.java`
- `examples/collection/CollectionApiExamples.java`

覆盖内容：

- `getDatabase`
- `getCollection`
- `listCollectionNames`
- `createCollection`
- `MongoCollection` 命名空间
- `countDocuments`
- `estimatedDocumentCount`
- `distinct`
- `find`
- `projection`
- `sort`
- `skip`
- `limit`

### 3. runCommand

相关代码：

- `service/CommandService.java`
- `examples/command/RunCommandExamples.java`

覆盖内容：

- `dbStats`
- `buildInfo`
- `serverStatus`
- `collStats`
- 命令形式的 `find`
- 命令形式的 `insert`
- 命令形式的 `update`
- 命令形式的 `aggregate`
- 命令形式的集合创建和删除

### 4. CRUD 和 DAO 项目实践

相关代码：

- `dao/StudentDao.java`
- `service/StudentService.java`
- `cli/ConsoleApp.java`
- `web/TeachingApiHandler.java`
- `examples/crud/StudentDaoExample.java`

覆盖内容：

- `insertOne`
- `insertMany`
- `find`
- `updateOne`
- `updateMany`
- `replaceOne`
- `deleteOne`
- `deleteMany`
- `findOneAndUpdate`
- `bulkWrite`
- 查询前统计删除影响范围
- Web API 形式的组合过滤、分页、局部更新和删除
- 控制台项目分层：`ConsoleApp -> StudentService -> StudentDao -> MongoCollection`

### 5. 索引

相关代码：

- `service/IndexService.java`
- `web/TeachingApiHandler.java`
- `examples/index/IndexExamples.java`

覆盖内容：

- 单字段索引
- 复合索引
- 唯一索引
- 文本索引
- TTL 索引
- 成绩集合聚合索引
- 订单集合学生编号索引
- `listIndexes`
- `dropIndex`
- 查询 `hint`
- `explain`

### 6. 聚合管道

相关代码：

- `service/ScoreReportService.java`
- `web/TeachingApiHandler.java`
- `examples/aggregation/AggregationExamples.java`

覆盖内容：

- `Aggregates.match`
- `Aggregates.project`
- `Aggregates.group`
- `Accumulators.sum`
- `Accumulators.avg`
- `Accumulators.max`
- `Accumulators.min`
- `Accumulators.push`
- `Accumulators.addToSet`
- `Accumulators.first`
- `Accumulators.last`
- `Aggregates.sort`
- `Aggregates.skip`
- `Aggregates.limit`
- `Aggregates.unwind`
- `Aggregates.lookup`
- `Aggregates.bucket`
- `Aggregates.bucketAuto`
- 专业成绩汇总
- 班级成绩汇总
- 学生总分排名
- 课程通过率
- 分数段分布

### 7. Filters、Updates 和辅助工具类

相关代码：

- `service/StudentQueryFactory.java`
- `examples/filters/FiltersExamples.java`
- `examples/updates/UpdatesAndHelpersExamples.java`

覆盖内容：

- `Filters.eq`
- `Filters.ne`
- `Filters.gt`
- `Filters.gte`
- `Filters.lt`
- `Filters.lte`
- `Filters.in`
- `Filters.nin`
- `Filters.and`
- `Filters.or`
- `Filters.not`
- `Filters.exists`
- `Filters.type`
- `Filters.regex`
- `Filters.text`
- `$where` 不推荐写法说明
- `Updates.set`
- `Updates.unset`
- `Updates.inc`
- `Updates.mul`
- `Updates.min`
- `Updates.max`
- `Updates.rename`
- `Updates.currentDate`
- `Updates.push`
- `Updates.addToSet`
- `Updates.pull`
- `Updates.pullAll`
- `Updates.popFirst`
- `Updates.popLast`
- `Updates.combine`
- `Sorts`
- `Projections`
- `Indexes`

### 8. Document 与对象映射

相关代码：

- `domain/Student.java`
- `examples/document/DocumentExamples.java`

覆盖内容：

- `Document` 构造器
- `append`
- `put`
- `putAll`
- `Document.parse`
- `toJson`
- `getString`
- `getInteger`
- `getList`
- 嵌套文档
- 数组字段
- `Map` 与 `Document`
- `Document` 与 POJO 的相互转换

### 9. 事务、认证和安全连接

相关代码：

- `examples/transaction/TransactionExample.java`
- `examples/auth/AuthAndSecurityExamples.java`

说明：

- 多文档事务需要副本集或分片集群，默认单节点本机 MongoDB 不强制运行事务。
- 认证和 TLS 示例默认只构造配置，不直接连接，避免课堂电脑未配置账号或证书时阻塞主线。
- 旧资料中的 `slaveOk`、`safe`、`getLastError` 不作为新项目主线，新代码使用 `readPreference`、`readConcern`、`writeConcern`。

## 八、按章节运行示例

可以在 IDE 中直接运行对应 `main` 方法，也可以使用 Maven 指定入口类：

```powershell
mvn "-Dmaven.repo.local=.m2\repository" exec:java `
  "-Dexec.mainClass=com.jiangliang.nosql.mongodb.examples.connection.ConnectionExamples"
```

常用示例入口：

| 主题 | 入口类 |
| --- | --- |
| 连接 MongoDB | `examples.connection.ConnectionExamples` |
| 数据库操作 | `examples.database.DatabaseExamples` |
| runCommand | `examples.command.RunCommandExamples` |
| 集合 API | `examples.collection.CollectionApiExamples` |
| DAO CRUD | `examples.crud.StudentDaoExample` |
| 索引 | `examples.index.IndexExamples` |
| 聚合 | `examples.aggregation.AggregationExamples` |
| Filters | `examples.filters.FiltersExamples` |
| Updates/Sorts/Projections | `examples.updates.UpdatesAndHelpersExamples` |
| Document | `examples.document.DocumentExamples` |
| 事务 | `examples.transaction.TransactionExample` |
| 认证/TLS | `examples.auth.AuthAndSecurityExamples` |

## 九、测试说明

运行测试：

```powershell
mvn "-Dmaven.repo.local=.m2\repository" test
```

测试类型：

- `StudentDocumentTest`：验证 `Student` 与 `Document` 的相互转换。
- `StudentQueryFactoryTest`：验证 Filters 和 Updates 构造结果。
- `SampleDataGeneratorTest`：验证 10000 名学生样例数据和关联集合按比例生成。
- `ScoreReportPipelineTest`：验证新增聚合管道包含 `lookup`、`unwind`、`group`、`sort`、`limit` 等阶段。
- `WebSupportTest`：验证 Web 查询参数解析、中文 URL 解码和分页参数边界。
- `MenuTest`：验证控制台菜单解析。
- `MongoIntegrationTest`：连接本机 MongoDB 后验证 CRUD、索引、runCommand、聚合；MongoDB 未启动时自动跳过。

## 十、PyMongo 对照示例

Python 示例位于 `python-examples/`：

```powershell
cd python-examples
python -m venv .venv
.\.venv\Scripts\activate
pip install -r requirements.txt
python 01_connect.py
```

脚本说明：

| 文件 | 内容 |
| --- | --- |
| `01_connect.py` | 连接 MongoDB、执行 `ping`、列出数据库 |
| `02_crud.py` | PyMongo 插入、查询、更新、删除 |
| `03_index_hint.py` | 创建索引、查看索引、查询时使用 `hint` |
| `04_aggregation.py` | 聚合统计课程成绩 |

Java 与 PyMongo 的核心对应关系：

| 教学点 | Java Driver | PyMongo |
| --- | --- | --- |
| 创建客户端 | `MongoClients.create(uri)` | `MongoClient(uri)` |
| 选择数据库 | `client.getDatabase("student_demo")` | `client["student_demo"]` |
| 选择集合 | `database.getCollection("students")` | `db["students"]` |
| 插入 | `insertOne`, `insertMany` | `insert_one`, `insert_many` |
| 查询 | `find(Filters.eq(...))` | `find({"field": value})` |
| 更新 | `Updates.set`, `updateOne` | `{"$set": {...}}`, `update_one` |
| 删除 | `deleteOne`, `deleteMany` | `delete_one`, `delete_many` |
| 索引 | `createIndex`, `hintString` | `create_index`, `hint` |
| 聚合 | `collection.aggregate(pipeline)` | `collection.aggregate(pipeline)` |

## 十一、课堂使用建议

建议教学顺序：

1. 先讲项目目标和 `student_demo` 数据库设计。
2. 运行连接示例，确认 MongoDB、JDK、Maven 环境正常。
3. 运行控制台菜单 `1` 初始化样例数据。
4. 讲 CRUD 时从 `StudentDao` 开始，再回到 `ConsoleApp` 看项目分层。
5. 讲索引时先执行无索引查询，再创建索引并观察 `listIndexes`。
6. 讲聚合时把 `scores` 文档看成流水线输入，逐步增加 `match`、`group`、`sort`、`lookup`。
7. 讲 Document 时让学生手写一个带嵌套联系方式和标签数组的学生文档。
8. 讲 PyMongo 时用同一个 `student_demo` 数据库对照 Java 代码。

## 十二、常见问题

### 1. Maven 提示 `JAVA_HOME` 配置不正确

临时设置 JDK 17：

```powershell
$env:JAVA_HOME='D:\soft\jdk17'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

### 2. 连接 MongoDB 失败

检查：

- MongoDB 服务是否启动。
- 端口是否为 `27017`。
- URI 是否写成 `mongodb://localhost:27017`。
- 如果启用了账号密码，是否设置了正确的 `authSource`。

### 3. 集成测试为什么被跳过

`MongoIntegrationTest` 需要真实 MongoDB。未启动本机 MongoDB 时，测试会跳过，不影响普通单元测试和编译。

### 4. 事务示例为什么失败

MongoDB 多文档事务需要副本集或分片集群。默认单节点本机 MongoDB 不满足事务前置条件。

### 5. PyMongo 的 `hint` 应该写在哪里

`hint` 是查询时提示使用索引，不是 `create_index` 创建索引时的常规参数：

```python
students.find({"major": "大数据技术"}).hint("idx_students_major_py")
```

## 十三、提交和发布

本项目适合作为课程仓库直接发布到 GitHub：

```powershell
git status -sb
git log --oneline -1
gh repo create nosql-mongodb-java-course --public --source . --remote origin --push
```

发布前建议至少运行一次：

```powershell
mvn "-Dmaven.repo.local=.m2\repository" test
```
