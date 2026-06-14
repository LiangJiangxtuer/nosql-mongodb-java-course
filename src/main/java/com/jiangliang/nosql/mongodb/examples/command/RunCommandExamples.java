package com.jiangliang.nosql.mongodb.examples.command;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.jiangliang.nosql.mongodb.service.CommandService;
import com.jiangliang.nosql.mongodb.service.SampleDataSeeder;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;

/**
 * runCommand 示例：dbStats、collStats、find、insert、update、aggregate。
 */
public class RunCommandExamples {

    public static void main(String[] args) {
        AppConfig config = AppConfig.fromEnvironment();
        try (MongoClient client = MongoClientFactory.create(config)) {
            MongoDatabase database = MongoClientFactory.database(client, config);
            new SampleDataSeeder(database).reset();

            CommandService commandService = new CommandService(database);
            System.out.println(commandService.dbStats().toJson());
            System.out.println(commandService.collectionStats("students").toJson());
            System.out.println(commandService.commandFindStudents("大数据技术", 3).toJson());
            System.out.println(commandService.commandInsertLog("runCommand", "课堂命令插入示例").toJson());
            System.out.println(commandService.commandUpdateStudentPhone("S2026001", "13811112222").toJson());
            System.out.println(commandService.commandAggregateScores("2026期末").toJson());
        }
    }
}
