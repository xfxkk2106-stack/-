package com.monitor.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.monitor.Response.ZoneResponse;
import lombok.Data;

/**
 * @Author: 曲兴康
 * @Date: 2026-03-03 2:13
 * @Description: 库存情况
 */
@TableName("Zone")
@Data
public class ZoneBean {

    @TableId(value = "id", type = IdType.AUTO)     //对应数据库中的主键自增
    private String  id;
    private String name;            //库名称
    private String slots;           //json数组 （货位情况）

    public ZoneBean() {
    }

    //respone -> bean
    public ZoneBean(ZoneResponse zoneResponse) {
        this.id = zoneResponse.getId();
        this.name = zoneResponse.getName();
        //list -> json
        this.slots = new  GsonBuilder().serializeNulls().create().toJson(zoneResponse.getSlots());
    }
}
