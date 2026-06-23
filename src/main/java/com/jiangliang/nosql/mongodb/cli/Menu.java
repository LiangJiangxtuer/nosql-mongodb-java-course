package com.jiangliang.nosql.mongodb.cli;

import java.util.Arrays;
import java.util.Optional;

public enum Menu {
    EXIT("0", "退出"),
    SEED_DATA("1", "初始化 10000 名学生样例数据"),
    ADD_STUDENT("2", "新增学生"),
    FIND_STUDENT("3", "按学号查询学生"),
    LIST_BY_MAJOR("4", "按专业分页查询"),
    UPDATE_PHONE("5", "修改手机号"),
    COMPLETE_PRACTICE("6", "完成实验并组合更新"),
    DELETE_STUDENT("7", "删除学生"),
    SCORE_REPORT("8", "成绩聚合报表"),
    LIST_INDEXES("9", "查看索引"),
    DB_STATS("10", "runCommand 查看 dbStats");

    private final String choice;
    private final String title;

    Menu(String choice, String title) {
        this.choice = choice;
        this.title = title;
    }

    public String choice() {
        return choice;
    }

    public String title() {
        return title;
    }

    public static Optional<Menu> fromChoice(String choice) {
        return Arrays.stream(values())
            .filter(menu -> menu.choice.equals(choice == null ? "" : choice.trim()))
            .findFirst();
    }
}
