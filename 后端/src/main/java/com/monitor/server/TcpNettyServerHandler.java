package com.monitor.server;

import com.google.gson.GsonBuilder;
import com.monitor.Response.WebSocketDataRespone;
import com.monitor.Response.WebSokcetHTResponse;
import com.monitor.controller.ServerController;
import com.monitor.pojo.ConsultMsgBean;
import com.monitor.utils.JieXiUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// 2. 核心业务 Handler
@Component
public class TcpNettyServerHandler extends SimpleChannelInboundHandler<ByteBuf> {


    // 用于管理所有已连接硬件的Channel，方便推送指令
    public static Map<String, Channel> channelMap = new ConcurrentHashMap<>();

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        // 新硬件连接成功
        System.out.println("硬件已连接: " + ctx.channel().remoteAddress());
        // 可以在这里生成或获取硬件ID，并存入channelMap（应该解析ID）
        String deviceId = "Device_001";
        channelMap.put(deviceId, ctx.channel());
        ByteBuf byteBuf = Unpooled.copiedBuffer(new JieXiUtil().getFeedBack(true));
        ctx.writeAndFlush(byteBuf);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) {
        ByteBuf buf = (ByteBuf) msg;
        //将数据存储到byte中
        byte[] byteMsg = new byte[buf.readableBytes()];
        int size = buf.readableBytes();
        for (int i = 0; i < size; i++)
            byteMsg[i] = buf.readByte();
//        解析协议
        ConsultMsgBean msg1 = new JieXiUtil().getMsg(byteMsg);
        if (msg1 == null) {       //反馈信息(解析错误）
            ctx.writeAndFlush(Unpooled.copiedBuffer(new JieXiUtil().getFeedBack(false)));
        } else {
//            System.out.println("msg1.toString() = " + msg1.toString());
            //发送给前端 respone -> json
            new WebSocketSessionManager().broadcast(new GsonBuilder().create().toJson(new WebSokcetHTResponse(msg1)));
            ctx.writeAndFlush(Unpooled.copiedBuffer(new JieXiUtil().getFeedBack(true,msg1.getRoomId())));
            //存入数据库中
            ServerController.serverController.save(msg1);
        }
//        // 可以回复传感器
//        ByteBuf byteBuf = Unpooled.copiedBuffer(new JieXiUtil().getFeedBack(true));
//        ctx.writeAndFlush(byteBuf);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        // 硬件断开连接
        System.out.println("硬件断开连接: " + ctx.channel().remoteAddress());
        // 从channelMap中移除
        channelMap.values().remove(ctx.channel());
    }

}
