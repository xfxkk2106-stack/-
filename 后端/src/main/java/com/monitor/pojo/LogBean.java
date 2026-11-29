package com.monitor.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

@TableName("log")
public class LogBean {
    @TableId(value = "id", type = IdType.AUTO)     //对应数据库中的主键自增
    private Integer id;     //key
    private String user;     //执行者
    private String msg;         //执行操作
    private Date date;          //执行时间
    private String userIp;      //执行者ip

    public LogBean(String user, String msg, Date date, String userIp) {
        this.user = user;
        this.msg = msg;
        this.date = date;
        this.userIp = userIp;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public LogBean() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getUserIp() {
        return userIp;
    }

    public void setUserIp(String userIp) {
        this.userIp = userIp;
    }

    @Override
    public String toString() {
        return "LogBean{" +
                "id=" + id +
                ", user='" + user + '\'' +
                ", msg='" + msg + '\'' +
                ", date=" + date +
                ", userIp='" + userIp + '\'' +
                '}';
    }
}
