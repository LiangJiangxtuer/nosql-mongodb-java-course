package com.jiangliang.nosql.mongodb.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 索引示例：单字段、复合、唯一、文本、TTL、查看与删除。
 */
public class IndexService {
    private final MongoDatabase database;
    private final MongoCollection<Document> students;
    private final MongoCollection<Document> scores;
    private final MongoCollection<Document> orders;
    private final MongoCollection<Document> logs;

    public IndexService(MongoDatabase database) {
        this.database = database;
        this.students = database.getCollection("students");
        this.scores = database.getCollection("scores");
        this.orders = database.getCollection("orders");
        this.logs = database.getCollection("logs");
    }

    public void ensureTeachingIndexes() {
        students.createIndex(Indexes.ascending("major"), new IndexOptions().name("idx_students_major"));
        students.createIndex(Indexes.compoundIndex(
            Indexes.ascending("className"),
            Indexes.descending("age")
        ), new IndexOptions().name("idx_students_class_age"));
        students.createIndex(Indexes.ascending("contact.phone"), new IndexOptions().unique(true).name("uk_students_phone"));
        students.createIndex(Indexes.text("name"), new IndexOptions().name("idx_students_name_text"));
        students.createIndex(Indexes.compoundIndex(
            Indexes.ascending("status"),
            Indexes.ascending("contact.city")
        ), new IndexOptions().name("idx_students_status_city"));
        scores.createIndex(Indexes.compoundIndex(
            Indexes.ascending("examBatch"),
            Indexes.ascending("courseId"),
            Indexes.descending("score")
        ), new IndexOptions().name("idx_scores_exam_course_score"));
        scores.createIndex(Indexes.ascending("studentId"), new IndexOptions().name("idx_scores_student"));
        orders.createIndex(Indexes.compoundIndex(
            Indexes.ascending("studentId"),
            Indexes.descending("createdAt")
        ), new IndexOptions().name("idx_orders_student_createdAt"));
        logs.createIndex(
            Indexes.ascending("createdAt"),
            new IndexOptions().name("idx_logs_createdAt_ttl").expireAfter(7L, TimeUnit.DAYS)
        );
    }

    public List<Document> listStudentIndexes() {
        return students.listIndexes().into(new ArrayList<>());
    }

    public List<Document> listIndexes(String collectionName) {
        return database.getCollection(collectionName).listIndexes().into(new ArrayList<>());
    }

    public void dropStudentIndex(String indexName) {
        students.dropIndex(indexName);
    }

    public void dropIndex(String collectionName, String indexName) {
        if ("_id_".equals(indexName)) {
            throw new IllegalArgumentException("不能删除 MongoDB 自动创建的 _id_ 索引");
        }
        database.getCollection(collectionName).dropIndex(indexName);
    }

    public List<Document> hintByMajorIndex(String major) {
        return students.find(new Document("major", major))
            .hintString("idx_students_major")
            .limit(30)
            .into(new ArrayList<>());
    }

    public Document explainMajorQuery(String major) {
        return database.runCommand(new Document("explain",
            new Document("find", "students")
                .append("filter", new Document("major", major))
                .append("hint", "idx_students_major")
                .append("limit", 30)
        ));
    }
}
