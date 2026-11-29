package com.monitor.utils;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.monitor.controller.ServerController;
import com.monitor.pojo.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 *  判断数据是否超限
 */
public class TemHumSuperMe {

    //如果超限，直接发送邮箱
    public static Boolean judgeSuperMe(ConsultMsgBean c){
        ConfigSBean sBean = ServerController.serverController.queryConfigS().get(0);              //项目开启情况

        //返回值
        Boolean token = true;

//        //查询id相关的Room设备信息
        List<RoomBean> roomBeans = ServerController.serverController.queryRoom(new QueryWrapper<RoomBean>().eq("room_id", c.getRoomId()));
        if(roomBeans.size() ==0)
            return null;
        RoomBean roomBean = roomBeans.get(0);

        //查询room相关的数据界限 by id
        List<WarnConfigBean> warnConfigBeans = ServerController.serverController.queryWarn(new QueryWrapper<WarnConfigBean>().eq("r_id", c.getRoomId()));
        WarnConfigBean w = warnConfigBeans.get(0);

        //查询管理员设置的Email账户（在管理员身上）
        String email = ServerController.serverController.queryUser(new QueryWrapper<UserBean>().eq("id", 1)).get(0).getEmail();

        boolean emailToken = email != null && new Date().getTime() >= AlertNumUtil.nextAlertTime.getTime();       //是否发送Email
        if(c.getTemperature() != null && sBean.isTem()){         //如果有温度数据,并且Tem项目处于打开状态
            if (!(c.getTemperature() >=(w.getTemEnd()==null?-999999999:w.getTemEnd()) && c.getTemperature() <= (w.getTemStart() == null?999999999:w.getTemStart()))) {
                token = false;
//              邮箱发送
                if(emailToken)
                    ServerController.serverController.getEmailSendUtil().sendThymeleafMail("：数据实时监控中心：数据超限提醒",email,w.getTemStart()+" ~ "+w.getTemEnd(),c.getTemperature(),roomBean.getRoomName(),"温度");
            }}
        if(c.getHumidity() != null && sBean.isHum())         //湿度
            if (!(c.getHumidity() >= (w.getHumEnd() == null ? -999999999:w.getHumEnd()) && c.getHumidity() <= (w.getHumStart()==null?999999999:w.getHumStart()))) {
                token = false;
                if(emailToken)
                    ServerController.serverController.getEmailSendUtil().sendThymeleafMail("：数据实时监控中心：数据超限提醒",email,w.getHumStart()+" ~ "+w.getHumEnd(),c.getHumidity(),roomBean.getRoomName(),"湿度");
            }
        if(c.getV() != null && sBean.isV())
            if (!(c.getV() >= (w.getvEnd()== null ? -999999999:w.getvEnd()) && c.getV() <= (w.getvStart()== null ? 999999999:w.getvStart()))) {
                token = false;
                if (emailToken)
                    ServerController.serverController.getEmailSendUtil().sendThymeleafMail("：数据实时监控中心：数据超限提醒",email,w.getvStart()+" ~ "+w.getvEnd(),c.getV(),roomBean.getRoomName(),"电压");
            }
        if(c.getI() != null && sBean.isI())
            if (!(c.getI() >= (w.getiEnd()== null ? -999999999:w.getiEnd()) && c.getI() <= (w.getiStart()== null ? 999999999:w.getiStart()))) {

                token = false;
                if (emailToken)
                    ServerController.serverController.getEmailSendUtil().sendThymeleafMail("：数据实时监控中心：数据超限提醒",email,w.getiStart()+" ~ "+w.getiEnd(),c.getI(),roomBean.getRoomName(),"电流");
            }
        if(c.getP() != null && sBean.isP())        //用电量
            if ((c.getP() > (w.getP()== null ? 999999999:w.getP()))) {
                token = false;
                if (emailToken)
                    ServerController.serverController.getEmailSendUtil().sendThymeleafMail("：数据实时监控中心：数据超限提醒",email,w.getP()+"",c.getP(),roomBean.getRoomName(),"用电量");
            }
        //已发送email 设置下次提醒时间
        if(emailToken)
            AlertNumUtil.nextAlertTime.setTime(new Date().getTime()+AlertNumUtil.alterTime);



        return token;
    }
}
