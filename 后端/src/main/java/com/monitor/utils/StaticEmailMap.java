package com.monitor.utils;


import java.util.HashMap;
import java.util.Map;

public class StaticEmailMap {
    private static Map<String, String> map = new HashMap<>();           //存放验证码
    public static Map<String,String> getToken() {
        return map;
    }
}
