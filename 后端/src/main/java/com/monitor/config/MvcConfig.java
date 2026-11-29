package com.monitor.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author qxk
 * @create 2024-07-01-17:22
 */
@Configuration
public class MvcConfig implements WebMvcConfigurer {
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        //查询界面
        registry.addViewController("/Consult").setViewName("Consult.html");
        //登录界面
//        registry.addViewController("/").setViewName("Login.html");
        //主页
//        registry.addViewController("/Index").setViewName("Index.html");
        //未收取页面
        registry.addViewController("/noauth").setViewName("Noauth.html");
        //开发者界面
        registry.addViewController("/SuperAdmin").setViewName("SuperAdmin.html");



    }


}
