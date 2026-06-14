package com.jiangliang.nosql.mongodb.examples.crud;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.jiangliang.nosql.mongodb.dao.StudentDao;
import com.jiangliang.nosql.mongodb.domain.Student;
import com.jiangliang.nosql.mongodb.service.SampleDataSeeder;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;

import java.util.List;

/**
 * DAO 综合练习：新增、按学号查询、更新、替换、删除。
 */
public class StudentDaoExample {

    public static void main(String[] args) {
        AppConfig config = AppConfig.fromEnvironment();
        try (MongoClient client = MongoClientFactory.create(config)) {
            MongoDatabase database = MongoClientFactory.database(client, config);
            new SampleDataSeeder(database).reset();

            StudentDao dao = new StudentDao(database);
            Student student = new Student("S2026888", "课堂新增", 20, "大数据技术", "大数据2302",
                List.of("Java"), "13100000000", "长沙");

            dao.insert(student);
            System.out.println(dao.findById("S2026888"));
            dao.updatePhone("S2026888", "13111112222");
            dao.markPracticeCompleted("S2026888", "MongoDB实验");
            dao.replace(new Student("S2026888", "整体替换", 21, "软件技术", "软件2301",
                List.of("replaceOne"), "13200000000", "上海"));
            dao.deleteById("S2026888");
        }
    }
}
