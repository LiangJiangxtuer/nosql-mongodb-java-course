package com.jiangliang.nosql.mongodb.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.ReadConcern;
import com.mongodb.ReadPreference;
import com.mongodb.WriteConcern;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;

import java.util.concurrent.TimeUnit;

import static org.bson.codecs.configuration.CodecRegistries.fromProviders;
import static org.bson.codecs.configuration.CodecRegistries.fromRegistries;

/**
 * 连接设置示例集中放在这里，便于课堂逐项讲解 MongoClientSettings 的 Builder 模式。
 */
public final class MongoSettingsExamples {

    private MongoSettingsExamples() {
    }

    public static String authenticatedUri(String user, String password, String host, String database, String authSource) {
        return "mongodb://%s:%s@%s/%s?authSource=%s".formatted(user, password, host, database, authSource);
    }

    public static String replicaSetUri() {
        return "mongodb://localhost:27017,localhost:27018,localhost:27019/student_demo?replicaSet=rs0";
    }

    public static MongoClientSettings classroomSettings(AppConfig config) {
        return MongoClientSettings.builder()
            .applyConnectionString(new ConnectionString(config.connectionString()))
            .applicationName(config.applicationName())
            .readPreference(ReadPreference.primaryPreferred())
            .readConcern(ReadConcern.MAJORITY)
            .writeConcern(WriteConcern.MAJORITY)
            .applyToConnectionPoolSettings(pool -> pool.minSize(5).maxSize(50))
            .applyToSocketSettings(socket -> socket.connectTimeout(3, TimeUnit.SECONDS))
            .applyToClusterSettings(cluster -> cluster.serverSelectionTimeout(3, TimeUnit.SECONDS))
            .build();
    }

    public static MongoClientSettings credentialSettings(
        String uri,
        String username,
        String password,
        String authDatabase
    ) {
        MongoCredential credential = MongoCredential.createScramSha256Credential(
            username,
            authDatabase,
            password.toCharArray()
        );
        return MongoClientSettings.builder()
            .applyConnectionString(new ConnectionString(uri))
            .credential(credential)
            .build();
    }

    public static MongoClientSettings tlsSettings(String uri) {
        return MongoClientSettings.builder()
            .applyConnectionString(new ConnectionString(uri))
            .applyToSslSettings(ssl -> ssl.enabled(true))
            .build();
    }

    public static MongoClientSettings pojoSettings(String uri) {
        CodecRegistry pojoCodecRegistry = fromRegistries(
            MongoClientSettings.getDefaultCodecRegistry(),
            fromProviders(PojoCodecProvider.builder().automatic(true).build())
        );
        return MongoClientSettings.builder()
            .applyConnectionString(new ConnectionString(uri))
            .codecRegistry(pojoCodecRegistry)
            .build();
    }
}
