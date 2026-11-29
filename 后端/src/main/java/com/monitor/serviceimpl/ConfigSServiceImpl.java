package com.monitor.serviceimpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.monitor.Iservice.IConfigSService;
import com.monitor.Mapper.ConfigSMapper;
import com.monitor.pojo.ConfigSBean;
import org.springframework.stereotype.Service;

@Service
public class ConfigSServiceImpl extends ServiceImpl<ConfigSMapper, ConfigSBean> implements IConfigSService { }
