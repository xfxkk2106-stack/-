package com.monitor.serviceimpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.monitor.Iservice.IRoomService;
import com.monitor.Mapper.RoomMapper;
import com.monitor.pojo.RoomBean;
import org.springframework.stereotype.Service;

@Service
public class RoomServiceImpl extends ServiceImpl<RoomMapper, RoomBean> implements IRoomService {
}
