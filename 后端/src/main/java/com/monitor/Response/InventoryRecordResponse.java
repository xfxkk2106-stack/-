package com.monitor.Response;

import com.monitor.pojo.InventoryRecordBean;
import lombok.Data;

import java.text.SimpleDateFormat;

/**
 * @Author: 曲兴康
 * @Date: 2026-03-03 20:58
 * @Description:    出库入库
 */
@Data
public class InventoryRecordResponse {
    String id;          //id
    String itemName;        //货物名称
    String sku;        //货物编号
    String quantity;        //数量
    String type;        //类型 'IN' | 'OUT';  入库 | 出库
    String timestamp;        //时间
    String handler;        //经办人
    String location;        //位置

    public InventoryRecordResponse() {
    }

    public InventoryRecordResponse(String id, String itemName, String sku, String quantity, String type, String timestamp, String handler, String location) {
        this.id = id;
        this.itemName = itemName;
        this.sku = sku;
        this.quantity = quantity;
        this.type = type;
        this.timestamp = timestamp;
        this.handler = handler;
        this.location = location;
    }

    /*
    * bean --> response
    * */
    public InventoryRecordResponse(InventoryRecordBean inventoryRecordBean) {
        this.id = inventoryRecordBean.getId()+"";
        this.itemName = inventoryRecordBean.getItemName();
        this.sku = inventoryRecordBean.getSku();
        this.quantity = inventoryRecordBean.getQuantity()+"";
        this.type = inventoryRecordBean.getType();
        this.timestamp =  new SimpleDateFormat("yyyy-MM-dd HH:mm").format(inventoryRecordBean.getTimestamp());;
        this.handler = inventoryRecordBean.getHandler();
        this.location = inventoryRecordBean.getLocation();
    }

}
