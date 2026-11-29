package com.monitor.serviceimpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.monitor.Iservice.IInventoryService;
import com.monitor.Mapper.InventoryMapper;
import com.monitor.pojo.InventoryRecordBean;
import org.springframework.stereotype.Service;

@Service
public class InventoryImpl extends ServiceImpl<InventoryMapper, InventoryRecordBean> implements IInventoryService { }
