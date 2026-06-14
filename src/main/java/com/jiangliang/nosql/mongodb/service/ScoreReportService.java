package com.jiangliang.nosql.mongodb.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.BucketAutoOptions;
import com.mongodb.client.model.BucketOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 聚合管道示例：match、project、group、lookup、unwind、bucket、bucketAuto 等。
 */
public class ScoreReportService {
    private final MongoCollection<Document> scores;

    public ScoreReportService(MongoDatabase database) {
        this.scores = database.getCollection("scores");
    }

    public List<Document> averageScoreByCourse(String examBatch) {
        List<Bson> pipeline = Arrays.asList(
            Aggregates.match(Filters.eq("examBatch", examBatch)),
            Aggregates.group("$courseId",
                Accumulators.sum("count", 1),
                Accumulators.avg("avgScore", "$score"),
                Accumulators.max("maxScore", "$score"),
                Accumulators.min("minScore", "$score"),
                Accumulators.push("scores", "$score"),
                Accumulators.addToSet("studentIds", "$studentId")
            ),
            Aggregates.sort(Sorts.descending("avgScore"))
        );
        return scores.aggregate(pipeline).into(new ArrayList<>());
    }

    public List<Document> transcriptWithCourseName(String studentId) {
        List<Bson> pipeline = List.of(
            Aggregates.match(Filters.eq("studentId", studentId)),
            Aggregates.lookup("courses", "courseId", "_id", "course"),
            Aggregates.unwind("$course"),
            Aggregates.project(Projections.fields(
                Projections.include("studentId", "score", "examBatch"),
                Projections.computed("courseName", "$course.name")
            )),
            Aggregates.sort(Sorts.descending("score"))
        );
        return scores.aggregate(pipeline).into(new ArrayList<>());
    }

    public List<Document> topScoresWithFirstAndLast(String examBatch) {
        List<Bson> pipeline = List.of(
            Aggregates.match(Filters.eq("examBatch", examBatch)),
            Aggregates.sort(Sorts.descending("score")),
            Aggregates.group("$courseId",
                Accumulators.first("firstStudent", "$studentId"),
                Accumulators.last("lastStudent", "$studentId"),
                Accumulators.max("maxScore", "$score"),
                Accumulators.min("minScore", "$score")
            )
        );
        return scores.aggregate(pipeline).into(new ArrayList<>());
    }

    public List<Document> scorePageInAggregation(String examBatch, int skip, int limit) {
        List<Bson> pipeline = List.of(
            Aggregates.match(Filters.eq("examBatch", examBatch)),
            Aggregates.sort(Sorts.descending("score")),
            Aggregates.skip(Math.max(skip, 0)),
            Aggregates.limit(Math.max(limit, 1))
        );
        return scores.aggregate(pipeline).into(new ArrayList<>());
    }

    public List<Document> bucketByScore() {
        List<Integer> boundaries = List.of(0, 60, 70, 80, 90, 101);
        Bson bucket = Aggregates.bucket("$score", boundaries,
            new BucketOptions().defaultBucket("其他").output(Accumulators.sum("count", 1)));
        return scores.aggregate(List.of(bucket)).into(new ArrayList<>());
    }

    public List<Document> bucketAutoByScore() {
        Bson bucketAuto = Aggregates.bucketAuto("$score", 4,
            new BucketAutoOptions().output(Accumulators.sum("count", 1)));
        return scores.aggregate(List.of(bucketAuto)).into(new ArrayList<>());
    }
}
