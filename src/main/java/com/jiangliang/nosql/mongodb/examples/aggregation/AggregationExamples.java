package com.jiangliang.nosql.mongodb.examples.aggregation;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.jiangliang.nosql.mongodb.service.SampleDataSeeder;
import com.jiangliang.nosql.mongodb.service.ScoreReportService;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;

/**
 * 聚合管道示例：成绩统计报表、lookup 关联、bucket 分桶。
 */
public class AggregationExamples {

    public static void main(String[] args) {
        AppConfig config = AppConfig.fromEnvironment();
        try (MongoClient client = MongoClientFactory.create(config)) {
            MongoDatabase database = MongoClientFactory.database(client, config);
            new SampleDataSeeder(database).reset();

            ScoreReportService reports = new ScoreReportService(database);
            reports.averageScoreByCourse("2026期末").forEach(doc -> System.out.println(doc.toJson()));
            reports.transcriptWithCourseName("S2026001").forEach(doc -> System.out.println(doc.toJson()));
            reports.topScoresWithFirstAndLast("2026期末").forEach(doc -> System.out.println(doc.toJson()));
            reports.bucketByScore().forEach(doc -> System.out.println(doc.toJson()));
            reports.bucketAutoByScore().forEach(doc -> System.out.println(doc.toJson()));
        }
    }
}
