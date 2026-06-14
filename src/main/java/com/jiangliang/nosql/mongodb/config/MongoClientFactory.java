package com.jiangliang.nosql.mongodb.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.ReadConcern;
import com.mongodb.ReadPreference;
import com.mongodb.WriteConcern;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.concurrent.TimeUnit;

/**
 * MongoClient 是 MongoDB Java 编程入口，正常项目中应复用，避免每次操作都创建。
 */
public final class MongoClientFactory {

    private MongoClientFactory() {
    }

    public static MongoClient create(AppConfig config) {
        return MongoClients.create(settings(config));
    }

    public static MongoClientSettings settings(AppConfig config) {
        return MongoClientSettings.builder()
            .applyConnectionString(new ConnectionString(config.connectionString()))
            .applicationName(config.applicationName())
            .readPreference(ReadPreference.primaryPreferred())
            .readConcern(ReadConcern.LOCAL)
            .writeConcern(WriteConcern.MAJORITY)
            .applyToConnectionPoolSettings(pool -> pool
                .minSize(config.minPoolSize())
                .maxSize(config.maxPoolSize()))
            .applyToSocketSettings(socket -> socket
                .connectTimeout(config.connectTimeoutSeconds(), TimeUnit.SECONDS)
                .readTimeout(config.socketTimeoutSeconds(), TimeUnit.SECONDS))
            .applyToClusterSettings(cluster -> cluster
                .serverSelectionTimeout(config.serverSelectionTimeoutSeconds(), TimeUnit.SECONDS))
            .build();
    }

    public static MongoDatabase database(MongoClient client, AppConfig config) {
        return client.getDatabase(config.databaseName());
    }

    public static boolean ping(MongoClient client) {
        client.getDatabase("admin").runCommand(new Document("ping", 1));
        return true;
    }
}
