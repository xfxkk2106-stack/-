package com.monitor.serviceimpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.monitor.Iservice.IWarnConfigService;
import com.monitor.Mapper.WarnConfigMapper;
import com.monitor.pojo.WarnConfigBean;
import org.springframework.stereotype.Service;

@Service
public class WarnConfigServiceImpl extends ServiceImpl<WarnConfigMapper, WarnConfigBean> implements IWarnConfigService {
}
