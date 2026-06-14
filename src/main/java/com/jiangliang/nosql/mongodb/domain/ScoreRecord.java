package com.jiangliang.nosql.mongodb.domain;

import org.bson.Document;

import java.util.Date;

public record ScoreRecord(String id, String studentId, String courseId, String examBatch, int score, Date recordedAt) {
    public ScoreRecord(String id, String studentId, String courseId, String examBatch, int score) {
        this(id, studentId, courseId, examBatch, score, new Date());
    }

    public Document toDocument() {
        return new Document("_id", id)
            .append("studentId", studentId)
            .append("courseId", courseId)
            .append("examBatch", examBatch)
            .append("score", score)
            .append("recordedAt", recordedAt);
    }
}
