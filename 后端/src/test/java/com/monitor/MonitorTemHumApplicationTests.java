package com.monitor;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.monitor.Iservice.IConsultMsgService;
import com.monitor.Iservice.IUserService;
import com.monitor.Mapper.ConsultMsgMapper;
import com.monitor.pojo.ConsultMsgBean;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.junit4.SpringRunner;
import org.thymeleaf.TemplateEngine;

import javax.annotation.Resource;
import javax.mail.MessagingException;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@RunWith(SpringRunner.class)
class MonitorTemHumApplicationTests {

    @Resource
    ConsultMsgMapper consultMsgMapper;

    @Autowired
    IConsultMsgService iConsultMsgService;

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

    @Test
    void contextLoads() throws MessagingException {
//        List<ConsultMsgBean> list = iConsultMsgService.list(new LambdaQueryWrapper<ConsultMsgBean>().last("LIMIT 1"));
        List<ConsultMsgBean> list = iConsultMsgService.list(new QueryWrapper<ConsultMsgBean>().last("LIMIT 8"));
        for (ConsultMsgBean consultMsgBean : list) {
            System.out.println(consultMsgBean.toString());
        }
//        List<ConsultMsgBean> list2 = iConsultMsgService.list(new LambdaQueryWrapper<ConsultMsgBean>().);
//        IPage<ConsultMsgBean> consultMsgMapperPage = new Page<ConsultMsgBean>(2,10);
//        List<ConsultMsgBean> records = consultMsgMapper.selectPage(consultMsgMapperPage, null).getRecords();
//        for (ConsultMsgBean record : records) {
//            System.out.println(record.toString());
//        }
    }
}
