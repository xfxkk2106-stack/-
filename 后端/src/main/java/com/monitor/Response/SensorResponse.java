package com.monitor.Response;

import com.monitor.pojo.RoomBean;
import com.monitor.pojo.WarnConfigBean;
import lombok.Data;

@Data
public class SensorResponse {
    private String id;              //采集器ID
    private String name;            //采集器名称
    private String location;        //位置
    private Thresholds thresholds;

    @Data
    public static class Thresholds {
        private Double tempMax;             //温度阈值
        private Double tempMin;             //温度阈值
        private Double humMin;             //温度阈值
        private Double humMax;             //温度阈值

        public Thresholds(Double tempMax, Double tempMin, Double humMax, Double humMin) {
            this.tempMax = tempMax;
            this.tempMin = tempMin;
            this.humMin = humMin;
            this.humMax = humMax;
        }

        public Thresholds() {
        }
    }

    public SensorResponse(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public SensorResponse() {
    }

    public SensorResponse(String id, String name, String location, Thresholds thresholds) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.thresholds = thresholds;
    }

    //Bean -》 Response
    public SensorResponse getSensorResponse(RoomBean roomBean, WarnConfigBean warnConfigBean) {
        Thresholds thresholds = null;
        if (warnConfigBean != null)
            thresholds = new Thresholds(warnConfigBean.getTemStart(), warnConfigBean.getTemEnd(), warnConfigBean.getHumStart(), warnConfigBean.getHumEnd());
        return  new SensorResponse(roomBean.getRoomId(), roomBean.getRoomName(), roomBean.getRoomName(), thresholds);
    }
}
