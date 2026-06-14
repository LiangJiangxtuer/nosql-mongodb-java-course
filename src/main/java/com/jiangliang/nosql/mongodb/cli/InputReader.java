package com.jiangliang.nosql.mongodb.cli;

import java.util.Scanner;

public class InputReader {
    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("输入不能为空，请重新输入。");
        }
    }

    public int readInt(String prompt) {
        while (true) {
            String value = readRequired(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.println("请输入整数。");
            }
        }
    }
}
