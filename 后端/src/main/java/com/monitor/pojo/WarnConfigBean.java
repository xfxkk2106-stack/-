package com.monitor.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.monitor.Response.SensorResponse;
import io.lettuce.core.output.DoubleListOutput;

@TableName("warnConfig")
public class WarnConfigBean {
    @TableId(value = "id", type = IdType.AUTO)     //对应数据库中的主键自增
    private Integer id;     //key

    //温度&s湿度 上限&下限
    @TableField("temStart")
    private Double temStart;
    @TableField("temEnd")
    private Double temEnd;
    @TableField("humStart")
    private Double humStart;
    @TableField("humEnd")
    private Double humEnd;

    private String rId;         //采集卡ID

    @TableField("vStart")
    private Double vStart;       //电压（上）
    @TableField("vEnd")
    private Double vEnd;       //电压（下）
    @TableField("iStart")
    private Double iStart;       //电压（上）

    @TableField("iEnd")
    private Double iEnd;       //电压（下）

    private Integer p;           //用电量

    public String getrId() {
        return rId;
    }

    public void setrId(String rId) {
        this.rId = rId;
    }

    public WarnConfigBean(Integer id, Double temStart, Double temEnd, Double humStart, Double humEnd, double vStart, double vEnd, double iStart, double iEnd, Integer p, String rId) {
        this.id = id;
        this.temStart = temStart;
        this.temEnd = temEnd;
        this.humStart = humStart;
        this.humEnd = humEnd;
        this.rId = rId;
        this.vStart = vStart;
        this.vEnd = vEnd;
        this.iStart = iStart;
        this.iEnd = iEnd;
        this.p = p;
    }

    public WarnConfigBean(Double temEnd, Double temStart, Double humEnd, Double humStart) {
        this.temStart = temStart;
        this.temEnd = temEnd;
        this.humStart = humStart;
        this.humEnd = humEnd;
    }
    public WarnConfigBean(Double temEnd, Double temStart, Double humEnd, Double humStart,String rId) {
        this.rId = rId;
        this.temStart = temStart;
        this.temEnd = temEnd;
        this.humStart = humStart;
        this.humEnd = humEnd;
    }

    public Integer getP() {
        return p;
    }

    public void setP(Integer p) {
        this.p = p;
    }


    public WarnConfigBean(Integer id, Double temStart, Double temEnd, Double humStart, Double humEnd, String RId, double vStart, double vEnd, double iStart, double iEnd) {
        this.id = id;
        this.temStart = temStart;
        this.temEnd = temEnd;
        this.humStart = humStart;
        this.humEnd = humEnd;
        this.rId = RId;
        this.vStart = vStart;
        this.vEnd = vEnd;
        this.iStart = iStart;
        this.iEnd = iEnd;
    }

    public Double getvStart() {
        return vStart;
    }

    public void setvStart(double vStart) {
        this.vStart = vStart;
    }

    public Double getvEnd() {
        return vEnd;
    }

    public void setvEnd(double vEnd) {
        this.vEnd = vEnd;
    }

    public Double getiStart() {
        return iStart;
    }

    public void setiStart(double iStart) {
        this.iStart = iStart;
    }

    public Double getiEnd() {
        return iEnd;
    }

    public void setiEnd(double iEnd) {
        this.iEnd = iEnd;
    }


    public WarnConfigBean(Integer id, Double temStart, Double temEnd, Double humStart, Double humEnd, double vStart, double vEnd, double iStart, double iEnd) {
        this.id = id;
        this.temStart = temStart;
        this.temEnd = temEnd;
        this.humStart = humStart;
        this.humEnd = humEnd;
        this.vStart = vStart;
        this.vEnd = vEnd;
        this.iStart = iStart;
        this.iEnd = iEnd;
    }



    public WarnConfigBean(Integer id, Double temStart, Double temEnd, Double humStart, Double humEnd) {
        this.id = id;
        this.temStart = temStart;
        this.temEnd = temEnd;
        this.humStart = humStart;
        this.humEnd = humEnd;
    }


    public WarnConfigBean() {
    }
    public WarnConfigBean(SensorResponse sensorResponse) {
        this.rId = sensorResponse.getId();
        this.temStart = sensorResponse.getThresholds().getTempMax();
        this.temEnd = sensorResponse.getThresholds().getTempMin();
        this.humStart = sensorResponse.getThresholds().getHumMax();
        this.humEnd = sensorResponse.getThresholds().getHumMin();
    }


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Double getTemStart() {
        return temStart;
    }

    public void setTemStart(double temStart) {
        this.temStart = temStart;
    }

    public Double getTemEnd() {
        return temEnd;
    }

    public void setTemEnd(double temEnd) {
        this.temEnd = temEnd;
    }

    public Double getHumStart() {
        return humStart;
    }

    public void setHumStart(Double humStart) {
        this.humStart = humStart;
    }

    public Double getHumEnd() {
        return humEnd;
    }

    public void setHumEnd(Double humEnd) {
        this.humEnd = humEnd;
    }

    @Override
    public String toString() {
        return "WarnConfigBean{" +
                "id=" + id +
                ", temStart=" + temStart +
                ", temEnd=" + temEnd +
                ", humStart=" + humStart +
                ", humEnd=" + humEnd +
                ", rId='" + rId + '\'' +
                ", vStart=" + vStart +
                ", vEnd=" + vEnd +
                ", iStart=" + iStart +
                ", iEnd=" + iEnd +
                ", p=" + p +
                '}';
    }
}
