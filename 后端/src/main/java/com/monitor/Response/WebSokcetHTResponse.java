package com.monitor.Response;

import com.monitor.pojo.ConsultMsgBean;
import lombok.Data;

/**
 * @Author: 曲兴康
 * @Date: 2026-03-03 16:17
 * @Description:
 */
@Data
public class WebSokcetHTResponse {
    String sensorId;        //传感器ID
    WebSocketDataRespone data;              //数据

    public WebSokcetHTResponse(String sensorId,WebSocketDataRespone data) {
        this.sensorId = sensorId;
        this.data = data;
    }

    public WebSokcetHTResponse(ConsultMsgBean consultMsgBean) {
        this.sensorId = consultMsgBean.getRoomId();
        this.data = new WebSocketDataRespone(consultMsgBean);
    }

}

