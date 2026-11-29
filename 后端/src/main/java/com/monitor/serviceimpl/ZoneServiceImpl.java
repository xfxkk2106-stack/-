package com.monitor.serviceimpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.monitor.Iservice.IZoneService;
import com.monitor.Mapper.ZoneMapper;
import com.monitor.pojo.ZoneBean;
import org.springframework.stereotype.Service;

@Service
public class ZoneServiceImpl extends ServiceImpl<ZoneMapper, ZoneBean> implements IZoneService {
}
