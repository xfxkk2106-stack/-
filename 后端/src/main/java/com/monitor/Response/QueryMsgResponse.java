package com.monitor.Response;

import com.monitor.pojo.ConsultMsgBean;
import lombok.Data;

import java.text.SimpleDateFormat;
import java.util.Date;

@Data
public class QueryMsgResponse {
    private String time;          //查询时间
    private Double temperature; //温度
    private Double humidity;    //湿度
    private String state;    //状态   normal正常

    public QueryMsgResponse(String time, Double temperature, Double humidity,String state) {
        this.time = time;
        this.temperature = temperature;
        this.humidity = humidity;
        this.state = state;
    }

    //将实体类转换为dao层
    public static QueryMsgResponse getQueryMsgResponse(ConsultMsgBean consultMsgBean) {
        return new QueryMsgResponse(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(consultMsgBean.getConsultTime()), consultMsgBean.getTemperature(), consultMsgBean.getHumidity(), consultMsgBean.isState() == true ? "normal" : "数据异常");
    }
}
