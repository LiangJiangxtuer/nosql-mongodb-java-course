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
        return scores.aggregate(averageScoreByCoursePipeline(examBatch)).into(new ArrayList<>());
    }

    public static List<Bson> averageScoreByCoursePipeline(String examBatch) {
        return Arrays.asList(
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
        return scores.aggregate(topScoresWithFirstAndLastPipeline(examBatch)).into(new ArrayList<>());
    }

    public static List<Bson> topScoresWithFirstAndLastPipeline(String examBatch) {
        return List.of(
            Aggregates.match(Filters.eq("examBatch", examBatch)),
            Aggregates.sort(Sorts.descending("score")),
            Aggregates.group("$courseId",
                Accumulators.first("firstStudent", "$studentId"),
                Accumulators.last("lastStudent", "$studentId"),
                Accumulators.max("maxScore", "$score"),
                Accumulators.min("minScore", "$score")
            )
        );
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

    public List<Document> majorScoreSummary(String examBatch) {
        return scores.aggregate(majorScoreSummaryPipeline(examBatch)).into(new ArrayList<>());
    }

    public static List<Bson> majorScoreSummaryPipeline(String examBatch) {
        return List.of(
            Aggregates.match(Filters.eq("examBatch", examBatch)),
            Aggregates.lookup("students", "studentId", "_id", "student"),
            Aggregates.unwind("$student"),
            Aggregates.group("$student.major",
                Accumulators.sum("scoreCount", 1),
                Accumulators.avg("avgScore", "$score"),
                Accumulators.max("maxScore", "$score"),
                Accumulators.min("minScore", "$score"),
                Accumulators.addToSet("classNames", "$student.className"),
                Accumulators.addToSet("courseIds", "$courseId"),
                Accumulators.sum("passCount", new Document("$cond", List.of(
                    new Document("$gte", List.of("$score", 60)), 1, 0
                )))
            ),
            Aggregates.project(Projections.fields(
                Projections.include("scoreCount", "avgScore", "maxScore", "minScore", "classNames", "courseIds"),
                Projections.computed("passRate", new Document("$divide", List.of("$passCount", "$scoreCount")))
            )),
            Aggregates.sort(Sorts.descending("avgScore"))
        );
    }

    public List<Document> classScoreSummary(String examBatch) {
        return scores.aggregate(classScoreSummaryPipeline(examBatch)).into(new ArrayList<>());
    }

    public static List<Bson> classScoreSummaryPipeline(String examBatch) {
        return List.of(
            Aggregates.match(Filters.eq("examBatch", examBatch)),
            Aggregates.lookup("students", "studentId", "_id", "student"),
            Aggregates.unwind("$student"),
            Aggregates.group("$student.className",
                Accumulators.sum("scoreCount", 1),
                Accumulators.avg("avgScore", "$score"),
                Accumulators.max("maxScore", "$score"),
                Accumulators.min("minScore", "$score"),
                Accumulators.addToSet("majors", "$student.major")
            ),
            Aggregates.sort(Sorts.ascending("_id"))
        );
    }

    public List<Document> topStudents(String examBatch, int limit) {
        return scores.aggregate(topStudentsPipeline(examBatch, limit)).into(new ArrayList<>());
    }

    public static List<Bson> topStudentsPipeline(String examBatch, int limit) {
        return List.of(
            Aggregates.match(Filters.eq("examBatch", examBatch)),
            Aggregates.group("$studentId",
                Accumulators.sum("courseCount", 1),
                Accumulators.sum("totalScore", "$score"),
                Accumulators.avg("avgScore", "$score"),
                Accumulators.push("courseScores", new Document("courseId", "$courseId").append("score", "$score"))
            ),
            Aggregates.sort(Sorts.descending("totalScore", "avgScore")),
            Aggregates.limit(Math.max(limit, 1)),
            Aggregates.lookup("students", "_id", "_id", "student"),
            Aggregates.unwind("$student"),
            Aggregates.project(Projections.fields(
                Projections.computed("studentId", "$_id"),
                Projections.computed("name", "$student.name"),
                Projections.computed("major", "$student.major"),
                Projections.computed("className", "$student.className"),
                Projections.include("courseCount", "totalScore", "avgScore", "courseScores")
            ))
        );
    }

    public List<Document> coursePassRate(String examBatch) {
        return scores.aggregate(coursePassRatePipeline(examBatch)).into(new ArrayList<>());
    }

    public static List<Bson> coursePassRatePipeline(String examBatch) {
        return List.of(
            Aggregates.match(Filters.eq("examBatch", examBatch)),
            Aggregates.group("$courseId",
                Accumulators.sum("count", 1),
                Accumulators.sum("passCount", new Document("$cond", List.of(
                    new Document("$gte", List.of("$score", 60)), 1, 0
                ))),
                Accumulators.avg("avgScore", "$score")
            ),
            Aggregates.lookup("courses", "_id", "_id", "course"),
            Aggregates.unwind("$course"),
            Aggregates.project(Projections.fields(
                Projections.computed("courseId", "$_id"),
                Projections.computed("courseName", "$course.name"),
                Projections.include("count", "passCount", "avgScore"),
                Projections.computed("passRate", new Document("$divide", List.of("$passCount", "$count")))
            )),
            Aggregates.sort(Sorts.descending("passRate", "avgScore"))
        );
    }

    public List<Document> courseScoreDistribution(String examBatch) {
        return scores.aggregate(courseScoreDistributionPipeline(examBatch)).into(new ArrayList<>());
    }

    public static List<Bson> courseScoreDistributionPipeline(String examBatch) {
        return List.of(
            Aggregates.match(Filters.eq("examBatch", examBatch)),
            Aggregates.bucket("$score", List.of(0, 60, 70, 80, 90, 101),
                new BucketOptions().defaultBucket("其他").output(
                    Accumulators.sum("count", 1),
                    Accumulators.addToSet("courseIds", "$courseId")
                )),
            Aggregates.sort(Sorts.ascending("_id"))
        );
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
