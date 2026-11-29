package com.monitor.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StaticNumPortUtil {
    //<传感器，端口号>
    private static Map<String, Integer> id_port = new HashMap<>();

    public static Map<String, Integer> getId_port() {
        return id_port;
    }

}
