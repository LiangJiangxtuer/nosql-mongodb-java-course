package com.jiangliang.nosql.mongodb.examples.index;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.jiangliang.nosql.mongodb.service.IndexService;
import com.jiangliang.nosql.mongodb.service.SampleDataSeeder;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;

/**
 * 索引示例：创建、查看、hint、删除。
 */
public class IndexExamples {

    public static void main(String[] args) {
        AppConfig config = AppConfig.fromEnvironment();
        try (MongoClient client = MongoClientFactory.create(config)) {
            MongoDatabase database = MongoClientFactory.database(client, config);
            new SampleDataSeeder(database).reset();

            IndexService indexService = new IndexService(database);
            indexService.ensureTeachingIndexes();
            indexService.listStudentIndexes().forEach(index -> System.out.println(index.toJson()));
            indexService.hintByMajorIndex("大数据技术").forEach(doc -> System.out.println(doc.toJson()));
        }
    }
}
