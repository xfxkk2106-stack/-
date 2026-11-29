package com.monitor.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.monitor.Iservice.IConsultMsgService;
import com.monitor.Iservice.IRoomService;
import com.monitor.Response.QueryMsgResponse;
import com.monitor.pojo.*;
import com.monitor.utils.ExcelInputUtil;
import com.monitor.utils.MinioUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author qxk
 * @create 2024-07-11-16:52
 *
 */
@Controller
public class QueryMsgController {

    @Autowired
    MinioUtils minioUtils;
    @Autowired
    private IConsultMsgService consultMsgService;
    @Autowired
    private IRoomService roomService;


    private String roomName;


    /*
        查询(检测信息，历史记录）
     */
    @RequestMapping("/sensors/{id}/data")
    public ResponseEntity<?> queryMsg(@PathVariable("id") String sensorID) {
        //符合条件的数据
        List<ConsultMsgBean> consultMsgBeans = consultMsgService.list(new QueryWrapper<ConsultMsgBean>().eq("room_id", sensorID));
        if(consultMsgBeans == null)     //无历史数据
            return ResponseEntity.ok(new ArrayList<QueryMsgResponse>());

        //Response
        List<QueryMsgResponse> queryMsgResponses = new ArrayList<>();
        for (ConsultMsgBean consultMsgBean : consultMsgBeans)
            queryMsgResponses.add(QueryMsgResponse.getQueryMsgResponse(consultMsgBean));



        return ResponseEntity.ok(queryMsgResponses);

    }

//    //导出信息
//    @RequestMapping(value = "AQueryMsg",produces = "application/vnd.ms-excel")
//    @ResponseBody
//    public byte[] outputQueryMsg(String msg) throws IOException {
//        byte[] a = new byte[0];
//        if (msg != null && !msg.trim().equals("")) {
//            List<ConsultToHtmlBean> list = new Gson().fromJson(msg, new TypeToken<ArrayList<ConsultToHtmlBean>>() {
//            }.getType());
//            File file = new File("QueryMsg.xls");
//            //查询信息写入Excel中
//            ExcelInputUtil.SXSSWF(file,list);
//            FileInputStream fileInputStream = new FileInputStream(file);
//            a = new byte[(int) file.length()];       //定义byte[] 的大小
//            fileInputStream.read(a);
//            fileInputStream.close();
//            file.delete();
//            return a;
//        }
//    return a;
//    }

//    ================================================工具以下===============================================================================

    /*
     * 简化 switch
     * */
    public static QueryWrapper<ConsultMsgBean> getQu(QueryWrapper<ConsultMsgBean> w, String culName, Object start,Object end) {
        return start == null ? end == null ? w : w.ge(culName, end) : end != null ? w.between(culName, end, start):w.le(culName,start);
    }

}
