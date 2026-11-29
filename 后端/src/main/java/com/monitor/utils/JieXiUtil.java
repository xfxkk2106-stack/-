package com.monitor.utils;

import com.monitor.controller.CulPTodayController;
import com.monitor.controller.ServerController;
import com.monitor.pojo.*;
import org.apache.ibatis.jdbc.Null;

import java.util.*;

/*
 * 解析协议
 * */
public class JieXiUtil {
    /*
     * byte转换为16进制字符串
     * */
    private static String toHex(byte b) {
        return b < 0 ? Integer.toHexString(b).substring(6).length()==1?"0"+Integer.toHexString(b).substring(6):Integer.toHexString(b).substring(6)
                : Integer.toHexString(b).length() == 1 ?"0"+Integer.toHexString(b):Integer.toHexString(b);
    }

    /*
     * 写入针头针尾
     * */
    private byte[] setZhenTW(int heard,int tail,byte[] b) {
        byte[] msg = b;
        //针头
        msg[0] = (byte)heard;
        msg[1] = (byte)heard;
        //针尾
        msg[b.length - 2] = (byte)tail;
        msg[b.length - 1] = (byte)tail;
        return msg;
    }

    /*
     * 生成采集卡ID byte
     * */
    private byte[] getIdByte(String ID) {
        //判断是否是4位16进制数
        if (ID.length() != 4)
            return null;
        byte[] msg = new byte[2];
        //ID是2字节数（4个16进制）将其分解为两个一字节数值
        msg[0] = (byte) Integer.parseInt(ID.substring(0, 2), 16);     //ID前部分
        msg[1] = (byte) Integer.parseInt(ID.substring(2, 4), 16);     //ID后部分
        return msg;
    }

    /*
     * 校验CRC校验（待实现）
     * */
    private int[] judgeCRC() {
        int[] msg = new int[2];
        msg[0] =  0xFF;
        msg[1] = 0xFF;
        return msg;
    }
    /*
     *生成CRC校验（待实现）
     * */
    private byte[] getCRC() {
        byte[] msg = new byte[2];
        msg[0] =  (byte)0xFF;
        msg[1] = (byte)0xFF;
        return msg;
    }

    /*
     * 校验针头针尾，CRC
     * */
    private boolean jiaoYan(int heard,int tail,byte[] msg) {
        int length = msg.length;                //msg长度
        //判断针头针尾，判断CRC 是否合法
        int[] crc = judgeCRC();
        if ((msg[0] & 0xff) == heard && (msg[1] & 0xff) == heard && (msg[length - 2] & 0xff) == tail && (msg[length - 1] & 0xff) == tail) {
            if (crc[0] == (msg[length - 4] & 0xff) && crc[1] == (msg[length - 3] & 0xff)) {
                return true;
            }
        }
        return false;
    }

    /*
     * 读取采集卡ID
     * */
    public static String getRoomId(byte[] msg) {
        return "" + toHex(msg[2]) + toHex(msg[3]);
    }


    /*
     * 生成下发配置单个属性
     * num数据值，bSize字节数
     * */
    private byte[] setWarnOne(int num,int bSize) {
        byte[] bytes = new byte[bSize];
        String sS = Integer.toHexString(num);        //16进制
        String temMsgS = "";
        for (int i = bSize*2; i > sS.length(); i--)
            temMsgS += "0";
        temMsgS += sS;
        for(int i = 0,index = 0;i<bSize;i++)
            bytes[i] = (byte) Integer.parseInt(temMsgS.substring(index, index+=2), 16);
        return bytes;
    }

    /*
     * 写入配置信息
     * */
    private byte[] setWarnConfig(WarnConfigBean bean) {
        byte[] bytes = new byte[17];
        int index = 0;      //索引
        //设置温度
        byte[] bytesOne = setWarnOne((int)(bean.getTemStart() * 100) + 32768,2);
        bytes[index++] = bytesOne[0];
        bytes[index++] = bytesOne[1];
        //下限
        bytesOne = setWarnOne((int)(bean.getTemEnd() * 100) + 32768,2);
        bytes[index++] = bytesOne[0];
        bytes[index++] = bytesOne[1];

        // 设置湿度
        bytesOne = setWarnOne((int)(bean.getHumStart() * 10),2);
        bytes[index++] = bytesOne[0];
        bytes[index++] = bytesOne[1];
        //下限
        bytesOne = setWarnOne((int)(bean.getHumEnd() * 10),2);
        bytes[index++] = bytesOne[0];
        bytes[index++] = bytesOne[1];

        //设置电压
        bytesOne = setWarnOne((int)(bean.getvStart() * 10),2);
        bytes[index++] = bytesOne[0];
        bytes[index++] = bytesOne[1];
        bytesOne = setWarnOne((int)(bean.getHumEnd() * 10),2);
        bytes[index++] = bytesOne[0];
        bytes[index++] = bytesOne[1];

        //设置电流
        bytesOne = setWarnOne((int) (int)(bean.getiStart() * 10),2);
        bytes[index++] = bytesOne[0];
        bytes[index++] = bytesOne[1];
        bytesOne = setWarnOne((int) (int)(bean.getiStart() * 10),2);
        bytes[index++] = bytesOne[0];
        bytes[index++] = bytesOne[1];

        //设置用电量
        bytesOne = setWarnOne((int)(bean.getP()),3);
        bytes[index++] = bytesOne[0];
        bytes[index++] = bytesOne[1];
        bytes[index++] = bytesOne[2];
        return bytes;

    }

    /*
     * 解析配置数据（上下限）
     * (数据信息，配置文件的索引信息）
     * */
    private WarnConfigBean getWarnMsg(byte[] msg,int index) {
        WarnConfigBean warnConfigBean = new WarnConfigBean();
        //温度
        int wd_s = Integer.parseInt(toHex(msg[index++]) + "" + toHex(msg[index++]), 16);
        warnConfigBean.setTemStart((wd_s>=32768?(wd_s-32768)*-1:wd_s)/100.00);
        int wd_e = Integer.parseInt(toHex(msg[index++]) + "" + toHex(msg[index++]), 16);
        warnConfigBean.setTemStart((wd_e>=32768?(wd_e-32768)*-1:wd_e)/100.00);
//        warnConfigBean.setTemEnd((Integer.parseInt(toHex(msg[index++]) + "" + toHex(msg[index++]), 16)-32768)/100.00);
        //湿度
        warnConfigBean.setHumStart(Integer.parseInt(toHex(msg[index++]) + "" + toHex(msg[index++]), 16)/10.0);
        warnConfigBean.setHumEnd(Integer.parseInt(toHex(msg[index++]) + "" + toHex(msg[index++]), 16)/10.0);
        //电压
        warnConfigBean.setvStart(Integer.parseInt(toHex(msg[index++]) + "" + toHex(msg[index++]), 16)/10.0);
        warnConfigBean.setvEnd(Integer.parseInt(toHex(msg[index++]) + "" + toHex(msg[index++]), 16)/10.0);
        //电流
        warnConfigBean.setiStart(Integer.parseInt(toHex(msg[index++]) + "" + toHex(msg[index++]), 16)/10.0);
        warnConfigBean.setiEnd(Integer.parseInt(toHex(msg[index++]) + "" + toHex(msg[index++]), 16)/10.0);
        //用电量
        warnConfigBean.setP(Integer.parseInt(toHex(msg[index++]) + toHex(msg[index++])+toHex(msg[index++]), 16));
        return warnConfigBean;
    }

    /*
    * 比较两个warnBean是否一致
    * */
    public static boolean eqWarnBean(WarnConfigBean x,WarnConfigBean y) {
        if(x.getTemStart() == y.getTemStart() && x.getTemEnd() == y.getTemEnd()
                && x.getHumStart() == y.getHumStart() && x.getHumEnd() == y.getHumEnd()
                && x.getiStart() == y.getiStart() && x.getiEnd() == y.getiEnd()
                && x.getvStart() == y.getvStart() && x.getvEnd() == y.getvEnd()
                && x.getP() == y.getP())
            return true;
        return false;
    }


    /*  ===================================上述是工具=================================== */

    /*
    * 生成对采集卡的反馈信息
    * */
    public byte[] getFeedBack(boolean b) {
        byte[] bytes = new byte[8];
        int index =0;
        bytes[index++] = (byte)0xce;
        bytes[index++] = (byte)0xce;
        bytes[index++] = (byte) 0x8;
        if(b)
            bytes[index++] = (byte) 0x59;
        else
            bytes[index++] = (byte) 0x4E;
        bytes[index++] = (byte) 0xff;
        bytes[index++] = (byte) 0xff;
        bytes[index++] = (byte) 0xed;
        bytes[index++] = (byte) 0xed;
        return bytes;
    }
    public byte[] getFeedBack(boolean b,String ID) {
        byte[] bytes = new byte[10];
        int index =0;
        bytes[index++] = (byte)0xce;
        bytes[index++] = (byte)0xce;
        bytes[index++] = (byte) Integer.parseInt(ID.substring(0, 2),16);
        bytes[index++] = (byte) Integer.parseInt(ID.substring(2, 4),16);
        if(b)
            bytes[index++] = (byte) 0x59;
        else
            bytes[index++] = (byte) 0x4E;
        bytes[index++] = (byte) 0xff;
        bytes[index++] = (byte) 0xff;
        bytes[index++] = (byte) 0xed;
        bytes[index++] = (byte) 0xed;
        return bytes;
    }

    /*
     *解析采集卡上传的数据
     *  1.返回采集卡ID，用于初始化时和端口号进行相匹配
     *  2.校验 采集卡 与 服务器 配置信息是否一致。
     *      若不一致则按照采集卡为标准
     * */
    public ConsultMsgBean getMsg(byte[] msg) {
        /*
        * 校验数据完整性
        * */
        if (!jiaoYan(0xCD, 0xED, msg))
            return null;

        /*
        * 读取采集卡数据
        * */
        int index = 4;      //数据位信息_索引
        ConsultMsgBean c = new ConsultMsgBean();        //存放采集卡数据信息
        c.setConsultTime(new Date());        //设置查询时间
        String roomId = getRoomId(msg);      //读取采集卡ID （2字节）
//        System.out.println("roomId = " + roomId);
        c.setRoomId(roomId);
        //计算数值
        double wd_10;       //温度
        if ((wd_10 = Integer.parseInt(toHex(msg[index++]) + toHex(msg[index++]) + "", 16)) != 65535) {
            wd_10 = (wd_10>=32768?(wd_10-32768)*-1:wd_10) / 100.00;       //计算
            c.setTemperature(wd_10);
        }
        double sd_10;       //湿度
        if ((sd_10 = (Integer.parseInt(toHex(msg[index++]) + toHex(msg[index++]) + "", 16))) != 65535) {
            sd_10 /= 100.0;
            c.setHumidity(sd_10);
        }
        double v_10;       //电压
        if ((v_10 = (Integer.parseInt(toHex(msg[index++]) + toHex(msg[index++]) + "", 16))) != 65535) {
            v_10 /= 10.0;
            c.setV(v_10);
        }
        double i_10;       //电流
        if ((i_10 = (Integer.parseInt(toHex(msg[index++]) + toHex(msg[index++]) + "", 16))) != 65535) {
            i_10 /= 10.0;
            c.setI(i_10);
        }
        Integer p_10;       //用电量
        if ((p_10 = (Integer.parseInt(toHex(msg[index++]) + toHex(msg[index++]) + toHex(msg[index++]) + "", 16))) != 16777215) {
            c.setP(p_10);
            CulPTodayController.getNums().put(roomId, p_10);
        }
        if ((Integer.parseInt(toHex(msg[index])+ "", 16)) != 255) {       //开关
            c.setKg((msg[index]&0xff) == 0xAA?true:false);
        }

        /*
        *  解析配置信息(暂时略）
        * */
//        WarnConfigBean warnMsg = getWarnMsg(msg,index+1);     //配置信息
//        warnMsg.setrId(roomId);         //存入roomID
        /*
        *   判断 此room warn是否存在
        *       若存在 则判断是否一致
        *           若不一致 则修改数据库（依采集卡为准）
        *       若不存在则保存
        * */
//        WarnConfigBean warnConfigBean = AlertNumUtil.getRoom_warn().get(roomId);
//        if (warnConfigBean != null) {
//            if (!eqWarnBean(warnConfigBean, warnMsg))
//                ServerController.serverController.updateWarnByRID(warnMsg);
//        }else
//            ServerController.serverController.save(warnMsg);

        //判断数据是否异常/并存入数据库中
        Boolean aBoolean = TemHumSuperMe.judgeSuperMe(c);
        if (aBoolean!= null) {         //如果为null说明此ID在数据库中未注册
            c.setState(aBoolean);
            return c;
        }
        return null;
    }


    /*
     *   生成下发配置指令（安全线）
     * */
    public byte[] getConfigSend(String roomId, WarnConfigBean w) {
        int index = 2;
        //写入针头针尾
        byte[] bytes = setZhenTW(0xEF,0xED,new byte[27]);
        //写入采集卡ID
        byte[] wgIdByte = getIdByte(roomId);
        if (wgIdByte == null)
            return null;
        bytes[index++] = wgIdByte[0];
        bytes[index++] = wgIdByte[1];
        //写入上下限
        byte[] bytes1 = setWarnConfig(w);
        for (byte b : bytes1)
            bytes[index++] = b;
        //写入crc校验
        byte[] crc = getCRC();
        for (byte b : crc)
            bytes[index++] = b;
        return bytes;
    }

}
