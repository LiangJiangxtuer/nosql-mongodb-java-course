package com.jiangliang.nosql.mongodb.web;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;

/**
 * Web 教学工作台入口。
 */
public class WebApp {
    public static void main(String[] args) throws Exception {
        AppConfig config = AppConfig.fromEnvironment();
        int port = Integer.getInteger("web.port", 8080);
        MongoClient client = MongoClientFactory.create(config);
        MongoDatabase database = client.getDatabase(config.databaseName());

        TeachingWebServer server = new TeachingWebServer(database, port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop();
            client.close();
        }));
        server.start();
        System.out.println("MongoDB Java 教学工作台已启动：http://localhost:" + port);
        System.out.println("数据库：" + config.databaseName() + "，连接：" + config.connectionString());
    }
}
