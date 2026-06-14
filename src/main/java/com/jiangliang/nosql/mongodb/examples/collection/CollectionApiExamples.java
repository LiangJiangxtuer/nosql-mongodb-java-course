package com.jiangliang.nosql.mongodb.examples.collection;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.jiangliang.nosql.mongodb.dao.StudentDao;
import com.jiangliang.nosql.mongodb.domain.Student;
import com.jiangliang.nosql.mongodb.service.SampleDataSeeder;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.Document;

import java.util.List;

/**
 * MongoCollection 示例：count、distinct、find、projection、sort、skip、limit。
 */
public class CollectionApiExamples {

    public static void main(String[] args) {
        AppConfig config = AppConfig.fromEnvironment();
        try (MongoClient client = MongoClientFactory.create(config)) {
            MongoDatabase database = MongoClientFactory.database(client, config);
            new SampleDataSeeder(database).reset();

            StudentDao dao = new StudentDao(database);
            MongoCollection<Document> students = dao.collection();

            System.out.println("学生总数：" + students.countDocuments());
            System.out.println("估算数量：" + students.estimatedDocumentCount());
            System.out.println("专业列表：" + dao.distinctMajors());

            students.find(Filters.eq("major", "大数据技术"))
                .projection(Projections.fields(Projections.include("name", "major", "className"), Projections.excludeId()))
                .sort(Sorts.ascending("className"))
                .skip(0)
                .limit(3)
                .forEach(doc -> System.out.println(doc.toJson()));

            dao.insert(new Student("TEMP001", "临时学生", 18, "测试专业", "测试班级",
                List.of("临时"), "13000000000", "测试城市"));
            students.findOneAndUpdate(Filters.eq("_id", "TEMP001"), Updates.set("status", "updated"));
            dao.bulkWriteTeachingDemo();
        }
    }
}
