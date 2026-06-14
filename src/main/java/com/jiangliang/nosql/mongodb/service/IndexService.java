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
    private final MongoCollection<Document> students;
    private final MongoCollection<Document> logs;

    public IndexService(MongoDatabase database) {
        this.students = database.getCollection("students");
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
        logs.createIndex(
            Indexes.ascending("createdAt"),
            new IndexOptions().name("idx_logs_createdAt_ttl").expireAfter(7L, TimeUnit.DAYS)
        );
    }

    public List<Document> listStudentIndexes() {
        return students.listIndexes().into(new ArrayList<>());
    }

    public void dropStudentIndex(String indexName) {
        students.dropIndex(indexName);
    }

    public List<Document> hintByMajorIndex(String major) {
        return students.find(new Document("major", major))
            .hintString("idx_students_major")
            .into(new ArrayList<>());
    }
}
