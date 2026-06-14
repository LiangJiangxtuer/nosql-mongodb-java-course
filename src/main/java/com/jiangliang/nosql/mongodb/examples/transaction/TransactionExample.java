package com.jiangliang.nosql.mongodb.examples.transaction;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.mongodb.MongoException;
import com.mongodb.ReadConcern;
import com.mongodb.TransactionOptions;
import com.mongodb.WriteConcern;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

/**
 * 事务示例。
 *
 * <p>MongoDB 多文档事务需要副本集或分片集群。默认本机单节点没有副本集时，本示例会输出提示。</p>
 */
public class TransactionExample {

    public static void main(String[] args) {
        AppConfig config = AppConfig.fromEnvironment();
        try (MongoClient client = MongoClientFactory.create(config);
             ClientSession session = client.startSession()) {
            MongoDatabase database = MongoClientFactory.database(client, config);
            TransactionOptions options = TransactionOptions.builder()
                .readConcern(ReadConcern.SNAPSHOT)
                .writeConcern(WriteConcern.MAJORITY)
                .build();

            session.withTransaction(() -> {
                database.getCollection("scores").insertOne(session,
                    new Document("_id", "TX001").append("studentId", "S2026001").append("score", 100));
                database.getCollection("logs").insertOne(session,
                    new Document("action", "transaction").append("detail", "事务写入成绩和日志"));
                return "ok";
            }, options);
        } catch (MongoException ex) {
            System.out.println("事务示例需要副本集或分片集群，当前环境可能不满足：" + ex.getMessage());
        }
    }
}
