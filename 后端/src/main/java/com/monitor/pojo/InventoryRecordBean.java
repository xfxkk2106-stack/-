package com.monitor.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.monitor.Response.InventoryRecordResponse;
import lombok.Data;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Author: 曲兴康
 * @Date: 2026-03-03 20:58
 * @Description:    出库入库
 */

@Data
@TableName("Inventory")
public class InventoryRecordBean {
    @TableId(value = "id", type = IdType.AUTO)     //对应数据库中的主键自增
    Integer id;          //id
    String itemName;        //货物名称
    String sku;        //货物编号
    Integer quantity;        //数量
    String type;        //类型 'IN' | 'OUT';  入库 | 出库
    Date timestamp;        //时间
    String handler;        //经办人
    String location;        //位置

    public InventoryRecordBean() {
    }

    public InventoryRecordBean(Integer id, String itemName, String sku, Integer quantity, String type, Date timestamp, String handler, String location) {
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
     * response --> bean
     * */
    public InventoryRecordBean(InventoryRecordResponse inventoryRecordBean) throws ParseException {
        this.itemName = inventoryRecordBean.getItemName();
        this.sku = inventoryRecordBean.getSku();
        this.quantity = Integer.parseInt(inventoryRecordBean.getQuantity());
        this.type = inventoryRecordBean.getType();
        this.timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm").parse(inventoryRecordBean.getTimestamp());;
        this.handler = inventoryRecordBean.getHandler();
        this.location = inventoryRecordBean.getLocation();
    }
}
