package com.monitor.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.monitor.Iservice.IRoomService;
import com.monitor.Iservice.IUserService;
import com.monitor.Iservice.IWarnConfigService;
import com.monitor.Response.SystemSettings;
import com.monitor.pojo.*;
import com.monitor.utils.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author qxk
 * @create 2024-07-10-13:12
 * 温度&湿度 上限和下限
 */
@Controller
public class TemHumController {

    @Autowired
    IWarnConfigService iWarnConfigService;
    @Autowired
    IRoomService iRoomService;
    @Autowired
    IUserService iUserService;


    /*
    * 返回全局警告线   r_id = 0的是全局设置,管理员上的邮箱和手机号为
    * */
    @GetMapping("/settings")
    public ResponseEntity<?> settings() {
        //获取温湿度上下限
        List<WarnConfigBean> r_id = new ServerController().queryWarn(new QueryWrapper<WarnConfigBean>().eq("r_id", 0));
        List<UserBean> id = new ServerController().queryUser(new QueryWrapper<UserBean>().eq("id", 1));
        WarnConfigBean warnConfigBean = r_id == null ? null : r_id.get(0);
        UserBean userBean = id == null ? null : id.get(0);

        SystemSettings systemSettings = new SystemSettings(userBean, warnConfigBean);
        return ResponseEntity.ok(systemSettings); //成功
    }

    /*
        更改数据警告线(更改全部）
    */
    @PutMapping("/settings")
    public ResponseEntity<?> temHum(@RequestBody Map<String,String> reques, HttpServletRequest servletRequest) {
        /*
        * 上下限和设置不会同时出现
        * */
        WarnConfigBean warnConfigBean = new WarnConfigBean(Double.parseDouble(reques.get("tempMin")), Double.parseDouble(reques.get("tempMax")), Double.parseDouble(reques.get("humMin")), Double.parseDouble(reques.get("humMax")));
        boolean b = false;
        if (new ServerController().countWarn(new QueryWrapper<WarnConfigBean>().eq("r_id", 0)) == 0) {      //不能updata
            b = new ServerController().save(new WarnConfigBean(Double.parseDouble(reques.get("tempMin")), Double.parseDouble(reques.get("tempMax")), Double.parseDouble(reques.get("humMin")), Double.parseDouble(reques.get("humMax")), 0 + ""));
        } else         //可以update
            b = new ServerController().update(warnConfigBean, new QueryWrapper<WarnConfigBean>().eq("r_id", "0"));
        if (!b)         //更新失败
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "阈值保存失败，请稍后再试，或联系开发人员", null,true));

        String alertEmail = reques.get("alertEmail");
        String alertPhone = reques.get("alertPhone");
        /*
        * 判断是否需要校验验证码
        * */
        if (!ServerController.serverController.queryUser(new QueryWrapper<UserBean>().eq("id", 1)).get(0).getEmail().equals(alertEmail)) {  //需要校验验证码
            String emailCode = reques.get("emailCode");         //验证码
            if (emailCode.equals(" ") || emailCode.equals("") || emailCode == null)
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "验证码错误", null,true));
            if (StaticEmailMap.getToken().get(alertEmail) != null) {
                if (!StaticEmailMap.getToken().get(alertEmail).equals(emailCode)) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "验证码错误", null,true));
                }
            }
        }
        UserBean userBean = new UserBean(alertEmail, Long.parseLong(alertPhone));
        userBean.setId(1);
        if (!new ServerController().update(userBean))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "邮箱/电话保存失败，请稍后再试，或联系开发人员", null,true));
        //写入日志
        LogBean log = new LogBean("管理员", "更改界全局限值（r_id-温度-湿度-电流-电压-用电量）:" + warnConfigBean.toString() + "--邮箱/电话：" + userBean.toString(), new Date(), GetIpUtil.getIpAddress(servletRequest));
        System.out.println(log);
        new ServerController().save(log);
        return ResponseEntity.ok(new SystemSettings(userBean, warnConfigBean));
    }

    /*
        校验验证码是否正确，并存入用户id
     */
    @RequestMapping("/emailTokenY")
    @ResponseBody
    public Integer emailTokenY(String userName,String email, String emailToken, HttpServletRequest servletRequest) {
        //校验邮箱是否为null
        if(email.equals("")||email.equals(" ")||email == null)
            return 0;
        //验证码校验
        if (emailToken.equals(" ") || emailToken.equals("") || emailToken == null) {
            return -1;
        }
        if (StaticEmailMap.getToken().get(email) != null) {
            if (!StaticEmailMap.getToken().get(email).equals(emailToken)) {
                return -1;
            }
        } else {
            return -1;
        }
        //保存email
        QueryWrapper<UserBean> objectQueryWrapper = new QueryWrapper<>();
        objectQueryWrapper.eq("id", 1);
        UserBean userBean = iUserService.list(objectQueryWrapper).get(0);
        userBean.setEmail(email);
        if (iUserService.update(userBean, objectQueryWrapper)) {
            new ServerController().save(new LogBean(userName,"更改邮箱地址:"+email,new Date(), GetIpUtil.getIpAddress(servletRequest)));
            return 1;
        } else {
            return -1;
        }

    }
}
