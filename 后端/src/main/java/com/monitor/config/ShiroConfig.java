package com.monitor.config;

import org.apache.shiro.session.mgt.DefaultSessionManager;
import org.apache.shiro.session.mgt.eis.EnterpriseCacheSessionDAO;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.util.ThreadContext;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.apache.shiro.web.servlet.SimpleCookie;
import org.apache.shiro.web.session.mgt.DefaultWebSessionManager;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class ShiroConfig {

    @Bean
    public ShiroFilterFactoryBean getShiroFilterFactoryBean(@Qualifier("securityManager") DefaultWebSecurityManager defaultWebSecurityManager) {
        ShiroFilterFactoryBean bean = new ShiroFilterFactoryBean();
        bean.setSecurityManager(defaultWebSecurityManager);
        //增添授权操作
        //拦截
        Map<String, String> filterMap = new LinkedHashMap<>();
        //授权 (有优先级判断，排在前面的优先级高）
//        filterMap.put("/SuperAdmin", "perms[superAdmin]");     //开发者
//        filterMap.put("/GreenAdmin", "perms[green]");     //绿色通道
//        filterMap.put("/logout", "logout");
//        filterMap.put("/Manage", "perms[admin]");
//        filterMap.put("/LoginController", "anon");       //所有的界面都需要认证，但是登录界面不会受此影响
//        filterMap.put("/*", "authc");       //所有的界面都需要认证，但是登录界面不会受此影响
//        bean.setFilterChainDefinitionMap(filterMap);
//        //设置登录的请求 ( 指定那一页是登录界面 )
//        bean.setLoginUrl("/");
//        //未授权界面
//        bean.setUnauthorizedUrl("/noauth");
        return bean;
    }


    @Bean(name="securityManager")
    public DefaultWebSecurityManager getDefaultWebSecurityManager(@Qualifier("userRealm") UserRealm userRealmShiro,@Qualifier("getDefaultSessionManager")DefaultSessionManager defaultSessionManager) {

        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        //关联UserRealm
        securityManager.setRealm(userRealmShiro);
        //设置session管理器
        securityManager.setSessionManager(defaultSessionManager);
        //不知道什么原因 shiro 没有自动帮我们绑定 , 所以需要手动进行绑定 , 否则报错.
        ThreadContext.bind(securityManager);

        return securityManager;
    }

    @Bean
    public DefaultSessionManager getDefaultSessionManager(@Qualifier("sessionIdCookie")SimpleCookie simpleCookie) {
        DefaultWebSessionManager sessionManager = new DefaultWebSessionManager();
        // 会话超时时间，单位：毫秒
        sessionManager.setGlobalSessionTimeout(-1001);
        // 定时清理失效会话, 清理用户直接关闭浏览器造成的孤立会话
        sessionManager.setSessionValidationInterval(60 * 60 * 1000);
        // 是否开启定时清理失效会话
        sessionManager.setSessionValidationSchedulerEnabled(true);
        // 指定sessionid
        sessionManager.setSessionIdCookie(simpleCookie);
        // 是否允许将sessionId 放到 cookie 中
        sessionManager.setSessionIdCookieEnabled(true);
        // 是否允许将 sessionId 放到 Url 地址拦中
        sessionManager.setSessionIdUrlRewritingEnabled(false);
        // 默认使用MemerySessionDao，设置为EnterpriseCacheSessionDAO以配合ehcache实现分布式集群缓存支持
        sessionManager.setSessionDAO(new EnterpriseCacheSessionDAO());
        return sessionManager;

    }

    /**
     * 自定义 realm ( 授权 和 认证 )
     */
    @Bean
    public UserRealm userRealm() {
        return new UserRealm();
    }


    /**
     * 指定本系统sessionid, 问题: 与servlet容器名冲突, 如jetty, tomcat 等默认jsessionid,
     * 当跳出shiro servlet时如error-page容器会为jsessionid重新分配值导致登录会话丢失!
     *
     * @return
     */
    @Bean
    public SimpleCookie sessionIdCookie() {
        SimpleCookie simpleCookie = new SimpleCookie("shiro.session");
        // 防止xss攻击，窃取cookie内容
        simpleCookie.setHttpOnly(true);
        return simpleCookie;
    }

    /**
     * shiro整合thymeleaf
     * ShiroDialect : 整合 thymeleaf
     */
//    @Bean
//    public ShiroDialect shiroDialect() {
//        return new ShiroDialect();
//    }

}
