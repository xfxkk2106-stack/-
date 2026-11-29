package com.monitor.server;

import io.netty.channel.Channel;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.util.concurrent.GlobalEventExecutor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;


/**
 * @Author: 曲兴康
 * @Date: 2026-03-03 15:57
 * @Description: 用于硬件数据推送至前端（非mq中间件)
 */

@Component
public class WebSocketSessionManager {
    //Websocket，温度，湿度数据信息
    // 也可以使用 ChannelGroup 广播
    private final static ChannelGroup allChannels = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);

    public void addSession(String clientId, Channel channel) {
        allChannels.add(channel);
    }

    public void removeSession(Channel channel) {
        allChannels.remove(channel);
    }

   //广播
    public void broadcast(String message) {
        allChannels.writeAndFlush(new TextWebSocketFrame(message));
    }

}
