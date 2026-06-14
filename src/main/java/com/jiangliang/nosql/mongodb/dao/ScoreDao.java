package com.jiangliang.nosql.mongodb.dao;

import com.jiangliang.nosql.mongodb.domain.ScoreRecord;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class ScoreDao {
    private final MongoCollection<Document> scores;

    public ScoreDao(MongoDatabase database) {
        this.scores = database.getCollection("scores");
    }

    public MongoCollection<Document> collection() {
        return scores;
    }

    public void insertMany(List<ScoreRecord> scoreRecords) {
        scores.insertMany(scoreRecords.stream().map(ScoreRecord::toDocument).toList());
    }

    public List<Document> findByCourse(String courseId) {
        return scores.find(Filters.eq("courseId", courseId)).into(new ArrayList<>());
    }
}
