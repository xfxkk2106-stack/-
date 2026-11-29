package com.monitor.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.monitor.Iservice.IBaseDataConfigService;
import com.monitor.Iservice.IRoomService;
import com.monitor.Iservice.IUserService;
import com.monitor.Response.*;
import com.monitor.pojo.*;
import com.monitor.utils.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;


@Controller
public class ManageController {

    @Autowired
    IUserService iUserService;  //用户
    @Autowired
    IRoomService iRoomService;  //设备
    @Autowired
    IBaseDataConfigService iBaseDataConfigService;

    //    =====================================================【用户】=====================================================

    /*
      增添用户
        做好判断，防止重复提交。
        //添加管理员有风险，后续开发中 不止管理员权限，还有主管权限（可以增删改相对应区域的传感器）
    */
    @PostMapping("/users")
    public  ResponseEntity<?> addUser(@RequestBody UserResponse userResponse,HttpServletRequest servletRequest) {
        String userName = userResponse.getUsername();
        String passWord = userResponse.getPassword();
//        String name = userResponse.getName();
//        String role = userResponse.getRole();
//        String status = userResponse.getStatus();
//        String supervisorId = userResponse.getSupervisorId();
//        List assignedSensors = userResponse.getAssignedSensors();
        userResponse.setLastLogin(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));


        if(userName == null || passWord == null || userName.trim().equals("")|| passWord.trim().equals(""))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "用户名/密码为空", null,true));

        if (iUserService.count(new QueryWrapper<UserBean>().eq("user_name", userName)) > 0)        //  2重复增添
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "账号已存在", null,true));

        UserBean userBean = null;
        try {
            userBean = new UserBean(userResponse);
        } catch (ParseException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "时间转换出现问题，请联系开发人员", null,true));
        }
        boolean b = iUserService.save(userBean);
        if (!b) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "保存失败，请稍后再试，或联系开发人员", null,true));
        }
        LogBean log = new LogBean("管理员", "增添用户(状态):" + userBean.toString()+ "-state:" + b, new Date(), GetIpUtil.getIpAddress(servletRequest));
        //打印日志
        System.out.println(log.toString());
        //写入日志
        new ServerController().save(log);

        //生成响应内容
        return ResponseEntity.ok(new UserResponse(userBean));
    }

    /*
        展示所有用户信息
     */
    @GetMapping("/users")
    public ResponseEntity<?> manageUser() {
        //查询所有用户
        List<UserResponse> userResponses = new ArrayList<>();
        for (UserBean userBean : iUserService.list())
            userResponses.add(new UserResponse(userBean));
        return ResponseEntity.ok(userResponses);
    }

    /*
       更新用户信息
    */
    @PutMapping("/users/{id}")
    public ResponseEntity<?>  updateUser(@PathVariable("id") Integer id,@RequestBody UserResponse u,HttpServletRequest servletRequest) {
        Boolean b = null;
        try {
            b = iUserService.updateById(new UserBean(u));
        } catch (ParseException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "时间转换出现问题，请联系开发人员", null,true));
        }
        if(!b)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "保存失败，请稍后再试，或联系开发人员", null,true));

        /*
        * 日志操作
        * */
        LogBean log = new LogBean("管理员", "修改用户信息:" + u.toString(), new Date(), GetIpUtil.getIpAddress(servletRequest));
        System.out.println(log.toString());
        new ServerController().save(log);
        //返回响应
        return ResponseEntity.ok(u);
    }


    /*
      删除用户信息（逻辑删除）
      做好权限判断
   */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable("id") Integer id,HttpServletRequest servletRequest) {
        //power不可以使用int类型，否则mybatis_plus修改指定字段的时候，int类型会变为0，从而影响修改。而Integer则是null
        Boolean b =  iUserService.removeById(id);
        if(!b)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "删除失败，请稍后再试，或联系开发人员", null,true));
        return ResponseEntity.ok(null);
    }


//    =====================================================【设备】=====================================================

    /*
        展示所有的设备
     */
    @RequestMapping("/sensors")
    public  ResponseEntity<?> manage() {
        ArrayList<SensorResponse> sensors = new ArrayList<>();
        //查询所有传感器
        List<RoomBean> roomBeans = new ServerController().queryRoom();
        //查询对应的温湿度限制
        for (RoomBean roomBean : roomBeans) {
            List<WarnConfigBean> warn = new ServerController().queryWarn(new QueryWrapper<WarnConfigBean>().eq("r_id", roomBean.getRoomId()));
            sensors.add(new SensorResponse().getSensorResponse(roomBean,warn==null?null:warn.get(0)));
        }
        return ResponseEntity.ok(sensors); //成功
    }

    /*
        增添设备
            1）对设备号做个判断（判断设备号合法）
        做好判断，防止重复提交。
            判断设备号是否存在。
     */
    @PostMapping("/sensors")
    public ResponseEntity<?> addDevice(@RequestBody Map<String,String> reques,HttpServletRequest servletRequest) {
        System.out.println(AlertNumUtil.getMap().toString());
        String id = reques.get("id");       //传感器ID
        String name = reques.get("name");
        System.out.println("name+id = " + name+id);
        if(id == null || name == null || id.trim().equals("")||name.trim().equals(""))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400,"空信息",null,true));
        if (AlertNumUtil.getMap().get(id) != null) {            //ID已存在
            System.out.println("ID存在");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "ID存在", null, true));
        }
        for(String name1 : AlertNumUtil.getMap().values())       //校验采集器名称
            if (name.equals(name1)) {
                System.out.println("名称存在");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "名称存在", null, true));
            }
        //校验ID是否符合格式

        if (!judeId(id)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400,"ID不符合格式",null,true));
        }

        RoomBean roomBean = new RoomBean(name, id,1,0, new Date());
        boolean save = iRoomService.save(roomBean);
        if(!save)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400,"保存失败，请稍后再试。",null,true));
        if (!AddWarnUtil.setWarn(id)) {          //传感器设置默认值
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400,"传感器温度/湿度默认值设置失败。",null,true));
        }
        //更新map
        AlertNumUtil.getMap().put(id.toLowerCase(), name);
        //写入日志
        new ServerController().save(new LogBean("管理员","增添采集卡（r_id-r_name):"+id+"-"+name,new Date(), GetIpUtil.getIpAddress(servletRequest)));
        System.out.println(new LogBean("管理员", "增添采集卡（r_id-r_name):" + id + "-" + name, new Date(), GetIpUtil.getIpAddress(servletRequest)).toString());

        return ResponseEntity.ok(new SensorResponse(id,name));

    }

    /*
        删除设备,并删除其对应的阈值（但是历史记录不能删）
     */
    @RequestMapping("/sensors/{id}")
    public ResponseEntity<?> addDevice(@PathVariable("id") String roomID,HttpServletRequest servletRequest) {
        //删除传感器，删除传感器中的阈值配置
        if (!(new ServerController().removeRoom(new QueryWrapper<RoomBean>().eq("room_id", roomID)) && new ServerController().removeWarn(new QueryWrapper<WarnConfigBean>().eq("r_id", roomID))))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400,"删除传感器/阈值失败，请稍后再试。",null,true));
        //删除对应map
        AlertNumUtil.getMap().remove(roomID.toLowerCase());
        LogBean log = new LogBean("管理员", "删除采集卡:" + roomID, new Date(), GetIpUtil.getIpAddress(servletRequest));
        System.out.println(log.toString());
        new ServerController().save(log);
        return ResponseEntity.ok(new SensorResponse());
    }

    /*
     管理设备显示
    */
    @RequestMapping("/ManageRooms")
    public String manageRooms(String id, HttpServletRequest request,HttpSession session,HttpServletRequest servletRequest) throws UnsupportedEncodingException {
        if (id == null)
            return "Manage";

        String[] roomIDs = id.split(",");
        for (String msg : roomIDs) {
            for(RoomBean o : (ArrayList<RoomBean>)request.getSession().getAttribute("roomMsg")) {
                if(o.getId().equals(Integer.parseInt(msg))){
                    o.setShowState(o.getShowState() == 1?0:1);
                    iRoomService.updateById(new RoomBean(Integer.parseInt(msg),o.getShowState()));
                }
            }
        }
        new ServerController().save(new LogBean("管理员","管理采集器显示:"+roomIDs,new Date(), GetIpUtil.getIpAddress(servletRequest)));
        return "Manage";
    }

    /*
        批量增添采集卡
     */
    @RequestMapping("/addExcel")
    public String addExcel(String judge,MultipartFile file,Model model,HttpServletRequest request,HttpSession session,HttpServletRequest servletRequest){
        //防止重新提交
        if (!new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()).equals(judge))
            return "Manage";
        if(file == null || file.getOriginalFilename().equals("")){
            model.addAttribute("ErrorMsg", "请选择文件");
            return "Manage";
        }
        //判断文件类型是否为xlsx
        if (!file.getOriginalFilename().substring(file.getOriginalFilename().length()-4).equals("xlsx")) {
            model.addAttribute("ErrorMsg", "请使用标准文件");
            return "Manage";
        }
        try {
            List<List> lists = ExcelInputUtil.readExcel(file);
            List<RoomBean> roomBeans = lists.get(0);
            List<RoomBean> errors = lists.get(1);
            if (roomBeans.size()+errors.size() <= 0) {
                model.addAttribute("ErrorMsg", "文件数据为空");
                return "Manage";
            }

            //存储数据库
            boolean b = iRoomService.saveBatch(roomBeans);
            //写入日志
            new ServerController().save(new LogBean("管理员","批量增添采集卡:"+roomBeans.toString(),new Date(), GetIpUtil.getIpAddress(servletRequest)));

            if (b) {
                //修改完成之后，需要更新session
                List<RoomBean> r = (List<RoomBean>) request.getSession().getAttribute("roomMsg");
                //插入新数据
                for (RoomBean o : roomBeans)
                    r.add(o);
                if (errors.size() >0)
                    model.addAttribute("ErrorMsg", "【请检查采集器ID/名称是否重复。】以下采集卡存储异常:"+errors.toString());
                return "Manage";
            } else {
                model.addAttribute("ErrorMsg", "存储异常【请检查以下采集器ID/名称是否重复。】："+errors.toString());
            }
        } catch (IOException e) {
            model.addAttribute("ErrorMsg", "读取异常【请检查是否是标准模板文件】");
        }
        return "Manage";
    }

    /*
     * 数据库配置信息
     * */
    @ResponseBody
    @RequestMapping("/baseDataConfig")
    public Integer baseDataConfig(Long size,Integer d,HttpServletRequest servletRequest) {
        if(size == null && d==null)
            return 2;

        boolean valve = false;           //Is size or date null?
        BaseDataConfigBean baseDataConfigBean = new BaseDataConfigBean();

        if (size != null) {
            valve = true;
            baseDataConfigBean.setSize(size);
        }
        if (d != null) {
            valve = true;
            baseDataConfigBean.setDate((long)( d * 24 * 60 * 60 * 1000));
        }
        if (valve) {
            boolean token = false;          //save or update
            QueryWrapper<BaseDataConfigBean> queryWrapper = new QueryWrapper<BaseDataConfigBean>().eq("id", 1);
            if (iBaseDataConfigService.count(queryWrapper) > 0)
                token = true;

            if (token) {
                if (!iBaseDataConfigService.update(baseDataConfigBean, queryWrapper))
                    return -1;
            }else{
                if (!iBaseDataConfigService.save(baseDataConfigBean))
                    return -1;
            }

            if(d != null)
                HuanCunUtil.getBaseDataConfigBean().setDate(baseDataConfigBean.getDate());
            if(size != null)
                HuanCunUtil.getBaseDataConfigBean().setSize(size);
        }
        new ServerController().save(new LogBean("管理员","数据库配置（个数-时间（天））:"+size+"-"+d,new Date(), GetIpUtil.getIpAddress(servletRequest)));
        return 1;
    }

    /*
    * 更新设备
    * */
    @PutMapping("/sensors/{id}")
    public ResponseEntity<?> updataSensor(@PathVariable("id") String id,@RequestBody SensorResponse s,HttpServletRequest servletRequest) {
        QueryWrapper<WarnConfigBean> qu = new QueryWrapper<WarnConfigBean>().eq("r_id", id);    //设置查询条件
        //查询对应的阈值
        List<WarnConfigBean> warn = new ServerController().queryWarn(qu);
        RoomBean roomBean = new RoomBean(s);
        if (s.getThresholds() != null) {        //用户想修改传感器的阈值
            WarnConfigBean warnConfigBean = new WarnConfigBean(s);
            if (!new ServerController().update(warnConfigBean, qu))
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "更新阈值失败，请联系开发者", null, true));

            //写入日志
            boolean log = new ServerController().save(new LogBean("管理员", "更新采集卡阈值:" + warnConfigBean.toString(), new Date(), GetIpUtil.getIpAddress(servletRequest)));
            System.out.println(log);
            //返回响应
            return ResponseEntity.ok(new SensorResponse().getSensorResponse(roomBean,warn==null?null:warn.get(0)));
        }

        boolean b = new ServerController().update(roomBean, new QueryWrapper<RoomBean>().eq("room_id", id));
        if(!b)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400,"更新失败，请联系开发者",null,true));
        //写入日志
        new ServerController().save(new LogBean("管理员","更新采集卡（r_id-r_name):"+id+"-"+roomBean.getRoomName(),new Date(), GetIpUtil.getIpAddress(servletRequest)));
        System.out.println(new LogBean("管理员", "更新采集卡（r_id-r_name):" + id + "-" + roomBean.getRoomName(), new Date(), GetIpUtil.getIpAddress(servletRequest)).toString());

        return ResponseEntity.ok(new SensorResponse().getSensorResponse(roomBean,warn==null?null:warn.get(0)));
    }


    //    ================================================【货物管理】================================================

    /*
    * 获取库区
    * */
    @GetMapping("/zones")
    public ResponseEntity<?> getZones() {
        //返回响应
        List<ZoneResponse> zoneResponses = new ArrayList<>();
        //查询所有
        List<ZoneBean> zoneBeans = ServerController.serverController.listZones();
        if (zoneBeans!=null)
            for (ZoneBean zoneBean : zoneBeans)
                zoneResponses.add(new ZoneResponse(zoneBean));
        return ResponseEntity.ok(zoneResponses);
    }

    /*
    * 创建(添加）库区
    * */
    @PostMapping("/zones")
    public ResponseEntity<?> createZones(@RequestBody ZoneResponse zoneResponse, HttpServletRequest servletRequest) {
        ServerController.serverController.save(new ZoneBean(zoneResponse));
        return ResponseEntity.ok(zoneResponse);
    }

    /*
    * 更新库区(后续需要判断如果是删减个数，则需要判断是否有货物）
    * */
    @PutMapping("/zones/{id}")
    public ResponseEntity<?> updataZones(@PathVariable("id") String id,@RequestBody ZoneResponse s, HttpServletRequest servletRequest) {
        ServerController.serverController.update(new ZoneBean(s));
        return ResponseEntity.ok(s);
    }

    /*
     * 删除库区(需要将货物都清楚干净）
     * */
    @DeleteMapping("/zones/{id}")
    public ResponseEntity<?> deleteZones(@PathVariable("id") String id, HttpServletRequest servletRequest) {
        //判断是否还有货位上是否有货物(状态）
        ZoneBean zoneBean = ServerController.serverController.listZones(id).get(0);
        for (SlotResponse slot : new ZoneResponse(zoneBean).getSlots())
            if (slot.getStatus().equals("occupied"))        //有货物
                return ResponseEntity.ok(new R(400, "删除失败，请稍后再试/联系开发人员。", null, true));
        if (!ServerController.serverController.removeZone(id))
            return ResponseEntity.ok(new R(400, "删除失败，请稍后再试/联系开发人员。", null, true));
        return ResponseEntity.ok(null);
    }

    /*
     * 更新货位状态(进货/出货) (保留：应该较有传感器控制）
     * */
    @PatchMapping("/zones/{zoneId}/slots/{slotId}")
    public ResponseEntity<?> updateSlots(@PathVariable("id") String id,@RequestBody SlotResponse s,HttpServletRequest servletRequest) {
        List<SlotResponse> slots = new ZoneResponse(ServerController.serverController.listZones(id).get(0)).getSlots();     //查询对应库中的所有货位
        for (SlotResponse slot : slots) {           //寻找对应货位号
            if (slot.getId().equals(id)) {
                slot.setStatus(s.getStatus());      //更新状态
                slot.setItem(s.getItem());          //货物名称
            }
        }
        return ResponseEntity.ok(null);
    }

    //    ================================================【库存】================================================

    /*
     * 查询出入库记录
     * */
    @GetMapping("/inventory")
    public ResponseEntity<?> updateSlots() {
        List<InventoryRecordBean> inventoryRecordBeans = ServerController.serverController.listInventoty();
        if(inventoryRecordBeans == null)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "查询失败，请联系开发者", null, true));
        //返回响应
        List<InventoryRecordResponse> inventoryRecordResponses = new ArrayList<>();
        //bean --> Response
        for (InventoryRecordBean inventoryRecordBean : inventoryRecordBeans)
            inventoryRecordResponses.add(new InventoryRecordResponse(inventoryRecordBean));
        return ResponseEntity.ok(inventoryRecordResponses);
    }

    /*
     * 增加库存记录
     * */
    @PostMapping("/inventory")
    public ResponseEntity<?> updateSlots(@RequestBody InventoryRecordResponse s, HttpServletRequest servletRequest) {
        try {
            InventoryRecordBean inventoryRecordBean = new InventoryRecordBean(s);
            if (!ServerController.serverController.save(inventoryRecordBean))
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "添加失败，请联系开发者", null, true));
            //设置ID 并返回响应
            s.setId(inventoryRecordBean.getId()+"");
            return ResponseEntity.ok(s);
        } catch (ParseException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new R(400, "时间转换失败，请联系开发者", null, true));
        }
    }

        //    ================================================【工具】================================================
    public static boolean judeId(String id) {
        return id.split("").length == 4;
    }
}
