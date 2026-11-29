package com.monitor.serviceimpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.monitor.Iservice.ILogService;
import com.monitor.Mapper.LogMapper;
import com.monitor.pojo.LogBean;
import org.springframework.stereotype.Service;

@Service
public class LogServiceImpl extends ServiceImpl<LogMapper, LogBean> implements ILogService { }
