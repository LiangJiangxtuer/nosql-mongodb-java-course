package com.jiangliang.nosql.mongodb.dao;

import com.jiangliang.nosql.mongodb.domain.OperationLog;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import org.bson.Document;

import java.util.concurrent.TimeUnit;

public class LogDao {
    private final MongoCollection<Document> logs;

    public LogDao(MongoDatabase database) {
        this.logs = database.getCollection("logs");
    }

    public void insert(OperationLog log) {
        logs.insertOne(log.toDocument());
    }

    public String createTtlIndex() {
        return logs.createIndex(
            Indexes.ascending("createdAt"),
            new IndexOptions().name("idx_logs_createdAt_ttl").expireAfter(7L, TimeUnit.DAYS)
        );
    }
}
