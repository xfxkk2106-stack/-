package com.monitor.Response;

import com.monitor.pojo.ConsultMsgBean;
import lombok.Data;

import java.text.SimpleDateFormat;

/**
 * @Author: 曲兴康
 * @Date: 2026-03-03 16:40
 * @Description:        温度湿度数据
 */

@Data
public class WebSocketDataRespone {
    String time;        //时间
    Double temperature; //温度
    Double humidity;    //湿度

    public WebSocketDataRespone(String time, Double temperature, Double humidity) {
        this.time = time;
        this.temperature = temperature;
        this.humidity = humidity;
    }

    public WebSocketDataRespone(ConsultMsgBean consultMsgBean) {
        this.time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(consultMsgBean.getConsultTime());
        this.temperature = consultMsgBean.getTemperature();
        this.humidity = consultMsgBean.getHumidity();
    }
}
