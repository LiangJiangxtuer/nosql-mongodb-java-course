package com.jiangliang.nosql.mongodb.dao;

import com.jiangliang.nosql.mongodb.domain.Course;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class CourseDao {
    private final MongoCollection<Document> courses;

    public CourseDao(MongoDatabase database) {
        this.courses = database.getCollection("courses");
    }

    public MongoCollection<Document> collection() {
        return courses;
    }

    public void insertMany(List<Course> courseList) {
        courses.insertMany(courseList.stream().map(Course::toDocument).toList());
    }

    public List<Document> findAll() {
        return courses.find().into(new ArrayList<>());
    }
}
