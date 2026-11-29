package com.monitor.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.monitor.Response.SensorResponse;

import java.util.Date;

/**
 * @author qxk
 * @create 2024-07-02-12:32
 * 采集卡信息
 */
@TableName("Room")
public class RoomBean {
    @TableId(value = "id", type = IdType.AUTO)     //对应数据库中的主键自增
    private Integer id;     //key

    @TableField("room_name")
    private String roomName;    //设备名称

    @TableField("room_id")
    private String roomId;    //id

    @TableField("state")
    private Integer state;      //生存状态 1正常 0异常

    @TableField("show_state")
    private Integer showState;    //显示状态，默认不显示(0不显示，1显示）

    @TableField("create_time")
    private Date createTime;    //创建时间


    public void setId(Integer id) {
        this.id = id;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public void setState(Integer state) {
        this.state = state;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }

    public String getRoomName() {
        return roomName;
    }

    public Integer getState() {
        return state;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public Integer getShowState() {
        return showState;
    }

    public void setShowState(Integer showState) {
        this.showState = showState;
    }

    public RoomBean() {
    }

    public RoomBean(String roomName, String roomId, Integer state, Date createTime) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.state = state;
        this.createTime = createTime;
    }

    public RoomBean(String id) {
        this.roomId = id;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public RoomBean(Integer id, String roomName, String roomId, Integer state, Date createTime) {
        this.id = id;
        this.roomName = roomName;
        this.roomId = roomId;
        this.state = state;
        this.createTime = createTime;
    }

    public RoomBean(Integer id, Integer showState) {
        this.id = id;
        this.showState = showState;
    }

    public RoomBean(String roomId, String roomName) {
        this.roomId = roomId;
        this.roomName = roomName;
    }

    public RoomBean(String roomName, String roomId, Integer state, Integer showState, Date createTime) {
        this.id = id;
        this.roomName = roomName;
        this.roomId = roomId;
        this.state = state;
        this.showState = showState;
        this.createTime = createTime;
    }

    public RoomBean(Integer id, String roomName, String roomId, Integer state, Integer showState, Date createTime) {
        this.id = id;
        this.roomName = roomName;
        this.roomId = roomId;
        this.state = state;
        this.showState = showState;
        this.createTime = createTime;
    }

    public RoomBean(SensorResponse sensorResponse) {
        this.roomId = sensorResponse.getId();
        this.roomName = sensorResponse.getName();
    }

    @Override
    public String toString() {
        return "RoomBean{" +
                "id=" + id +
                ", roomName='" + roomName + '\'' +
                ", roomId='" + roomId + '\'' +
                ", state=" + state +
                ", showState=" + showState +
                ", createTime=" + createTime +
                '}';
    }
}
