package com.jiangliang.nosql.mongodb.examples.updates;

import com.jiangliang.nosql.mongodb.examples.ExamplePrinter;
import com.jiangliang.nosql.mongodb.service.StudentQueryFactory;

/**
 * Updates、Sorts、Projections 示例。
 */
public class UpdatesAndHelpersExamples {

    public static void main(String[] args) {
        ExamplePrinter.printBson("组合更新", StudentQueryFactory.practiceCompletedUpdate("MongoDB"));
        ExamplePrinter.printBson("数字字段更新", StudentQueryFactory.numericUpdateDemo());
        ExamplePrinter.printBson("字段重命名与当前时间", StudentQueryFactory.fieldUpdateDemo());
        ExamplePrinter.printBson("数组更新", StudentQueryFactory.arrayUpdateDemo());
        ExamplePrinter.printBson("排序", StudentQueryFactory.defaultSort());
        ExamplePrinter.printBson("投影", StudentQueryFactory.basicProjection());
    }
}
