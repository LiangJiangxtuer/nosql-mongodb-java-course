package com.jiangliang.nosql.mongodb;

import com.jiangliang.nosql.mongodb.service.StudentQueryFactory;
import com.mongodb.MongoClientSettings;
import org.bson.BsonDocument;
import org.bson.conversions.Bson;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentQueryFactoryTest {

    @Test
    void builds_filter_for_major_age_and_candidate_classes() {
        Bson filter = StudentQueryFactory.majorAgeAndClasses(
            "大数据技术",
            20,
            List.of("大数据2301", "大数据2302")
        );

        BsonDocument bson = filter.toBsonDocument(BsonDocument.class, MongoClientSettings.getDefaultCodecRegistry());

        assertTrue(bson.containsKey("$and"));
        assertEquals(3, bson.getArray("$and").size());
        assertTrue(bson.toJson().contains("$gte"));
        assertTrue(bson.toJson().contains("$in"));
    }

    @Test
    void builds_combined_update_for_practice_completion() {
        Bson update = StudentQueryFactory.practiceCompletedUpdate("MongoDB");

        BsonDocument bson = update.toBsonDocument(BsonDocument.class, MongoClientSettings.getDefaultCodecRegistry());

        assertTrue(bson.containsKey("$set"));
        assertTrue(bson.containsKey("$inc"));
        assertTrue(bson.containsKey("$addToSet"));
        assertTrue(bson.containsKey("$currentDate"));
    }
}
