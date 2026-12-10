package com.mars.deimos;

import com.google.common.collect.Lists;
import com.mars.deimos.config.DeimosConfig;

import java.util.List;

public class DeimosConfigTest extends DeimosConfig {
    @Entry public static int test_negative = -1;
    @Entry public static float test_float = -1.090f;
    @Entry public static boolean test_bool = true;
    @Entry public static String test_string = "ahoj wusup grüß gott";
    @Entry public static List<String> test_string_list = Lists.newArrayList(
            "minecraft:dispenser",
            "minecraft:dropper",
            "minecraft:lever",
            "minecraft:observer",
            "minecraft:piston"
    );
}
