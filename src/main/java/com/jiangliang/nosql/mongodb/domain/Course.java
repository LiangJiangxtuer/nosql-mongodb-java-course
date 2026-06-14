package com.jiangliang.nosql.mongodb.domain;

import org.bson.Document;

public record Course(String id, String name, int credit, String teacher) {
    public Document toDocument() {
        return new Document("_id", id)
            .append("name", name)
            .append("credit", credit)
            .append("teacher", teacher);
    }
}
