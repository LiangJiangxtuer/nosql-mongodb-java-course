package com.jiangliang.nosql.mongodb.dao;

import com.jiangliang.nosql.mongodb.domain.Student;
import com.jiangliang.nosql.mongodb.service.StudentQueryFactory;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.DeleteOneModel;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.InsertOneModel;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.WriteModel;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertManyResult;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 学生集合 DAO。
 *
 * <p>DAO 把 MongoCollection 的细节封装起来，课堂上可以先讲集合 API，再讲为什么项目中要封装。</p>
 */
public class StudentDao {
    private final MongoCollection<Document> students;

    public StudentDao(MongoDatabase database) {
        this.students = database.getCollection("students");
    }

    public MongoCollection<Document> collection() {
        return students;
    }

    public InsertOneResult insert(Student student) {
        return students.insertOne(student.toDocument());
    }

    public InsertManyResult insertMany(List<Student> studentList) {
        return students.insertMany(studentList.stream().map(Student::toDocument).toList());
    }

    public Optional<Student> findById(String id) {
        Document document = students.find(Filters.eq("_id", id)).first();
        return document == null ? Optional.empty() : Optional.of(Student.fromDocument(document));
    }

    public List<Student> findByMajor(String major, int skip, int limit) {
        return students.find(Filters.eq("major", major))
            .sort(Sorts.ascending("className", "name"))
            .skip(Math.max(skip, 0))
            .limit(Math.max(limit, 1))
            .map(Student::fromDocument)
            .into(new ArrayList<>());
    }

    public List<Document> findProjectedByMajor(String major, int limit) {
        return students.find(Filters.eq("major", major))
            .projection(Projections.fields(
                Projections.include("name", "major", "className"),
                Projections.excludeId()
            ))
            .sort(Sorts.ascending("className"))
            .limit(Math.max(limit, 1))
            .into(new ArrayList<>());
    }

    public List<Document> findDocuments(Bson filter, Bson projection, Bson sort, int skip, int limit) {
        return students.find(filter)
            .projection(projection)
            .sort(sort)
            .skip(Math.max(skip, 0))
            .limit(Math.max(limit, 1))
            .into(new ArrayList<>());
    }

    public long count(Bson filter) {
        return students.countDocuments(filter);
    }

    public List<String> distinctMajors() {
        return students.distinct("major", String.class).into(new ArrayList<>());
    }

    public long countByClassName(String className) {
        return students.countDocuments(Filters.eq("className", className));
    }

    public UpdateResult updatePhone(String id, String phone) {
        return students.updateOne(
            Filters.eq("_id", id),
            Updates.combine(
                Updates.set("contact.phone", phone),
                Updates.currentDate("updatedAt")
            )
        );
    }

    public UpdateResult updateFields(String id, Document fields) {
        List<Bson> updates = new ArrayList<>();
        appendSet(updates, fields, "name");
        appendSet(updates, fields, "age");
        appendSet(updates, fields, "major");
        appendSet(updates, fields, "className");
        appendSet(updates, fields, "tags");
        appendSet(updates, fields, "status");
        appendSet(updates, fields, "points");
        appendNestedSet(updates, fields, "phone", "contact.phone");
        appendNestedSet(updates, fields, "city", "contact.city");
        updates.add(Updates.currentDate("updatedAt"));
        return students.updateOne(Filters.eq("_id", id), Updates.combine(updates));
    }

    public UpdateResult addTagAndPoints(String id, String tag, int points) {
        return students.updateOne(
            Filters.eq("_id", id),
            Updates.combine(
                Updates.addToSet("tags", tag),
                Updates.inc("points", points),
                Updates.currentDate("updatedAt")
            )
        );
    }

    public UpdateResult markPracticeCompleted(String id, String tag) {
        return students.updateOne(Filters.eq("_id", id), StudentQueryFactory.practiceCompletedUpdate(tag));
    }

    public UpdateResult activateClass(String className) {
        return students.updateMany(
            Filters.eq("className", className),
            Updates.combine(
                Updates.set("status", "active"),
                Updates.inc("practiceCount", 1),
                Updates.addToSet("tags", "MongoDB"),
                Updates.currentDate("updatedAt")
            )
        );
    }

    public UpdateResult replace(Student student) {
        return students.replaceOne(
            Filters.eq("_id", student.id()),
            student.toDocument(),
            new ReplaceOptions().upsert(true)
        );
    }

    public Optional<Student> findOneAndUpdateStatus(String id, String status) {
        Document updated = students.findOneAndUpdate(
            Filters.eq("_id", id),
            Updates.combine(Updates.set("status", status), Updates.currentDate("updatedAt")),
            new com.mongodb.client.model.FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER)
        );
        return updated == null ? Optional.empty() : Optional.of(Student.fromDocument(updated));
    }

    public DeleteResult deleteById(String id) {
        return students.deleteOne(Filters.eq("_id", id));
    }

    public DeleteResult deleteByClassNameAfterCount(String className) {
        long count = countByClassName(className);
        System.out.println("将删除 " + count + " 条 className=" + className + " 的学生文档");
        return students.deleteMany(Filters.eq("className", className));
    }

    public DeleteResult deleteInactiveByMajor(String major) {
        Bson filter = Filters.and(Filters.eq("major", major), Filters.eq("status", "inactive"));
        long count = students.countDocuments(filter);
        System.out.println("将删除 " + count + " 条 major=" + major + " 且 status=inactive 的学生文档");
        return students.deleteMany(filter);
    }

    public void bulkWriteTeachingDemo() {
        List<WriteModel<Document>> requests = List.of(
            new InsertOneModel<>(new Document("_id", "S2026999").append("name", "临时学生")),
            new UpdateOneModel<>(Filters.eq("_id", "S2026002"), Updates.set("major", "人工智能技术应用")),
            new DeleteOneModel<>(Filters.eq("_id", "TEMP001"))
        );
        students.bulkWrite(requests);
    }

    public List<Student> find(Bson filter, Bson sort, int limit) {
        return students.find(filter)
            .sort(sort)
            .limit(Math.max(limit, 1))
            .map(Student::fromDocument)
            .into(new ArrayList<>());
    }

    private void appendSet(List<Bson> updates, Document fields, String key) {
        if (fields.containsKey(key)) {
            updates.add(Updates.set(key, fields.get(key)));
        }
    }

    private void appendNestedSet(List<Bson> updates, Document fields, String sourceKey, String targetKey) {
        if (fields.containsKey(sourceKey)) {
            updates.add(Updates.set(targetKey, fields.get(sourceKey)));
        }
    }
}
