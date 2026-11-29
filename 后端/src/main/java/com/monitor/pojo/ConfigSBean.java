package com.monitor.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

/*
* 对应显示哪些功能
* */
@TableName("ConfigS")
public class ConfigSBean {
    @TableId(value = "id", type = IdType.AUTO)     //对应数据库中的主键自增
    private Integer id;     //key

    private Boolean tem;
    private Boolean hum;
    private Boolean v;
    private Boolean i;
    private Boolean p;
    private Boolean kg;

    public ConfigSBean(){

    }

    public ConfigSBean(Integer id, Boolean tem, Boolean hum, Boolean v, Boolean i, Boolean p, Boolean kg) {
        this.id = id;
        this.tem = tem;
        this.hum = hum;
        this.v = v;
        this.i = i;
        this.p = p;
        this.kg = kg;
    }

    public ConfigSBean(Boolean tem, Boolean hum, Boolean v, Boolean i, Boolean p, Boolean kg) {
        this.id = id;
        this.tem = tem;
        this.hum = hum;
        this.v = v;
        this.i = i;
        this.p = p;
        this.kg = kg;
    }

    public Boolean isKg() {
        return kg;
    }

    public void setKg(Boolean kg) {
        this.kg = kg;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Boolean isTem() {
        return tem;
    }

    public void setTem(Boolean tem) {
        this.tem = tem;
    }

    public Boolean isHum() {
        return hum;
    }

    public void setHum(Boolean hum) {
        this.hum = hum;
    }

    public Boolean isV() {
        return v;
    }

    public void setV(Boolean v) {
        this.v = v;
    }

    public Boolean isI() {
        return i;
    }

    public void setI(Boolean i) {
        this.i = i;
    }

    public Boolean isP() {
        return p;
    }

    public void setP(Boolean p) {
        this.p = p;
    }
}
