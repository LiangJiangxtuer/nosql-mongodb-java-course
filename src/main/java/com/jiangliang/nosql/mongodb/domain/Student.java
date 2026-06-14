package com.jiangliang.nosql.mongodb.domain;

import org.bson.Document;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 学生文档模型。
 *
 * <p>本类同时展示两种教学重点：Java 类型如何表达业务对象，以及如何转换为 MongoDB 的 Document。</p>
 */
public record Student(
    String id,
    String name,
    int age,
    String major,
    String className,
    List<String> tags,
    String phone,
    String city,
    String status,
    int points,
    int practiceCount,
    Date createdAt,
    Date updatedAt
) {
    public Student(
        String id,
        String name,
        int age,
        String major,
        String className,
        List<String> tags,
        String phone,
        String city
    ) {
        this(id, name, age, major, className, tags, phone, city, "active", 0, 0, new Date(), new Date());
    }

    public Student {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(major, "major");
        Objects.requireNonNull(className, "className");
        tags = tags == null ? List.of() : List.copyOf(tags);
        createdAt = createdAt == null ? new Date() : new Date(createdAt.getTime());
        updatedAt = updatedAt == null ? new Date() : new Date(updatedAt.getTime());
    }

    public Document toDocument() {
        return new Document("_id", id)
            .append("name", name)
            .append("age", age)
            .append("major", major)
            .append("className", className)
            .append("tags", tags)
            .append("contact", new Document("phone", phone).append("city", city))
            .append("status", status)
            .append("points", points)
            .append("practiceCount", practiceCount)
            .append("createdAt", createdAt)
            .append("updatedAt", updatedAt);
    }

    public static Student fromDocument(Document document) {
        Document contact = document.get("contact", Document.class);
        if (contact == null) {
            contact = new Document();
        }
        return new Student(
            document.getString("_id"),
            document.getString("name"),
            document.getInteger("age", 0),
            document.getString("major"),
            document.getString("className"),
            document.getList("tags", String.class, List.of()),
            contact.getString("phone"),
            contact.getString("city"),
            document.getString("status") == null ? "active" : document.getString("status"),
            document.getInteger("points", 0),
            document.getInteger("practiceCount", 0),
            document.getDate("createdAt"),
            document.getDate("updatedAt")
        );
    }
}
