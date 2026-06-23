package com.jiangliang.nosql.mongodb;

import com.jiangliang.nosql.mongodb.service.SampleDataGenerator;
import com.jiangliang.nosql.mongodb.service.SampleDataOptions;
import com.jiangliang.nosql.mongodb.service.SampleDataSet;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SampleDataGeneratorTest {

    @Test
    void large_teaching_data_contains_10000_students_and_scaled_related_collections() {
        SampleDataSet dataSet = SampleDataGenerator.generate(SampleDataOptions.largeTeaching());

        assertEquals(10_000, dataSet.students().size());
        assertEquals(30, dataSet.courses().size());
        assertEquals(50_000, dataSet.scores().size());
        assertEquals(2_000, dataSet.orders().size());
        assertEquals(2_000, dataSet.logs().size());

        HashSet<String> studentIds = new HashSet<>();
        dataSet.students().forEach(student -> studentIds.add(student.id()));
        assertEquals(10_000, studentIds.size());
        assertTrue(dataSet.students().stream().anyMatch(student -> student.tags().contains("MongoDB")));
    }

    @Test
    void custom_data_size_keeps_score_count_tied_to_student_and_course_settings() {
        SampleDataOptions options = new SampleDataOptions(12, 4, 3, 5, 6, "2026期中");
        SampleDataSet dataSet = SampleDataGenerator.generate(options);

        assertEquals(12, dataSet.students().size());
        assertEquals(4, dataSet.courses().size());
        assertEquals(36, dataSet.scores().size());
        assertEquals(5, dataSet.orders().size());
        assertEquals(6, dataSet.logs().size());
        assertEquals("2026期中", dataSet.scores().get(0).examBatch());
    }
}
