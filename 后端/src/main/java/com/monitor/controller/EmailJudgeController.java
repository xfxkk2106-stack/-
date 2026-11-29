package com.monitor.controller;

import com.monitor.pojo.LogBean;
import com.monitor.pojo.R;
import com.monitor.utils.EmailRandomNumUtil;
import com.monitor.utils.EmailSendUtil;
import com.monitor.utils.GetIpUtil;
import com.monitor.utils.StaticEmailMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.Map;

@Controller
public class EmailJudgeController {

    @Autowired
    EmailSendUtil email;

    /*
      邮箱发送验证码(只有邮箱/手机号待实现）
   */
    @PostMapping("/settings/verify-code")
    public ResponseEntity<?> judgeEmail(@RequestBody Map<String,String> map, HttpServletRequest servletRequest) {
        String emailStr = map.get("target");
        //判断是否为null
        if(emailStr.equals("") || emailStr == null || emailStr.equals(" "))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "邮箱为空", null,true));

        //生成随机验证码
        Integer random = EmailRandomNumUtil.getRandom();
        //sendEmail
        boolean b = email.judgeSend("数据实时监控中心：您的验证码", emailStr, random.toString());
        //写入日志
        LogBean log = new LogBean(emailStr, "发送验证码", new Date(), GetIpUtil.getIpAddress(servletRequest));
        System.out.println("log = " + log);
        new ServerController().save(log);
        if (b) {       //发送成功
            //存放到容器中
            StaticEmailMap.getToken().put(emailStr, random.toString());
            return ResponseEntity.ok(null);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "发送失败", null,true));

    }
}
