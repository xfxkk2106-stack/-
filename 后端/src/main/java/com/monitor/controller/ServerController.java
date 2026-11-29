package com.monitor.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.monitor.Iservice.*;
import com.monitor.Mapper.UserMapper;
import com.monitor.pojo.*;
import com.monitor.utils.EmailSendUtil;
import org.apache.ibatis.jdbc.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * 初始化操作
 *  1. 因在非controller层中，无法直接注入，因此在初始化阶段将其构建成功。
 */
@Component
public class ServerController implements CommandLineRunner {

    /*
        坚决不可以加上static，否为为null
     */
    /*
    * 数据库
    * */
    @Autowired
    private IConsultMsgService iConsultMsgService;
    @Autowired
    private IWarnConfigService iWarnConfigService;
    @Autowired
    private IRoomService iRoomService;
    @Autowired
    private IUserService iUserService;
    @Autowired
    private HttpSession httpSession;
    @Autowired
    private ILogService logService;
    @Autowired
    IConfigSService iConfigSService;
    @Autowired
    IZoneService iZoneService;
    @Autowired
    IInventoryService iInventoryService;
    /*
    * 邮箱发送
    * */
    @Autowired
    EmailSendUtil emailSendUtil;

    //创建自己为对象，否则无法在非static状态下调用service
    public static ServerController serverController;        //应该可以是非static状态

    /*
        初始化操作
     */
    @Override
    public void run(String... args) throws Exception {
        serverController = this;
        serverController.iConsultMsgService = this.iConsultMsgService;
        serverController.iWarnConfigService = this.iWarnConfigService;
        serverController.iRoomService = this.iRoomService;
        serverController.iUserService = this.iUserService;
        serverController.emailSendUtil = this.emailSendUtil;
        serverController.iConfigSService = this.iConfigSService;
        serverController.iZoneService = this.iZoneService;
        serverController.iInventoryService = this.iInventoryService;
    }

    //非controller层，可调用方法。
    //保存
    public boolean save(ConsultMsgBean consultMsgBean) {
       return serverController.iConsultMsgService.save(consultMsgBean);
    }
    public boolean save(LogBean logBean) {
       return serverController.logService.save(logBean);
    }

    public boolean save(WarnConfigBean w) {
       return serverController.iWarnConfigService.save(w);
    }
    public boolean save(UserBean w) {
       return serverController.iUserService.save(w);
    }
    public boolean save(ZoneBean w) {
       return serverController.iZoneService.save(w);
    }
    public boolean save(InventoryRecordBean w) {
       return serverController.iInventoryService.save(w);
    }
    //查询个数
    public long countRoom(QueryWrapper queryWrapper) {
        return serverController.iRoomService.count(queryWrapper);
    }
    public long countWarn(QueryWrapper queryWrapper) {
        return serverController.iWarnConfigService.count(queryWrapper);
    }

    //查询传感器
    public List<RoomBean> queryRoom(QueryWrapper<RoomBean> queryWrapper) {
        return serverController.iRoomService.list(queryWrapper);
    }
    public List<RoomBean> queryRoom() {
        return serverController.iRoomService.list();
    }
    //条件查询用户
    public List<UserBean> queryUser(QueryWrapper<UserBean> queryWrapper) {
        return serverController.iUserService.list(queryWrapper);
    }
    public List<WarnConfigBean> queryWarn(QueryWrapper<WarnConfigBean> queryWrapper) {
        List<WarnConfigBean> list = serverController.iWarnConfigService.list(queryWrapper);
        return list != null && list.size()>0?list:null;
    }
    public List<ConfigSBean> queryConfigS() {
        List<ConfigSBean> list = serverController.iConfigSService.list();
        return list != null && list.size()>0?list:null;
    }
    public List<ZoneBean> listZones() {
        List<ZoneBean> list = serverController.iZoneService.list();
        return list != null && list.size()>0?list:null;
    }
    public List<ZoneBean> listZones(String id) {
        List<ZoneBean> list = serverController.iZoneService.list(new QueryWrapper<ZoneBean>().eq("id",id));
        return list != null && list.size()>0?list:null;
    }
    public List<InventoryRecordBean> listInventoty() {
        return serverController.iInventoryService.list();
    }

    //修改
    public boolean updateWarnByRID(WarnConfigBean warnConfigBean) {
        return serverController.iWarnConfigService.update(warnConfigBean, new QueryWrapper<WarnConfigBean>().eq("r_id", warnConfigBean.getrId()));
    }
    public boolean update(UserBean userBean) {
        return serverController.iUserService.updateById(userBean);
    }
    public boolean update(WarnConfigBean warnConfigBean,QueryWrapper<WarnConfigBean> queryWrapper) {
        return serverController.iWarnConfigService.update(warnConfigBean,queryWrapper);
    }
    public boolean update(RoomBean roomBean,QueryWrapper<RoomBean> queryWrapper) {
        return serverController.iRoomService.update(roomBean, queryWrapper);
    }
    public boolean update(ZoneBean roomBean) {
        return serverController.iZoneService.updateById(roomBean);
    }

    //删除
    public boolean removeRoom(QueryWrapper<RoomBean> queryWrapper) {
        return serverController.iRoomService.remove(queryWrapper);
    }
    public boolean removeWarn(QueryWrapper<WarnConfigBean> queryWrapper) {
        return serverController.iWarnConfigService.remove(queryWrapper);
    }
    public boolean removeZone(String id) {
        return serverController.iZoneService.removeById(id);
    }

    public HttpSession getHttpSession() {
        return httpSession;
    }
    //邮箱发送
    public EmailSendUtil getEmailSendUtil() {
        return emailSendUtil;
    }
}
