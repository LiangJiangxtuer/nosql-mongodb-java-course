package com.jiangliang.nosql.mongodb.service;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.conversions.Bson;

import java.util.List;

/**
 * 查询、更新、排序、投影构造器示例。
 *
 * <p>把 Filters / Updates / Sorts / Projections 放到一个类中，方便学生对照 Shell 写法。</p>
 */
public final class StudentQueryFactory {

    private StudentQueryFactory() {
    }

    public static Bson majorAgeAndClasses(String major, int minAge, List<String> classNames) {
        return Filters.and(
            Filters.eq("major", major),
            Filters.gte("age", minAge),
            Filters.in("className", classNames)
        );
    }

    public static Bson comparisonAndLogicDemo() {
        return Filters.or(
            Filters.and(Filters.eq("major", "大数据技术"), Filters.gte("age", 20)),
            Filters.and(Filters.eq("major", "人工智能技术应用"), Filters.lt("age", 22))
        );
    }

    public static Bson extendedComparisonDemo() {
        return Filters.and(
            Filters.ne("status", "blocked"),
            Filters.gt("points", 0),
            Filters.lte("age", 25),
            Filters.nin("className", List.of("测试班级", "临时班级")),
            Filters.not(Filters.regex("name", "^临时"))
        );
    }

    public static Bson existsAndTypeDemo() {
        return Filters.and(Filters.exists("contact.phone", true), Filters.type("age", "int"));
    }

    public static Bson arrayAndRegexDemo() {
        return Filters.and(Filters.eq("tags", "MongoDB"), Filters.regex("name", "^张"));
    }

    public static Bson textSearchDemo(String keyword) {
        return Filters.text(keyword);
    }

    public static Bson unsafeWhereDemo() {
        return new org.bson.Document("$where", "function() { return this.age >= 18; }");
    }

    public static Bson practiceCompletedUpdate(String tag) {
        return Updates.combine(
            Updates.set("status", "active"),
            Updates.inc("points", 10),
            Updates.inc("practiceCount", 1),
            Updates.addToSet("tags", tag),
            Updates.currentDate("updatedAt")
        );
    }

    public static Bson numericUpdateDemo() {
        return Updates.combine(
            Updates.inc("points", 5),
            Updates.mul("points", 1.1),
            Updates.max("bestScore", 100),
            Updates.min("lowestScore", 0)
        );
    }

    public static Bson fieldUpdateDemo() {
        return Updates.combine(
            Updates.rename("phone", "contact.phone"),
            Updates.unset("temporary"),
            Updates.currentDate("updatedAt")
        );
    }

    public static Bson arrayUpdateDemo() {
        return Updates.combine(
            Updates.push("tags", "Java"),
            Updates.addToSet("tags", "MongoDB"),
            Updates.pull("tags", "临时"),
            Updates.pullAll("tags", List.of("过期", "重复")),
            Updates.popFirst("history"),
            Updates.popLast("history")
        );
    }

    public static Bson defaultSort() {
        return Sorts.orderBy(Sorts.ascending("className"), Sorts.descending("points"));
    }

    public static Bson basicProjection() {
        return Projections.fields(
            Projections.include("name", "major", "className"),
            Projections.excludeId()
        );
    }
}
