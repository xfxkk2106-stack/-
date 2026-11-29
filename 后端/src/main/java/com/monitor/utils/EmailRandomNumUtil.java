package com.monitor.utils;

import java.util.Random;

/*
    生成随机数字
 */
public class EmailRandomNumUtil {
    public static Integer getRandom() {
        //四位数字
        return new Random().nextInt(9999) + 1000;
    }
}
