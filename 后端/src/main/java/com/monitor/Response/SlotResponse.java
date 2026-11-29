package com.monitor.Response;

import lombok.Data;

/*
* 货位
* */
@Data
public class SlotResponse {
    String id;
    String code;        //货位编号
    String status;      //'occupied' | 'empty' | 'maintenance'; // 状态：占用 | 空闲 | 维护
    String item;        //货物名称

    public SlotResponse(String id, String code, String status, String item) {
        this.id = id;
        this.code = code;
        this.status = status;
        this.item = item;
    }

    public SlotResponse() {
    }
}
