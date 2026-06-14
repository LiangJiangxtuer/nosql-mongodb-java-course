package com.jiangliang.nosql.mongodb.domain;

import org.bson.Document;

import java.util.Date;

public record OperationLog(String action, String operator, String detail, Date createdAt) {
    public OperationLog(String action, String operator, String detail) {
        this(action, operator, detail, new Date());
    }

    public Document toDocument() {
        return new Document("action", action)
            .append("operator", operator)
            .append("detail", detail)
            .append("createdAt", createdAt);
    }
}
