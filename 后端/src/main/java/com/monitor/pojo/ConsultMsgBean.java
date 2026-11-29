package com.monitor.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

/**
 * @author qxk
 * @create 2024-07-02-18:18
 */
/*
    与数据库类型不一致，需要修改
 */
@TableName("ConsultMsg")
public class ConsultMsgBean {
    @TableId(value = "id", type = IdType.AUTO)     //对应数据库中的主键自增
    private Integer id;     //key

    @TableField("consult_time")
    private Date consultTime;    //查询时间

    @TableField("temperature")
    private Double temperature;    //温度

    @TableField("humidity")
    private Double humidity;    //湿度

    @TableField("room_id")
    private String roomId;    //采集卡ID_外键

    private String roomName;    //防止修改传感器名称后，历史记录也会随之改变。

    private Double v;       //电压

    private Double i;       //电流

    private Integer p;       //用电量

    private boolean kg;       //开关

    private boolean state;       //采集状态

    public ConsultMsgBean(Integer id, Date consultTime, Double temperature, Double humidity, String roomId, Double v, Double i, Integer p, boolean kg, boolean state) {
        this.id = id;
        this.consultTime = consultTime;
        this.temperature = temperature;
        this.humidity = humidity;
        this.roomId = roomId;
        this.v = v;
        this.i = i;
        this.p = p;
        this.kg = kg;
        this.state = state;
    }


    public boolean isState() {
        return state;
    }

    public void setState(boolean state) {
        this.state = state;
    }

    public Double getV() {
        return v;
    }

    public void setV(Double v) {
        this.v = v;
    }

    public Double getI() {
        return i;
    }

    public void setI(Double i) {
        this.i = i;
    }

    public Integer getP() {
        return p;
    }

    public void setP(Integer p) {
        this.p = p;
    }

    public boolean isKg() {
        return kg;
    }

    public void setKg(boolean kg) {
        this.kg = kg;
    }

    public ConsultMsgBean(Date consultTime, Double temperature, Double humidity, String roomId, Double v, Double i, Integer p, boolean kg) {
        this.consultTime = consultTime;
        this.temperature = temperature;
        this.humidity = humidity;
        this.roomId = roomId;
        this.v = v;
        this.i = i;
        this.p = p;
        this.kg = kg;
    }

    public ConsultMsgBean(Integer id, Date consultTime, Double temperature, Double humidity, String roomId,  Double v, Double i, Integer p, boolean kg) {
        this.id = id;
        this.consultTime = consultTime;
        this.temperature = temperature;
        this.humidity = humidity;
        this.roomId = roomId;
        this.v = v;
        this.i = i;
        this.p = p;
        this.kg = kg;
    }


    public Double getTemperature() {
        return temperature;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public ConsultMsgBean(Integer id, Date consultTime, Double temperature, Double humidity, String roomId) {
        this.id = id;
        this.consultTime = consultTime;
        this.temperature = temperature;
        this.humidity = humidity;
        this.roomId = roomId;
    }

    public Date getConsultTime() {
        return consultTime;
    }

    public void setConsultTime(Date consultTime) {
        this.consultTime = consultTime;
    }


    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }


    public void setHumidity(double humidity) {
        this.humidity = humidity;
    }

    public ConsultMsgBean() {
    }

    @Override
    public String toString() {
        return "ConsultMsgBean{" +
                "id=" + id +
                ", consultTime=" + consultTime +
                ", temperature=" + temperature +
                ", humidity=" + humidity +
                ", roomId='" + roomId + '\'' +
                ", v=" + v +
                ", i=" + i +
                ", p=" + p +
                ", kg=" + kg +
                ", state=" + state +
                '}';
    }
}
