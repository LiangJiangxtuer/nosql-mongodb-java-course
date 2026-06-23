package com.jiangliang.nosql.mongodb;

import com.jiangliang.nosql.mongodb.web.WebParameters;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WebSupportTest {

    @Test
    void parses_url_query_and_decodes_chinese_values() {
        Map<String, String> params = WebParameters.parseQuery("major=%E5%A4%A7%E6%95%B0%E6%8D%AE%E6%8A%80%E6%9C%AF&page=2&size=20");

        assertEquals("大数据技术", params.get("major"));
        assertEquals(2, WebParameters.intParam(params, "page", 1, 1, 100));
        assertEquals(20, WebParameters.intParam(params, "size", 10, 1, 200));
    }

    @Test
    void clamps_integer_parameters_to_teaching_limits() {
        Map<String, String> params = WebParameters.parseQuery("page=-10&size=9999");

        assertEquals(1, WebParameters.intParam(params, "page", 1, 1, 100));
        assertEquals(200, WebParameters.intParam(params, "size", 10, 1, 200));
    }
}
