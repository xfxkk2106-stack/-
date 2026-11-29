package com.monitor.pojo;

import java.util.Date;

public class ConsultToHtmlBean extends ConsultMsgBean {
    private String name;    //名称
    private Integer todayP;    //今日用电量
    private String consultTimeStr;  //日期

    public String getConsultTimeStr() {
        return consultTimeStr;
    }

    public void setConsultTimeStr(String consultTimeStr) {
        this.consultTimeStr = consultTimeStr;
    }

    public Integer getTodayP() {
        return todayP;
    }

    public void setTodayP(Integer todayP) {
        this.todayP = todayP;
    }

    public ConsultToHtmlBean(ConsultMsgBean c, String name) {
        super(c.getId(), c.getConsultTime(), c.getTemperature(), c.getHumidity(), c.getRoomId(),c.getV(),c.getI(),c.getP(),c.isKg(),c.isState());
        this.name = name;
    }
    public ConsultToHtmlBean(ConsultMsgBean c, String name,Integer todayp,String consultTimeStr) {
        super(c.getId(), c.getConsultTime(), c.getTemperature(), c.getHumidity(), c.getRoomId(),c.getV(),c.getI(),c.getP(),c.isKg(),c.isState());
        this.name = name;
        this.todayP = todayp;
        this.consultTimeStr = consultTimeStr;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ConsultToHtmlBean(String name) {
        this.name = name;
    }

    public ConsultToHtmlBean() {
    }

    @Override
    public String toString() {
        return "ConsultToHtmlBean{" +
                "name='" + name + '\'' +
                ", todayP=" + todayP +
                ", consultTimeStr='" + consultTimeStr + '\'' +
                super.toString()+'}';
    }

}
