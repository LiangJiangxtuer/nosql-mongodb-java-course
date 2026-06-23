package com.jiangliang.nosql.mongodb.service;

/**
 * 样例数据规模配置。
 *
 * <p>课堂默认使用 10000 名学生，便于演示分页、索引、聚合在较大数据量下的意义。
 * 单元测试和集成测试可以传入更小的配置，避免每次测试都写入大量数据。</p>
 */
public record SampleDataOptions(
    int studentCount,
    int courseCount,
    int scoreCoursesPerStudent,
    int orderCount,
    int logCount,
    String examBatch
) {
    public SampleDataOptions {
        if (studentCount <= 0) {
            throw new IllegalArgumentException("studentCount 必须大于 0");
        }
        if (courseCount <= 0) {
            throw new IllegalArgumentException("courseCount 必须大于 0");
        }
        if (scoreCoursesPerStudent < 0) {
            throw new IllegalArgumentException("scoreCoursesPerStudent 不能小于 0");
        }
        if (orderCount < 0 || logCount < 0) {
            throw new IllegalArgumentException("orderCount 和 logCount 不能小于 0");
        }
        examBatch = examBatch == null || examBatch.isBlank() ? "2026期末" : examBatch.trim();
    }

    public static SampleDataOptions largeTeaching() {
        return new SampleDataOptions(10_000, 30, 5, 2_000, 2_000, "2026期末");
    }

    public static SampleDataOptions smallForTest() {
        return new SampleDataOptions(120, 8, 4, 40, 40, "2026期末");
    }

    public int effectiveScoreCoursesPerStudent() {
        return Math.min(scoreCoursesPerStudent, courseCount);
    }

    public int scoreCount() {
        return studentCount * effectiveScoreCoursesPerStudent();
    }
}
