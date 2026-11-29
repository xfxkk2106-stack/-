package com.monitor.utils;

import com.sun.mail.util.MailSSLSocketFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Controller;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.security.GeneralSecurityException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Controller
public class EmailSendUtil {
    /**
     *邮件发送
     */
    @Autowired
    JavaMailSender javaMailSender;

    /**
     *thymeleaf模板
     */
    @Autowired
    TemplateEngine templateEngine;

    //发送温湿度数据
    public boolean sendThymeleafMail(String objectMsg,String address,String num,double numNow,String roomName,String type) {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = null;
        try {
            helper = new MimeMessageHelper(mimeMessage, true);
            helper.setSubject(objectMsg);
            helper.setFrom("XXXXX.com");
            helper.setBcc(address);
            helper.setSentDate(new Date());
            //这里引入的是temlate的Context
            //org.thylemeaf.context.Context
            Context context=new Context();
            //设置模板中的变量
            context.setVariable("num",num);
            context.setVariable("type",type);
            context.setVariable("numNow",numNow);
            //当前时间 格式2024-01-18 16：08：31
            String dateNow = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            context.setVariable("nowData",dateNow);
            //署名日期 格式:2024年11月12日
            dateNow = new SimpleDateFormat("yyyy年MM月dd日").format(new Date());
            context.setVariable("subData",dateNow);
            //这里应该是集合（每次提醒间隔x秒）
            context.setVariable("roomName",roomName);
            //第一个参数为调用的模板名称
            String process=templateEngine.process("AlertEmail.html",context);
            //第二个参数true表示这是一个html文本
            helper.setText(process,true);
        } catch (MessagingException e) {
//            e.printStackTrace();
            System.out.println("发送失败");
        }
        try {
            javaMailSender.send(mimeMessage);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    //做校验（主题，地址，内容）
    public boolean judgeSend(String subject,String address,String msg) {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = null;
        try {
            helper = new MimeMessageHelper(mimeMessage, true);
            helper.setSubject(subject);
            helper.setFrom("XXXXX.com");
            helper.setBcc(address);
            helper.setSentDate(new Date());
            //这里引入的是temlate的Context
            Context context=new Context();
            //设置模板中的变量
            context.setVariable("judgeMsg",msg);
            //第一个参数为调用的模板名称
            String process=templateEngine.process("JudgeEmail.html",context);
            //第二个参数true表示这是一个html文本
            helper.setText(process,true);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
        try {
            javaMailSender.send(mimeMessage);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
