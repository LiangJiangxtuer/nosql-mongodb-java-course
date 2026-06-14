package com.jiangliang.nosql.mongodb;

import com.jiangliang.nosql.mongodb.domain.Student;
import org.bson.Document;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class StudentDocumentTest {

    @Test
    void student_converts_to_nested_mongodb_document() {
        Student student = new Student(
            "S2026001",
            "张三",
            20,
            "大数据技术",
            "大数据2301",
            List.of("班委", "MongoDB"),
            "13800000000",
            "长沙"
        );

        Document document = student.toDocument();

        assertEquals("S2026001", document.getString("_id"));
        assertEquals("张三", document.getString("name"));
        assertEquals(List.of("班委", "MongoDB"), document.getList("tags", String.class));
        assertEquals("13800000000", document.get("contact", Document.class).getString("phone"));
        assertNotNull(document.getDate("createdAt"));
    }

    @Test
    void student_reads_from_document_with_nested_contact() {
        Document document = Document.parse("""
            {
              "_id": "S2026002",
              "name": "李四",
              "age": 21,
              "major": "人工智能技术应用",
              "className": "人工智能2301",
              "tags": ["Java", "MongoDB"],
              "contact": {"phone": "13900000000", "city": "南京"},
              "points": 30
            }
            """);

        Student student = Student.fromDocument(document);

        assertEquals("S2026002", student.id());
        assertEquals("李四", student.name());
        assertEquals("南京", student.city());
        assertEquals(30, student.points());
    }
}
