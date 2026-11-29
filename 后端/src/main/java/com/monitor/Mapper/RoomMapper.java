package com.monitor.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.monitor.pojo.RoomBean;
import com.monitor.pojo.UserBean;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RoomMapper extends BaseMapper<RoomBean> {
}
