package com.jiangliang.nosql.mongodb.examples.filters;

import com.jiangliang.nosql.mongodb.examples.ExamplePrinter;
import com.jiangliang.nosql.mongodb.service.StudentQueryFactory;

import java.util.List;

/**
 * Filters 工具类示例：比较、集合、逻辑、存在、类型、数组、正则、文本搜索。
 */
public class FiltersExamples {

    public static void main(String[] args) {
        ExamplePrinter.printBson("比较 + 集合 + 逻辑",
            StudentQueryFactory.majorAgeAndClasses("大数据技术", 20, List.of("大数据2301", "大数据2302")));
        ExamplePrinter.printBson("or / and", StudentQueryFactory.comparisonAndLogicDemo());
        ExamplePrinter.printBson("ne / gt / lte / nin / not", StudentQueryFactory.extendedComparisonDemo());
        ExamplePrinter.printBson("exists / type", StudentQueryFactory.existsAndTypeDemo());
        ExamplePrinter.printBson("数组 / regex", StudentQueryFactory.arrayAndRegexDemo());
        ExamplePrinter.printBson("text", StudentQueryFactory.textSearchDemo("张三"));
        ExamplePrinter.printBson("where 不推荐", StudentQueryFactory.unsafeWhereDemo());
    }
}
