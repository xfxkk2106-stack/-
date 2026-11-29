package com.monitor.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

/**
 * @author qxk
 * @create 2024-07-02-13:38
 */
@TableName("BaseDataConfig")
public class BaseDataConfigBean {
    @TableId(value = "id", type = IdType.AUTO)     //对应数据库中的主键自增
    private Integer id;     //key

    private Long size;      //数据库个数存储信息

    private Long date;         //数据存储时间(时间戳）

    @Override
    public String toString() {
        return "BaseDataConfigBean{" +
                "id=" + id +
                ", size=" + size +
                ", date=" + date +
                '}';
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Long getSize() {
        return size;
    }

    public void setSize(Long size) {
        this.size = size;
    }

    public Long getDate() {
        return date;
    }

    public void setDate(Long date) {
        this.date = date;
    }

    public BaseDataConfigBean(Integer id, Long size, Long date) {
        this.id = id;
        this.size = size;
        this.date = date;
    }

    public BaseDataConfigBean() {
    }
}
