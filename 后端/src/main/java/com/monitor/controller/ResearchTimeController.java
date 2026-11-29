package com.monitor.controller;

import com.monitor.pojo.LogBean;
import com.monitor.utils.AlertNumUtil;
import com.monitor.utils.GetIpUtil;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Date;

/**
 * @author qxk
 * @create 2024-07-10-13:00
 * 设置查询间隔时间
 */

@Controller
public class ResearchTimeController {
    /*
    *   提醒时间间隔
    * */
    @RequestMapping("/SelectTime")
    public String SelectTime(String time) {
        if(time == null || time == "")
            return "Monitor";
        if (Integer.parseInt(time) >= 10) {
            //更新时间间隔
            AlertNumUtil.alterTime = Integer.parseInt(time) * 1000;
            /*
            更新下次提醒时间
            两种方案：
                1. 设置提醒时间间隔之后，下次提醒时间为 当前时间+提醒时间间隔（相当于 设置后 将不会初始化时间间隔配置，而已遵循现在的配置）
                2. 设置提醒时间间隔之后，下次提醒时间为：当前。（相当于设置后，将会初始化时间间隔配置）
             */
            AlertNumUtil.nextAlertTime.setTime(new Date().getTime()+AlertNumUtil.alterTime);
        }

        return "Monitor";
    }

}
