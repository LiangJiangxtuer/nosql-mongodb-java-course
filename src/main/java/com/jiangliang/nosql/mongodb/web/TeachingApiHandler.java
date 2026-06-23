package com.jiangliang.nosql.mongodb.web;

import com.jiangliang.nosql.mongodb.dao.CourseDao;
import com.jiangliang.nosql.mongodb.dao.StudentDao;
import com.jiangliang.nosql.mongodb.domain.Student;
import com.jiangliang.nosql.mongodb.service.CommandService;
import com.jiangliang.nosql.mongodb.service.IndexService;
import com.jiangliang.nosql.mongodb.service.SampleDataOptions;
import com.jiangliang.nosql.mongodb.service.SampleDataSeeder;
import com.jiangliang.nosql.mongodb.service.ScoreReportService;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 教学工作台 API。
 */
class TeachingApiHandler implements HttpHandler {
    private final MongoDatabase database;
    private final StudentDao studentDao;
    private final IndexService indexService;
    private final CommandService commandService;
    private final ScoreReportService reportService;

    TeachingApiHandler(MongoDatabase database) {
        this.database = database;
        this.studentDao = new StudentDao(database);
        this.indexService = new IndexService(database);
        this.commandService = new CommandService(database);
        this.reportService = new ScoreReportService(database);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 204, new Document());
            return;
        }
        try {
            route(exchange);
        } catch (IllegalArgumentException exception) {
            sendJson(exchange, 400, error(exception.getMessage()));
        } catch (Exception exception) {
            sendJson(exchange, 500, error(exception.getClass().getSimpleName() + ": " + exception.getMessage()));
        }
    }

    private void route(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod().toUpperCase();
        List<String> segments = segments(exchange.getRequestURI().getPath());
        Map<String, String> params = WebParameters.parseQuery(exchange.getRequestURI().getRawQuery());

        if (segments.isEmpty() || "health".equals(segments.get(0))) {
            require(method, "GET");
            sendJson(exchange, 200, health());
            return;
        }
        switch (segments.get(0)) {
            case "summary" -> {
                require(method, "GET");
                sendJson(exchange, 200, summary());
            }
            case "seed" -> {
                require(method, "POST");
                sendJson(exchange, 200, seed(params));
            }
            case "students" -> handleStudents(exchange, method, segments, params);
            case "courses" -> {
                require(method, "GET");
                sendJson(exchange, 200, new Document("items", new CourseDao(database).findAll()));
            }
            case "indexes" -> handleIndexes(exchange, method, segments, params);
            case "reports" -> handleReports(exchange, method, segments, params);
            case "commands" -> handleCommands(exchange, method, segments, params);
            default -> sendJson(exchange, 404, error("未知 API：" + segments.get(0)));
        }
    }

    private Document health() {
        Document ping = database.runCommand(new Document("ping", 1));
        return new Document("ok", true)
            .append("database", database.getName())
            .append("ping", ping.get("ok"));
    }

    private Document summary() {
        Document counts = new Document();
        for (String collection : List.of("students", "courses", "scores", "orders", "logs")) {
            counts.append(collection, database.getCollection(collection).countDocuments());
        }
        return new Document("database", database.getName())
            .append("counts", counts)
            .append("majors", studentDao.distinctMajors());
    }

    private Document seed(Map<String, String> params) {
        SampleDataOptions defaults = SampleDataOptions.largeTeaching();
        SampleDataOptions options = new SampleDataOptions(
            WebParameters.intParam(params, "students", defaults.studentCount(), 1, 50_000),
            WebParameters.intParam(params, "courses", defaults.courseCount(), 1, 60),
            WebParameters.intParam(params, "scoresPerStudent", defaults.scoreCoursesPerStudent(), 0, 20),
            WebParameters.intParam(params, "orders", defaults.orderCount(), 0, 20_000),
            WebParameters.intParam(params, "logs", defaults.logCount(), 0, 20_000),
            WebParameters.stringParam(params, "examBatch", defaults.examBatch())
        );
        Document inserted = new SampleDataSeeder(database).reset(options);
        return new Document("ok", true).append("inserted", inserted).append("options", new Document()
            .append("students", options.studentCount())
            .append("courses", options.courseCount())
            .append("scoresPerStudent", options.scoreCoursesPerStudent())
            .append("orders", options.orderCount())
            .append("logs", options.logCount())
            .append("examBatch", options.examBatch()));
    }

    private void handleStudents(
        HttpExchange exchange,
        String method,
        List<String> segments,
        Map<String, String> params
    ) throws IOException {
        if (segments.size() == 1 && "GET".equals(method)) {
            sendJson(exchange, 200, studentsPage(params));
            return;
        }
        if (segments.size() == 1 && "POST".equals(method)) {
            Student student = studentFromBody(readBody(exchange), null);
            studentDao.insert(student);
            sendJson(exchange, 201, new Document("ok", true).append("studentId", student.id()));
            return;
        }
        if (segments.size() == 2 && "GET".equals(method)) {
            String id = segments.get(1);
            Document found = studentDao.collection().find(Filters.eq("_id", id)).first();
            sendJson(exchange, found == null ? 404 : 200, found == null ? error("学生不存在：" + id) : new Document("item", found));
            return;
        }
        if (segments.size() == 2 && "PUT".equals(method)) {
            UpdateResult result = studentDao.updateFields(segments.get(1), flattenContact(readBody(exchange)));
            sendJson(exchange, 200, updateResult(result));
            return;
        }
        if (segments.size() == 2 && "DELETE".equals(method)) {
            DeleteResult result = studentDao.deleteById(segments.get(1));
            sendJson(exchange, 200, new Document("deletedCount", result.getDeletedCount()));
            return;
        }
        if (segments.size() == 3 && "practice".equals(segments.get(2)) && "POST".equals(method)) {
            Document body = readBody(exchange);
            String tag = body.getString("tag") == null ? "MongoDB实验" : body.getString("tag");
            int points = body.getInteger("points", 5);
            studentDao.markPracticeCompleted(segments.get(1), tag);
            UpdateResult result = studentDao.addTagAndPoints(segments.get(1), tag, points);
            sendJson(exchange, 200, updateResult(result));
            return;
        }
        sendJson(exchange, 404, error("学生 API 路径不匹配"));
    }

    private Document studentsPage(Map<String, String> params) {
        int page = WebParameters.intParam(params, "page", 1, 1, 1_000);
        int size = WebParameters.intParam(params, "size", 20, 1, 200);
        Bson filter = studentFilter(params);
        Bson sort = studentSort(params);
        Bson projection = Projections.fields(Projections.include(
            "name", "age", "major", "className", "tags", "contact", "status", "points", "practiceCount", "createdAt", "updatedAt"
        ));
        List<Document> items = studentDao.findDocuments(filter, projection, sort, (page - 1) * size, size);
        return new Document("page", page)
            .append("size", size)
            .append("total", studentDao.count(filter))
            .append("items", items);
    }

    private Bson studentFilter(Map<String, String> params) {
        List<Bson> filters = new ArrayList<>();
        addEq(filters, params, "major", "major");
        addEq(filters, params, "className", "className");
        addEq(filters, params, "status", "status");
        addEq(filters, params, "city", "contact.city");
        String keyword = WebParameters.stringParam(params, "q", "");
        if (!keyword.isBlank()) {
            filters.add(Filters.or(
                Filters.regex("_id", keyword, "i"),
                Filters.regex("name", keyword, "i")
            ));
        }
        return filters.isEmpty() ? new Document() : Filters.and(filters);
    }

    private Bson studentSort(Map<String, String> params) {
        String sort = WebParameters.stringParam(params, "sort", "className");
        return switch (sort) {
            case "points" -> Sorts.descending("points", "practiceCount");
            case "age" -> Sorts.ascending("age", "name");
            case "updatedAt" -> Sorts.descending("updatedAt");
            default -> Sorts.ascending("className", "name");
        };
    }

    private void handleIndexes(
        HttpExchange exchange,
        String method,
        List<String> segments,
        Map<String, String> params
    ) throws IOException {
        if (segments.size() == 2 && "ensure".equals(segments.get(1)) && "POST".equals(method)) {
            indexService.ensureTeachingIndexes();
            sendJson(exchange, 200, new Document("ok", true).append("message", "教学索引已创建或已存在"));
            return;
        }
        if (segments.size() == 2 && "hint".equals(segments.get(1)) && "GET".equals(method)) {
            String major = WebParameters.stringParam(params, "major", "大数据技术");
            sendJson(exchange, 200, new Document("items", indexService.hintByMajorIndex(major)));
            return;
        }
        if (segments.size() == 2 && "explain".equals(segments.get(1)) && "GET".equals(method)) {
            String major = WebParameters.stringParam(params, "major", "大数据技术");
            sendJson(exchange, 200, new Document("item", indexService.explainMajorQuery(major)));
            return;
        }
        if (segments.size() == 2 && "GET".equals(method)) {
            sendJson(exchange, 200, new Document("items", indexService.listIndexes(segments.get(1))));
            return;
        }
        if (segments.size() == 3 && "DELETE".equals(method)) {
            indexService.dropIndex(segments.get(1), segments.get(2));
            sendJson(exchange, 200, new Document("ok", true).append("dropped", segments.get(2)));
            return;
        }
        sendJson(exchange, 404, error("索引 API 路径不匹配"));
    }

    private void handleReports(
        HttpExchange exchange,
        String method,
        List<String> segments,
        Map<String, String> params
    ) throws IOException {
        require(method, "GET");
        String examBatch = WebParameters.stringParam(params, "examBatch", "2026期末");
        if (segments.size() < 2) {
            sendJson(exchange, 404, error("缺少报表名称"));
            return;
        }
        Document response = switch (segments.get(1)) {
            case "course-average" -> new Document("items", reportService.averageScoreByCourse(examBatch));
            case "major-summary" -> new Document("items", reportService.majorScoreSummary(examBatch));
            case "class-summary" -> new Document("items", reportService.classScoreSummary(examBatch));
            case "top-students" -> new Document("items", reportService.topStudents(
                examBatch, WebParameters.intParam(params, "limit", 20, 1, 100)
            ));
            case "pass-rate" -> new Document("items", reportService.coursePassRate(examBatch));
            case "score-buckets" -> new Document("items", reportService.courseScoreDistribution(examBatch));
            case "transcript" -> new Document("items", reportService.transcriptWithCourseName(
                WebParameters.stringParam(params, "studentId", "S2026001")
            ));
            default -> error("未知报表：" + segments.get(1));
        };
        sendJson(exchange, response.containsKey("error") ? 404 : 200, response);
    }

    private void handleCommands(
        HttpExchange exchange,
        String method,
        List<String> segments,
        Map<String, String> params
    ) throws IOException {
        require(method, "GET");
        if (segments.size() < 2) {
            sendJson(exchange, 404, error("缺少命令名称"));
            return;
        }
        Document item = switch (segments.get(1)) {
            case "db-stats" -> commandService.dbStats();
            case "build-info" -> commandService.buildInfo();
            case "coll-stats" -> commandService.collectionStats(WebParameters.stringParam(params, "collection", "students"));
            case "find-students" -> commandService.commandFindStudents(
                WebParameters.stringParam(params, "major", "大数据技术"),
                WebParameters.intParam(params, "limit", 10, 1, 100)
            );
            default -> error("未知命令：" + segments.get(1));
        };
        sendJson(exchange, item.containsKey("error") ? 404 : 200, new Document("item", item));
    }

    private Student studentFromBody(Document body, String pathId) {
        String id = pathId == null ? firstString(body, "_id", "id") : pathId;
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("学生 id 不能为空");
        }
        Document contact = body.get("contact", Document.class);
        String phone = body.getString("phone");
        String city = body.getString("city");
        if (contact != null) {
            phone = phone == null ? contact.getString("phone") : phone;
            city = city == null ? contact.getString("city") : city;
        }
        return new Student(
            id,
            requiredString(body, "name"),
            body.getInteger("age", 20),
            requiredString(body, "major"),
            requiredString(body, "className"),
            tags(body),
            phone == null ? "" : phone,
            city == null ? "" : city
        );
    }

    private List<String> tags(Document body) {
        Object rawTags = body.get("tags");
        if (rawTags instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        if (rawTags instanceof String text && !text.isBlank()) {
            return List.of(text.split("\\s*,\\s*"));
        }
        return List.of("MongoDB");
    }

    private Document flattenContact(Document body) {
        Document contact = body.get("contact", Document.class);
        if (contact != null) {
            if (contact.containsKey("phone")) {
                body.append("phone", contact.get("phone"));
            }
            if (contact.containsKey("city")) {
                body.append("city", contact.get("city"));
            }
        }
        return body;
    }

    private void addEq(List<Bson> filters, Map<String, String> params, String paramName, String fieldName) {
        String value = WebParameters.stringParam(params, paramName, "");
        if (!value.isBlank()) {
            filters.add(Filters.eq(fieldName, value));
        }
    }

    private Document readBody(HttpExchange exchange) throws IOException {
        String text = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return text.isBlank() ? new Document() : Document.parse(text);
    }

    private List<String> segments(String path) {
        String relative = path.startsWith("/api") ? path.substring(4) : path;
        String[] parts = relative.split("/");
        List<String> segments = new ArrayList<>();
        for (String part : parts) {
            if (!part.isBlank()) {
                segments.add(URLDecoder.decode(part, StandardCharsets.UTF_8));
            }
        }
        return segments;
    }

    private void require(String actual, String expected) {
        if (!expected.equals(actual)) {
            throw new IllegalArgumentException("HTTP 方法必须是 " + expected);
        }
    }

    private Document updateResult(UpdateResult result) {
        return new Document("matchedCount", result.getMatchedCount())
            .append("modifiedCount", result.getModifiedCount());
    }

    private String firstString(Document body, String firstKey, String secondKey) {
        String first = body.getString(firstKey);
        return first == null ? body.getString(secondKey) : first;
    }

    private String requiredString(Document body, String key) {
        String value = body.getString(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(key + " 不能为空");
        }
        return value.trim();
    }

    private Document error(String message) {
        return new Document("error", message);
    }

    private void sendJson(HttpExchange exchange, int status, Document body) throws IOException {
        byte[] bytes = body.toJson().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
