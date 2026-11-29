package com.monitor.serviceimpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.monitor.Iservice.IConsultMsgService;
import com.monitor.Iservice.IRoomService;
import com.monitor.Mapper.ConsultMsgMapper;
import com.monitor.Mapper.RoomMapper;
import com.monitor.pojo.ConsultMsgBean;
import com.monitor.pojo.RoomBean;
import org.springframework.stereotype.Service;

@Service
public class ConsultMsgServiceImpl extends ServiceImpl<ConsultMsgMapper, ConsultMsgBean> implements IConsultMsgService { }
