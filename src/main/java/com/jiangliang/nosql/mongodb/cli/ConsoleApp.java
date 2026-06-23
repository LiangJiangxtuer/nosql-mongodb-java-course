package com.jiangliang.nosql.mongodb.cli;

import com.jiangliang.nosql.mongodb.config.AppConfig;
import com.jiangliang.nosql.mongodb.config.MongoClientFactory;
import com.jiangliang.nosql.mongodb.dao.StudentDao;
import com.jiangliang.nosql.mongodb.domain.Student;
import com.jiangliang.nosql.mongodb.service.CommandService;
import com.jiangliang.nosql.mongodb.service.IndexService;
import com.jiangliang.nosql.mongodb.service.SampleDataSeeder;
import com.jiangliang.nosql.mongodb.service.ScoreReportService;
import com.jiangliang.nosql.mongodb.service.StudentService;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {

    public static void main(String[] args) {
        AppConfig config = AppConfig.fromEnvironment();
        try (MongoClient client = MongoClientFactory.create(config)) {
            MongoClientFactory.ping(client);
            MongoDatabase database = MongoClientFactory.database(client, config);
            run(database);
        }
    }

    private static void run(MongoDatabase database) {
        InputReader input = new InputReader(new Scanner(System.in));
        StudentDao studentDao = new StudentDao(database);
        StudentService studentService = new StudentService(studentDao);
        ScoreReportService reportService = new ScoreReportService(database);
        IndexService indexService = new IndexService(database);
        CommandService commandService = new CommandService(database);

        boolean running = true;
        while (running) {
            printMenu();
            Menu menu = Menu.fromChoice(input.readRequired("请选择：")).orElse(null);
            if (menu == null) {
                System.out.println("未知菜单项。");
                continue;
            }
            switch (menu) {
                case EXIT -> running = false;
                case SEED_DATA -> {
                    Document summary = new SampleDataSeeder(database).reset();
                    System.out.println("样例数据已初始化：" + summary.toJson());
                }
                case ADD_STUDENT -> addStudent(input, studentService);
                case FIND_STUDENT -> studentService.findById(input.readRequired("学号："))
                    .ifPresentOrElse(System.out::println, () -> System.out.println("未找到学生。"));
                case LIST_BY_MAJOR -> studentService.findByMajor(input.readRequired("专业："), 1, 10)
                    .forEach(System.out::println);
                case UPDATE_PHONE -> studentService.updatePhone(input.readRequired("学号："), input.readRequired("新手机号："));
                case COMPLETE_PRACTICE -> studentService.completePractice(input.readRequired("学号："), "MongoDB");
                case DELETE_STUDENT -> studentService.deleteStudent(input.readRequired("学号："));
                case SCORE_REPORT -> reportService.averageScoreByCourse("2026期末")
                    .forEach(doc -> System.out.println(doc.toJson()));
                case LIST_INDEXES -> indexService.listStudentIndexes()
                    .forEach(index -> System.out.println(index.toJson()));
                case DB_STATS -> System.out.println(commandService.dbStats().toJson());
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        Arrays.stream(Menu.values())
            .forEach(menu -> System.out.printf("%s. %s%n", menu.choice(), menu.title()));
    }

    private static void addStudent(InputReader input, StudentService studentService) {
        Student student = new Student(
            input.readRequired("学号："),
            input.readRequired("姓名："),
            input.readInt("年龄："),
            input.readRequired("专业："),
            input.readRequired("班级："),
            List.of("MongoDB"),
            input.readRequired("手机号："),
            input.readRequired("城市：")
        );
        studentService.addStudent(student);
    }
}
