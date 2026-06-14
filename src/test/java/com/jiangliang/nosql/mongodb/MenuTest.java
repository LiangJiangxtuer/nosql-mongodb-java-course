package com.jiangliang.nosql.mongodb;

import com.jiangliang.nosql.mongodb.cli.Menu;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTest {

    @Test
    void parses_known_menu_choice() {
        assertEquals(Menu.SEED_DATA, Menu.fromChoice("1").orElseThrow());
        assertEquals(Menu.EXIT, Menu.fromChoice("0").orElseThrow());
    }

    @Test
    void rejects_unknown_menu_choice() {
        assertTrue(Menu.fromChoice("99").isEmpty());
        assertTrue(Menu.fromChoice("abc").isEmpty());
    }
}
