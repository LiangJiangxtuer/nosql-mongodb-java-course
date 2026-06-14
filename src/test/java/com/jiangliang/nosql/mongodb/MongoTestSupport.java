package com.jiangliang.nosql.mongodb;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.mongodb.client.MongoClient;
import org.bson.Document;

final class MongoTestSupport {

    private MongoTestSupport() {
    }

    static boolean isMongoAvailable(AppConfig config) {
        try (MongoClient client = MongoClientFactory.create(config)) {
            client.getDatabase("admin").runCommand(new Document("ping", 1));
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
