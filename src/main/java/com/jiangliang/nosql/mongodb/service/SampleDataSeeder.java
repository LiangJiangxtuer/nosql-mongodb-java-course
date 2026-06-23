package com.jiangliang.nosql.mongodb.service;

import com.jiangliang.nosql.mongodb.dao.CourseDao;
import com.jiangliang.nosql.mongodb.dao.ScoreDao;
import com.jiangliang.nosql.mongodb.dao.StudentDao;
import com.jiangliang.nosql.mongodb.domain.ScoreRecord;
import com.jiangliang.nosql.mongodb.domain.Student;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.List;

/**
 * 初始化课堂统一案例数据：students、courses、scores、orders、logs。
 */
public class SampleDataSeeder {
    private final MongoDatabase database;

    public SampleDataSeeder(MongoDatabase database) {
        this.database = database;
    }

    public Document reset() {
        return reset(SampleDataOptions.largeTeaching());
    }

    public Document reset(SampleDataOptions options) {
        dropTeachingCollections();

        SampleDataSet dataSet = SampleDataGenerator.generate(options);
        insertStudents(dataSet.students());
        new CourseDao(database).insertMany(dataSet.courses());
        insertScores(dataSet.scores());
        insertDocuments("orders", dataSet.orders(), 1_000);
        insertDocuments("logs", dataSet.logs(), 1_000);

        new IndexService(database).ensureTeachingIndexes();
        return dataSet.summary();
    }

    private void dropTeachingCollections() {
        List.of("students", "courses", "scores", "orders", "logs").forEach(name -> database.getCollection(name).drop());
    }

    private void insertStudents(List<Student> students) {
        StudentDao studentDao = new StudentDao(database);
        for (int from = 0; from < students.size(); from += 1_000) {
            int to = Math.min(from + 1_000, students.size());
            studentDao.insertMany(students.subList(from, to));
        }
    }

    private void insertScores(List<ScoreRecord> scores) {
        ScoreDao scoreDao = new ScoreDao(database);
        for (int from = 0; from < scores.size(); from += 2_000) {
            int to = Math.min(from + 2_000, scores.size());
            scoreDao.insertMany(scores.subList(from, to));
        }
    }

    private void insertDocuments(String collectionName, List<Document> documents, int batchSize) {
        if (documents.isEmpty()) {
            return;
        }
        MongoCollection<Document> collection = database.getCollection(collectionName);
        for (int from = 0; from < documents.size(); from += batchSize) {
            int to = Math.min(from + batchSize, documents.size());
            collection.insertMany(documents.subList(from, to));
        }
    }
}
