package com.monitor.Response;

import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.monitor.pojo.UserBean;
import lombok.Data;

import java.text.SimpleDateFormat;
import java.util.List;

@Data
public class UserResponse {
    private Integer id;         //用户id
    private String username;
    private String password;
    private String name;
    private String role;        // "仓库经理" 或 "操作员"
    private String status;       // "active" 或 "inactive"
    private String lastLogin;    // 最后登录时间（字符串格式）       //暂时未null
    private String supervisorId;        //上级ID
    private List<String> assignedSensors;           //管辖下的传感器

    public UserResponse(Integer id, String username, String password, String name, String role, String status, String lastLogin, String supervisorId, List<String> assignedSensors) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.role = role;
        this.status = status;
        this.lastLogin = lastLogin;
        this.supervisorId = supervisorId;
        this.assignedSensors = assignedSensors;
    }

    public UserResponse(Integer id, String username, String name, String role, String status, String lastLogin) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.role = role;
        this.status = status;
        this.lastLogin = lastLogin;
    }
    public UserResponse(String username, String name, String role, String status) {
        this.username = username;
        this.name = name;
        this.role = role;
        this.status = status;
    }
    public UserResponse(String username,String password, String name, String role, String status,String lastLogin) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.role = role;
        this.status = status;
        this.lastLogin = lastLogin;
    }
    public UserResponse(UserBean userBean) {
        this.id = userBean.getId();
        this.password = userBean.getPassWord();
        this.username = userBean.getUserName();
        this.name = userBean.getName();
        this.role = userBean.getPower().equals("admin")?"仓库经理":userBean.getPower().equals("zhuguan")?"主管":"操作员";
        this.status = userBean.getState() == 1?"active":"inactive";
        this.lastLogin = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(userBean.getLastLogin());
        this.supervisorId = userBean.getSupervisorId()+"";
        //json --> list
        this.assignedSensors = new GsonBuilder().serializeNulls().create().fromJson(userBean.getAssignedSensors(),  new TypeToken<List<String>>() {}.getType() );
    }

    public UserResponse() {
    }
}
