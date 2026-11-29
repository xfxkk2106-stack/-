package com.monitor.controller;

import com.monitor.Iservice.IConfigSService;
import com.monitor.Iservice.IConsultMsgService;
import com.monitor.Iservice.IUserService;
import com.monitor.Iservice.IWarnConfigService;
import com.monitor.Response.UserResponse;
import com.monitor.pojo.LogBean;
import com.monitor.pojo.UserBean;
import com.monitor.utils.GetIpUtil;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.IncorrectCredentialsException;
import org.apache.shiro.authc.UnknownAccountException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * @author qxk
 * @create 2024-07-02-13:49
 * 初始化
 */

@Controller
public class LoginController {

    @Autowired
    IUserService iUserService;
    @Autowired
    IConsultMsgService iConsultMsgService;
    @Autowired
    IWarnConfigService iWarnConfigService;
    @Autowired
    IConfigSService iConfigSService;


    @GetMapping("/")
    public String cd(HttpServletRequest servletRequest) {
        System.out.println(GetIpUtil.getIpAddress(servletRequest)+"于："+new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new  Date())+": 路过");
        return "Login";
    }

    @RequestMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String,String> request,HttpServletRequest servletRequest){
        //获取当前登录用户
        Subject subject = SecurityUtils.getSubject();
        //封装用户的登录数据
        UsernamePasswordToken token = new UsernamePasswordToken(request.get("username"),request.get("password"));
        try {
            subject.login(token);       //执行登录，无异常：验证成功 否则失败
//            if (subject.getPrincipal().equals("superAdmin"))        //开发者
//                return 3;
            //获取用户信息
            UserBean userBean = (UserBean)subject.getPrincipal();
            //查询
            UserResponse userResponse = new UserResponse(userBean);
            //日志
            new ServerController().save(new LogBean(userBean.getUserName()+":"+(userBean.getPower().equals("admin") ? "仓库经理" : "操作员"),"登录操作",new Date(), GetIpUtil.getIpAddress(servletRequest)));
            return ResponseEntity.ok(userResponse); //成功

        } catch (UnknownAccountException e) {           //用户名错误
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (IncorrectCredentialsException e) {      //密码错误
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }
}
