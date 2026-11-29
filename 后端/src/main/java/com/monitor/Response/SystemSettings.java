package com.monitor.Response;

import com.monitor.pojo.UserBean;
import com.monitor.pojo.WarnConfigBean;
import lombok.Data;

/*
* 全局配置
* */

@Data
public class SystemSettings {
    private double tempMin;      // 全局温度下限
    private double tempMax;      // 全局温度上限
    private double humMin;       // 全局湿度下限
    private double humMax;       // 全局湿度上限
    private String alertEmail;   // 告警邮箱
    private String alertPhone;   // 告警电话

    public SystemSettings(double tempMin, double tempMax, double humMin, double humMax, String alertEmail, String alertPhone) {
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.humMin = humMin;
        this.humMax = humMax;
        this.alertEmail = alertEmail;
        this.alertPhone = alertPhone;
    }
    public SystemSettings(UserBean userBean, WarnConfigBean warnConfigBean) {
        if (warnConfigBean != null) {
            this.tempMin = warnConfigBean.getTemEnd();
            this.tempMax = warnConfigBean.getTemStart();
            this.humMax = warnConfigBean.getHumStart();
            this.humMin = warnConfigBean.getHumEnd();
        }
        if (userBean != null) {
            this.alertEmail = userBean.getEmail();
            this.alertPhone = userBean.getPhone()+"";
        }
    }

}
