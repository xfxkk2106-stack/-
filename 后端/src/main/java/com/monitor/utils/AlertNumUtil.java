package com.monitor.utils;

import com.monitor.pojo.WarnConfigBean;

import javax.xml.crypto.Data;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author qxk
 * @create 2024-07-10-12:56
 * <p>
 * 应在数据库中建立config表单，并将其存入，并在初始化阶段将其赋值
 */
public class AlertNumUtil {

    /*
        警告间隔提醒时间,默认10分钟
     */
    public static long alterTime = 1000 * 60 * 10;      //默认10分钟提醒一次

    /*
        记录下一次提醒时间（设置默认值）
     */
    public static Date nextAlertTime = new Date();

    /*
     *   room_warn <id_key,warnBean>
     * */
    private static Map<String, WarnConfigBean> room_warn = new HashMap<>();

    public static Map<String, WarnConfigBean> getRoom_warn() {
        return room_warn;
    }

    /*
        roomId 对应 roomName
     */
    private static Map<String, String> map = new HashMap<>();

    public static Map<String, String> getMap() {
        return map;
    }


}
