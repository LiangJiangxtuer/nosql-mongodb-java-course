package com.jiangliang.nosql.mongodb.examples.database;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.mongodb.ReadConcern;
import com.mongodb.ReadPreference;
import com.mongodb.WriteConcern;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.CreateCollectionOptions;
import org.bson.Document;

/**
 * MongoDatabase 示例：选择数据库、列出集合、创建集合、配置读写关注。
 */
public class DatabaseExamples {

    public static void main(String[] args) {
        AppConfig config = AppConfig.fromEnvironment();
        try (MongoClient client = MongoClientFactory.create(config)) {
            MongoDatabase database = client.getDatabase(config.databaseName())
                .withReadPreference(ReadPreference.primaryPreferred())
                .withReadConcern(ReadConcern.LOCAL)
                .withWriteConcern(WriteConcern.MAJORITY);

            database.createCollection("temporary_collection",
                new CreateCollectionOptions().capped(false));
            database.listCollectionNames().forEach(System.out::println);

            MongoCollection<Document> students = database.getCollection("students");
            System.out.println("集合命名空间：" + students.getNamespace());
            database.getCollection("temporary_collection").drop();
        }
    }
}
