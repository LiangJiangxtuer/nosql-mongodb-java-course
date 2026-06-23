package com.jiangliang.nosql.mongodb;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.jiangliang.nosql.mongodb.dao.StudentDao;
import com.jiangliang.nosql.mongodb.domain.Student;
import com.jiangliang.nosql.mongodb.service.CommandService;
import com.jiangliang.nosql.mongodb.service.IndexService;
import com.jiangliang.nosql.mongodb.service.SampleDataSeeder;
import com.jiangliang.nosql.mongodb.service.SampleDataOptions;
import com.jiangliang.nosql.mongodb.service.ScoreReportService;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MongoIntegrationTest {

    @Test
    void performs_crud_index_command_and_aggregation_against_local_mongodb() {
        AppConfig config = AppConfig.forDatabase("student_demo_test");
        Assumptions.assumeTrue(MongoTestSupport.isMongoAvailable(config), "本机 MongoDB 未启动，跳过集成测试");

        try (MongoClient client = MongoClientFactory.create(config)) {
            MongoDatabase database = client.getDatabase(config.databaseName());
            database.drop();
            new SampleDataSeeder(database).reset(SampleDataOptions.smallForTest());

            StudentDao studentDao = new StudentDao(database);
            studentDao.insert(new Student("S_TEST", "测试学生", 19, "大数据技术", "大数据2301",
                List.of("Java"), "13700000000", "长沙"));
            assertTrue(studentDao.findById("S_TEST").isPresent());
            assertFalse(studentDao.findByMajor("大数据技术", 1, 5).isEmpty());

            IndexService indexService = new IndexService(database);
            indexService.ensureTeachingIndexes();
            assertFalse(indexService.listStudentIndexes().isEmpty());

            CommandService commandService = new CommandService(database);
            Document dbStats = commandService.dbStats();
            assertTrue(dbStats.containsKey("db"));

            ScoreReportService reportService = new ScoreReportService(database);
            assertFalse(reportService.averageScoreByCourse("2026期末").isEmpty());
        }
    }
}
