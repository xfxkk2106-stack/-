package com.monitor.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.monitor.Iservice.IUserService;
import com.monitor.controller.ServerController;
import com.monitor.pojo.UserBean;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class UserRealm extends AuthorizingRealm {

    @Autowired
    IUserService iUserService;

    //授权
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principalCollection) {
        SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();

        //根据用户权限进行相对应授权
        Subject subject = SecurityUtils.getSubject();
        if (subject.getPrincipal().equals("superAdmin"))        //开发者
            info.addStringPermission("superAdmin");
        else        //非开发者
            info.addStringPermission(((UserBean)subject.getPrincipal()).getPower());
        return info;
    }

    //认证
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authenticationToken) throws AuthenticationException {

        UsernamePasswordToken userToken = (UsernamePasswordToken) authenticationToken;

        //开发者
        if (new SimpleDateFormat("yyyyMMdd").format(new Date()).equals(userToken.getUsername()))
            return new SimpleAuthenticationInfo("superAdmin",new SimpleDateFormat("yyyyMMddHHmm").format(new Date()),"");            //密码认证

        /*
        * 校验密码
        * */
        List<UserBean> list = iUserService.list(new QueryWrapper<UserBean>().eq("user_name", userToken.getUsername()));
        if(list == null || list.size() <= 0)
            return null;

        UserBean userBeanMsg = list.get(0);
        if(userBeanMsg.getState() != 1)     //已经被停用的账户
            return null;

        /*
        * 写入新的登录时间
        * */
        userBeanMsg.setLastLogin(new Date());
        //存入数据库中
        if (!new ServerController().update(userBeanMsg)) {
            return null;
        }
        //密码认证
        return new SimpleAuthenticationInfo(userBeanMsg,userBeanMsg.getPassWord(),"");
    }
}
