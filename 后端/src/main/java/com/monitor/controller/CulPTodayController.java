package com.monitor.controller;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

/*
 * 记录每日用电量c
 * */
@Controller
public class CulPTodayController {

    /*
    * room_id&P
    * */
    private static Map<String,Integer> nums = new HashMap<>();       //scanServer实时传过来的累加用电量
    private static Map<String,Integer> pNums = nums;       //截至今日0点的累加用电量(用户计算今日用电量）


    public static Map<String, Integer> getpNums() {
        return pNums;
    }

    public static Integer getToday(String id) {
        if(pNums.get(id)==null)
            pNums.put(id,0);
        return nums.get(id) -  pNums.get(id);
    }

    public static Map<String, Integer> getNums() {
        return nums;
    }

    /*
    *     定时任务 每日0点执行一次
    *     每日0点记录用电量，以便计算今日用电量
    * */
    @Scheduled(cron = "0 0 0 * * ?")
    public void sendMsg() {
        //将此时的累加用电量赋值给pNums
        pNums = nums;
    }
}
