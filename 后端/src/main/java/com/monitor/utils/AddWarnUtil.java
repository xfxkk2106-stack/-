package com.monitor.utils;

import com.monitor.Iservice.IWarnConfigService;
import com.monitor.controller.ServerController;
import com.monitor.pojo.WarnConfigBean;

public class AddWarnUtil {
    /*
    * 增添传感器时，设置默认温湿度阈值
    * */
    public static boolean setWarn(String id) {
        return new ServerController().save(new WarnConfigBean(-100.0, 100.0, 0.0, 100.0, id));
    }
}
