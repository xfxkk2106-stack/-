package com.monitor.serviceimpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.monitor.Iservice.IBaseDataConfigService;
import com.monitor.Mapper.BaseDataConfigMapper;
import com.monitor.pojo.BaseDataConfigBean;
import org.springframework.stereotype.Service;

@Service
public class BaseDataConfigServiceImpl extends ServiceImpl<BaseDataConfigMapper, BaseDataConfigBean> implements IBaseDataConfigService { }
