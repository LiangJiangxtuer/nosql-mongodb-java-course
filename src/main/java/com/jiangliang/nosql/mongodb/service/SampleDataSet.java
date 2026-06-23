package com.jiangliang.nosql.mongodb.service;

import com.jiangliang.nosql.mongodb.domain.Course;
import com.jiangliang.nosql.mongodb.domain.ScoreRecord;
import com.jiangliang.nosql.mongodb.domain.Student;
import org.bson.Document;

import java.util.List;

/**
 * 一次生成的完整教学数据集。
 */
public record SampleDataSet(
    List<Student> students,
    List<Course> courses,
    List<ScoreRecord> scores,
    List<Document> orders,
    List<Document> logs
) {
    public SampleDataSet {
        students = List.copyOf(students);
        courses = List.copyOf(courses);
        scores = List.copyOf(scores);
        orders = List.copyOf(orders);
        logs = List.copyOf(logs);
    }

    public Document summary() {
        return new Document("students", students.size())
            .append("courses", courses.size())
            .append("scores", scores.size())
            .append("orders", orders.size())
            .append("logs", logs.size());
    }
}
