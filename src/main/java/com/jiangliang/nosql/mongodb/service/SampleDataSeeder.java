package com.jiangliang.nosql.mongodb.service;

import com.jiangliang.nosql.mongodb.dao.CourseDao;
import com.jiangliang.nosql.mongodb.dao.ScoreDao;
import com.jiangliang.nosql.mongodb.dao.StudentDao;
import com.jiangliang.nosql.mongodb.domain.Course;
import com.jiangliang.nosql.mongodb.domain.OrderDocument;
import com.jiangliang.nosql.mongodb.domain.OperationLog;
import com.jiangliang.nosql.mongodb.domain.ScoreRecord;
import com.jiangliang.nosql.mongodb.domain.Student;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.List;

/**
 * 初始化课堂统一案例数据：students、courses、scores、orders、logs。
 */
public class SampleDataSeeder {
    private final MongoDatabase database;

    public SampleDataSeeder(MongoDatabase database) {
        this.database = database;
    }

    public void reset() {
        dropTeachingCollections();

        new StudentDao(database).insertMany(students());
        new CourseDao(database).insertMany(courses());
        new ScoreDao(database).insertMany(scores());
        insertOrders();
        database.getCollection("logs").insertOne(new OperationLog("seed", "teacher", "初始化课堂样例数据").toDocument());

        new IndexService(database).ensureTeachingIndexes();
    }

    private void dropTeachingCollections() {
        List.of("students", "courses", "scores", "orders", "logs").forEach(name -> database.getCollection(name).drop());
    }

    private List<Student> students() {
        return List.of(
            new Student("S2026001", "张三", 20, "大数据技术", "大数据2301", List.of("班委", "MongoDB"), "13800000000", "长沙"),
            new Student("S2026002", "李四", 21, "人工智能技术应用", "人工智能2301", List.of("Java", "MongoDB"), "13900000000", "南京"),
            new Student("S2026003", "王五", 19, "大数据技术", "大数据2301", List.of("Python"), "13600000000", "武汉"),
            new Student("S2026004", "赵六", 22, "软件技术", "软件2302", List.of("Java"), "13500000000", "杭州"),
            new Student("S2026005", "钱七", 20, "大数据技术", "大数据2302", List.of("MongoDB", "Python"), "13400000000", "成都")
        );
    }

    private List<Course> courses() {
        return List.of(
            new Course("C001", "NoSQL数据库技术", 4, "蒋亮"),
            new Course("C002", "Java程序设计", 4, "王老师"),
            new Course("C003", "Python数据分析", 3, "李老师")
        );
    }

    private List<ScoreRecord> scores() {
        return List.of(
            new ScoreRecord("SC001", "S2026001", "C001", "2026期末", 92),
            new ScoreRecord("SC002", "S2026002", "C001", "2026期末", 86),
            new ScoreRecord("SC003", "S2026003", "C001", "2026期末", 75),
            new ScoreRecord("SC004", "S2026004", "C001", "2026期末", 58),
            new ScoreRecord("SC005", "S2026005", "C001", "2026期末", 95),
            new ScoreRecord("SC006", "S2026001", "C002", "2026期末", 88),
            new ScoreRecord("SC007", "S2026002", "C002", "2026期末", 91),
            new ScoreRecord("SC008", "S2026003", "C003", "2026期末", 82)
        );
    }

    private void insertOrders() {
        MongoCollection<Document> orders = database.getCollection("orders");
        orders.insertMany(List.of(
            new OrderDocument("O001", "S2026001", List.of(
                new Document("name", "教材").append("price", 45),
                new Document("name", "实验本").append("price", 12)
            ), 57).toDocument(),
            new OrderDocument("O002", "S2026002", List.of(
                new Document("name", "U盘").append("price", 39)
            ), 39).toDocument()
        ));
    }
}
