package com.monitor.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.monitor.Response.SlotResponse;
import com.monitor.Response.UserResponse;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * @author qxk
 * @create 2024-07-02-13:38
 */
@TableName("User")
public class UserBean {
    @TableId(value = "id", type = IdType.AUTO)     //对应数据库中的主键自增
    private Integer id;     //key

    @TableField("lastLogin")
    private Date lastLogin; //最后一次登录时间

    private String name;        //用户名称（可重复）

    @TableField("user_name")
    private String UserName;    //用户登录账号

    @TableField("passWord")
    private String passWord;

    //不可以使用int类型，否则mybatisplus修改指定字段的时候，int类型会变为0，从而影响修改。而Integer则是null
    @TableField("power")
    private String power;    //权限  user：普通权限  admin：管理员  zhuguan:主管 xiaofeixia：超级管理员

    @TableField("state")
    private Integer state;      //用户状态 1：活跃  0：停用

    @TableField("email")
    private String email;

    @TableField("phone")
    private Long phone;

    private Integer supervisorId;            //上级ID

    private String assignedSensors;           //管辖下的传感器

    public Integer getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(Integer supervisorId) {
        this.supervisorId = supervisorId;
    }

    public String getAssignedSensors() {
        return assignedSensors;
    }

    public void setAssignedSensors(String assignedSensors) {
        this.assignedSensors = assignedSensors;
    }

    public Date getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(Date lastLogin) {
        this.lastLogin = lastLogin;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UserBean(Integer id, String userName, String passWord, String power, Integer state, String email, Long phone) {
        this.id = id;
        UserName = userName;
        this.passWord = passWord;
        this.power = power;
        this.state = state;
        this.email = email;
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getPhone() {
        return phone;
    }

    public void setPhone(Long phone) {
        this.phone = phone;
    }

    public String getPower() {
        return power;
    }

    public void setPower(String power) {
        this.power = power;
    }

    public Integer getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }


    public UserBean() {
    }

    @Override
    public String toString() {
        return "UserBean{" +
                "id=" + id +
                ", lastLogin=" + lastLogin +
                ", name='" + name + '\'' +
                ", UserName='" + UserName + '\'' +
                ", passWord='" + passWord + '\'' +
                ", power='" + power + '\'' +
                ", state=" + state +
                ", email='" + email + '\'' +
                ", phone=" + phone +
                ", supervisorId=" + supervisorId +
                ", assignedSensors='" + assignedSensors + '\'' +
                '}';
    }

    public UserBean(Integer id, String userName, String power, Integer state) {
        this.id = id;
        UserName = userName;
        this.power = power;
        this.state = state;
    }
    public UserBean(Integer id, String passWord) {
        this.id = id;
        this.passWord = passWord;
    }

    public UserBean(Integer id, Integer state) {
        this.id = id;
        this.state = state;
    }

    public UserBean(String email, Long phone) {
        this.email = email;
        this.phone = phone;
    }

    public UserBean(Integer id, String userName, String passWord, String power, Integer state) {
        this.id = id;
        UserName = userName;
        this.passWord = passWord;
        this.power = power;
        this.state = state;
    }

    public UserBean(String userName, String passWord, String power, int state) {
        UserName = userName;
        this.passWord = passWord;
        this.power = power;
        this.state = state;
    }

    public String getPassWord() {
        return passWord;
    }

    public void setPassWord(String passWord) {
        this.passWord = passWord;
    }

    public void setState(Integer state) {
        this.state = state;
    }

    public UserBean(String userName, String power, int state) {
        UserName = userName;
        this.power = power;
        this.state = state;
    }

    /*
    * Response -> bean
    * */
    public UserBean(UserResponse u) throws ParseException {
        this.id = u.getId();
        this.passWord = u.getPassword();
        this.UserName = u.getUsername();
        this.power = u.getRole().equals("主管")?"zhuguan":u.getRole().equalsIgnoreCase("操作员")?"user":"admin";
        this.state = u.getStatus().equals("active")?1:0;
        this.name = u.getName();
        this.lastLogin = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(u.getLastLogin());
        this.supervisorId = u.getSupervisorId() != null ? Integer.parseInt(u.getSupervisorId()):-1;
        //list --> json
        this.assignedSensors  = new  GsonBuilder().serializeNulls().create().toJson(u.getAssignedSensors());;

    }

}
