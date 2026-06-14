package com.jiangliang.nosql.mongodb.examples.connection;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.jiangliang.nosql.mongodb.config.MongoSettingsExamples;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

/**
 * 连接入门：默认连接、显式 URI、认证 URI、副本集 URI、连接生命周期。
 */
public class ConnectionExamples {

    public static void main(String[] args) {
        AppConfig config = AppConfig.fromEnvironment();

        try (MongoClient client = MongoClientFactory.create(config)) {
            MongoClientFactory.ping(client);
            System.out.println("MongoDB 连接成功，当前可见数据库：");
            client.listDatabaseNames().forEach(System.out::println);
        }

        try (MongoClient defaultClient = MongoClients.create()) {
            defaultClient.getDatabase("admin").runCommand(new org.bson.Document("ping", 1));
            System.out.println("MongoClients.create() 默认连接也可用。");
        }

        System.out.println("认证 URI 示例："
            + MongoSettingsExamples.authenticatedUri("student_user", "pwd", "localhost:27017", "student_demo", "admin"));
        System.out.println("副本集 URI 示例：" + MongoSettingsExamples.replicaSetUri());
    }
}
