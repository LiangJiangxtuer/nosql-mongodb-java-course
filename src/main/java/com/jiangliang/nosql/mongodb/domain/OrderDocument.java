package com.jiangliang.nosql.mongodb.domain;

import org.bson.Document;

import java.util.Date;
import java.util.List;

public record OrderDocument(String id, String studentId, List<Document> items, double totalAmount, Date createdAt) {
    public OrderDocument(String id, String studentId, List<Document> items, double totalAmount) {
        this(id, studentId, items, totalAmount, new Date());
    }

    public Document toDocument() {
        return new Document("_id", id)
            .append("studentId", studentId)
            .append("items", items)
            .append("totalAmount", totalAmount)
            .append("createdAt", createdAt);
    }
}
