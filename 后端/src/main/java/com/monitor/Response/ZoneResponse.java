package com.monitor.Response;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.monitor.pojo.ZoneBean;
import lombok.Data;

import java.util.List;

/*
* 库存
* */

@Data
public class ZoneResponse {
    String id;
    String name;        //库存名称
    List<SlotResponse> slots;       //包含的货位

    public ZoneResponse(String id, String name, List<SlotResponse> slots) {
        this.id = id;
        this.name = name;
        this.slots = slots;
    }

    public ZoneResponse() {
    }

    //bean --> Response
    public ZoneResponse(ZoneBean zoneBean) {
        this.id = zoneBean.getId();
        this.name = zoneBean.getName();
        //json -> list
        this.slots = new GsonBuilder().serializeNulls().create().fromJson(zoneBean.getSlots(),  new TypeToken<List<SlotResponse>>() {}.getType() );
    }
}
