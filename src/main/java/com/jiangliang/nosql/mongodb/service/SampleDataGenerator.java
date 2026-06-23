package com.jiangliang.nosql.mongodb.service;

import com.jiangliang.nosql.mongodb.domain.Course;
import com.jiangliang.nosql.mongodb.domain.OrderDocument;
import com.jiangliang.nosql.mongodb.domain.OperationLog;
import com.jiangliang.nosql.mongodb.domain.ScoreRecord;
import com.jiangliang.nosql.mongodb.domain.Student;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 生成确定性的课堂数据。
 *
 * <p>这里不用随机数，是为了让教师演示、学生实验和自动化测试得到相同的集合规模和字段分布。</p>
 */
public final class SampleDataGenerator {
    private static final String[] MAJORS = {
        "大数据技术", "人工智能技术应用", "软件技术", "云计算技术应用", "信息安全技术应用",
        "计算机网络技术", "物联网应用技术", "移动应用开发", "数字媒体技术", "电子商务"
    };
    private static final String[] MAJOR_PREFIXES = {
        "大数据", "人工智能", "软件", "云计算", "信安", "网络", "物联网", "移动", "数媒", "电商"
    };
    private static final String[] CITIES = {
        "长沙", "南京", "武汉", "杭州", "成都", "广州", "深圳", "西安", "郑州", "合肥"
    };
    private static final String[] NAMES = {
        "张明", "李华", "王磊", "赵敏", "钱程", "孙悦", "周宁", "吴迪", "郑宇", "冯雪",
        "陈晨", "蒋亮", "何洋", "罗楠", "谢涛", "唐静", "余航", "姚远", "邓超", "彭博"
    };
    private static final String[] COURSE_NAMES = {
        "NoSQL数据库技术", "Java程序设计", "Python数据分析", "数据结构", "操作系统",
        "计算机网络", "Linux系统管理", "Web前端开发", "软件测试技术", "云原生应用开发",
        "机器学习基础", "数据仓库与ETL", "Spark大数据处理", "Hadoop生态实践", "网络安全基础",
        "移动应用开发", "微服务架构", "数据库原理", "数据可视化", "项目综合实训",
        "算法设计", "信息系统分析", "容器技术", "DevOps实践", "物联网工程导论",
        "电子商务运营", "数字媒体设计", "职业素养", "创新创业实践", "毕业设计指导"
    };
    private static final String[] TEACHERS = {
        "蒋亮", "王老师", "李老师", "赵老师", "陈老师", "刘老师", "周老师", "吴老师"
    };
    private static final String[] ITEM_NAMES = {
        "教材", "实验本", "U盘", "鼠标", "键盘", "网线", "云实验券", "打印服务"
    };

    private SampleDataGenerator() {
    }

    public static SampleDataSet generate(SampleDataOptions options) {
        List<Student> students = students(options.studentCount());
        List<Course> courses = courses(options.courseCount());
        List<ScoreRecord> scores = scores(students, courses, options);
        List<Document> orders = orders(students, options.orderCount());
        List<Document> logs = logs(options.logCount());
        return new SampleDataSet(students, courses, scores, orders, logs);
    }

    private static List<Student> students(int count) {
        List<Student> students = new ArrayList<>(count);
        Date now = new Date();
        for (int i = 0; i < count; i++) {
            int majorIndex = i % MAJORS.length;
            int classNumber = 2301 + (i / MAJORS.length) % 6;
            List<String> tags = tagsFor(i);
            students.add(new Student(
                "S" + (2_026_001 + i),
                NAMES[i % NAMES.length] + String.format("%04d", i + 1),
                18 + (i % 7),
                MAJORS[majorIndex],
                MAJOR_PREFIXES[majorIndex] + classNumber,
                tags,
                String.format("13%09d", i + 1),
                CITIES[i % CITIES.length],
                i % 17 == 0 ? "inactive" : "active",
                (i * 7) % 100,
                i % 12,
                now,
                now
            ));
        }
        return students;
    }

    private static List<String> tagsFor(int index) {
        List<String> tags = new ArrayList<>();
        if (index % 2 == 0) {
            tags.add("MongoDB");
        }
        if (index % 3 == 0) {
            tags.add("Java");
        }
        if (index % 5 == 0) {
            tags.add("Python");
        }
        if (index % 7 == 0) {
            tags.add("班委");
        }
        if (tags.isEmpty()) {
            tags.add("数据库");
        }
        return tags;
    }

    private static List<Course> courses(int count) {
        List<Course> courses = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            courses.add(new Course(
                String.format("C%03d", i + 1),
                COURSE_NAMES[i % COURSE_NAMES.length],
                2 + (i % 3),
                TEACHERS[i % TEACHERS.length]
            ));
        }
        return courses;
    }

    private static List<ScoreRecord> scores(List<Student> students, List<Course> courses, SampleDataOptions options) {
        int coursesPerStudent = options.effectiveScoreCoursesPerStudent();
        List<ScoreRecord> scores = new ArrayList<>(students.size() * coursesPerStudent);
        int sequence = 1;
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            for (int j = 0; j < coursesPerStudent; j++) {
                Course course = courses.get((i + j) % courses.size());
                int score = 40 + Math.floorMod(i * 11 + j * 13, 61);
                scores.add(new ScoreRecord(
                    String.format("SC%07d", sequence++),
                    student.id(),
                    course.id(),
                    options.examBatch(),
                    score
                ));
            }
        }
        return scores;
    }

    private static List<Document> orders(List<Student> students, int count) {
        List<Document> orders = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            List<Document> items = new ArrayList<>();
            int itemCount = 1 + (i % 3);
            double total = 0;
            for (int j = 0; j < itemCount; j++) {
                double price = 8 + ((i + j) % 11) * 6;
                int quantity = 1 + ((i + j) % 2);
                total += price * quantity;
                items.add(new Document("name", ITEM_NAMES[(i + j) % ITEM_NAMES.length])
                    .append("price", price)
                    .append("quantity", quantity));
            }
            orders.add(new OrderDocument(
                String.format("O%06d", i + 1),
                students.get(i % students.size()).id(),
                items,
                total
            ).toDocument());
        }
        return orders;
    }

    private static List<Document> logs(int count) {
        List<Document> logs = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String action = switch (i % 5) {
                case 0 -> "seed";
                case 1 -> "insert";
                case 2 -> "update";
                case 3 -> "aggregate";
                default -> "index";
            };
            logs.add(new OperationLog(action, "teacher", "课堂演示日志 " + (i + 1)).toDocument());
        }
        return logs;
    }
}
