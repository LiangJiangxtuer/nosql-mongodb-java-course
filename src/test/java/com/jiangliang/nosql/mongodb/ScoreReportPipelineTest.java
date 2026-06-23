package com.jiangliang.nosql.mongodb;

import com.jiangliang.nosql.mongodb.service.ScoreReportService;
import com.mongodb.MongoClientSettings;
import org.bson.BsonDocument;
import org.bson.conversions.Bson;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoreReportPipelineTest {

    @Test
    void major_summary_pipeline_contains_lookup_unwind_group_and_sort() {
        String json = pipelineJson(ScoreReportService.majorScoreSummaryPipeline("2026期末"));

        assertTrue(json.contains("$lookup"));
        assertTrue(json.contains("$unwind"));
        assertTrue(json.contains("$group"));
        assertTrue(json.contains("avgScore"));
        assertTrue(json.contains("$sort"));
    }

    @Test
    void top_students_pipeline_contains_two_group_stages_for_student_ranking() {
        String json = pipelineJson(ScoreReportService.topStudentsPipeline("2026期末", 20));

        assertTrue(json.contains("$group"));
        assertTrue(json.contains("courseCount"));
        assertTrue(json.contains("totalScore"));
        assertTrue(json.contains("$limit"));
    }

    private String pipelineJson(List<Bson> pipeline) {
        StringBuilder builder = new StringBuilder();
        for (Bson stage : pipeline) {
            BsonDocument bson = stage.toBsonDocument(BsonDocument.class, MongoClientSettings.getDefaultCodecRegistry());
            builder.append(bson.toJson());
        }
        return builder.toString();
    }
}
