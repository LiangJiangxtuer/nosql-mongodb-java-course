package com.jiangliang.nosql.mongodb.examples.document;

import com.jiangliang.nosql.mongodb.domain.Student;
import org.bson.Document;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Document 示例：构造器、append、put、parse、toJson、类型化读取、嵌套文档、数组、Map。
 */
public class DocumentExamples {

    public static void main(String[] args) {
        Document student = new Document("_id", "S2026001")
            .append("name", "张三")
            .append("age", 20)
            .append("tags", Arrays.asList("Python", "MongoDB"))
            .append("contact", new Document("phone", "13800000000").append("city", "长沙"));

        student.put("major", "大数据技术");
        System.out.println(student.toJson());

        Document parsed = Document.parse("""
            {"_id":"S2026002","name":"李四","age":21,"tags":["Java"],"contact":{"city":"南京"}}
            """);
        String name = parsed.getString("name");
        List<String> tags = parsed.getList("tags", String.class);
        System.out.println(name + " " + tags);

        Map<String, Object> values = new HashMap<>();
        values.put("className", "大数据2301");
        values.put("points", 20);
        parsed.putAll(values);

        Student typed = Student.fromDocument(parsed);
        System.out.println(typed);
    }
}
