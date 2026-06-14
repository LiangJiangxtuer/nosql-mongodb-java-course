package com.jiangliang.nosql.mongodb.service;

import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.List;

/**
 * runCommand 示例：把 shell 命令形式转换为 Java Document。
 */
public class CommandService {
    private final MongoDatabase database;

    public CommandService(MongoDatabase database) {
        this.database = database;
    }

    public Document dbStats() {
        return database.runCommand(new Document("dbStats", 1));
    }

    public Document buildInfo() {
        return database.runCommand(new Document("buildInfo", 1));
    }

    public Document serverStatus() {
        return database.runCommand(new Document("serverStatus", 1));
    }

    public Document collectionStats(String collectionName) {
        return database.runCommand(new Document("collStats", collectionName));
    }

    public Document commandFindStudents(String major, int limit) {
        return database.runCommand(new Document("find", "students")
            .append("filter", new Document("major", major))
            .append("limit", limit));
    }

    public Document commandInsertLog(String action, String detail) {
        return database.runCommand(new Document("insert", "logs")
            .append("documents", List.of(new Document("action", action).append("detail", detail))));
    }

    public Document commandUpdateStudentPhone(String id, String phone) {
        Document update = new Document("$set", new Document("contact.phone", phone))
            .append("$currentDate", new Document("updatedAt", true));
        return database.runCommand(new Document("update", "students")
            .append("updates", List.of(new Document("q", new Document("_id", id)).append("u", update))));
    }

    public Document commandAggregateScores(String examBatch) {
        List<Document> pipeline = List.of(
            new Document("$match", new Document("examBatch", examBatch)),
            new Document("$group", new Document("_id", "$courseId")
                .append("count", new Document("$sum", 1))
                .append("avgScore", new Document("$avg", "$score"))),
            new Document("$sort", new Document("avgScore", -1))
        );
        return database.runCommand(new Document("aggregate", "scores")
            .append("pipeline", pipeline)
            .append("cursor", new Document()));
    }

    public Document createCollectionByCommand(String collectionName) {
        return database.runCommand(new Document("create", collectionName));
    }

    public Document dropCollectionByCommand(String collectionName) {
        return database.runCommand(new Document("drop", collectionName));
    }
}
