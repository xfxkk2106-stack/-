package com.monitor.server;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import org.springframework.stereotype.Component;

@Component
public class WebsocketNetty2ServerHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    static  ChannelHandlerContext ctx;

    /**
     * 处理用户事件，这里用来捕获握手完成事件
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof WebSocketServerProtocolHandler.HandshakeComplete) {
            // 握手成功，连接正式建立
            WebSocketServerProtocolHandler.HandshakeComplete handshakeComplete =
                    (WebSocketServerProtocolHandler.HandshakeComplete) evt;
            String requestUri = handshakeComplete.requestUri();
            System.out.println(("货物占用情况 WebSocket 握手成功，客户端：{}，请求URI：{}" + ":" + ctx.channel().remoteAddress() + ":" + requestUri));
            //加入Map中
            new WebSocketSessionManager().addSession(ctx.channel().remoteAddress()+"",ctx.channel());

            // 3. 可以向客户端发送一条欢迎消息
            ctx.channel().writeAndFlush(new TextWebSocketFrame("连接成功，欢迎！"));

        } else {
            super.userEventTriggered(ctx, evt);
        }
    }

    /*
     * 当有客户端发送数据时
     * */
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {
        System.out.println("前端："+msg.text());
        this.ctx = ctx;

    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) {
        System.out.println("断开");
        new WebSocketSessionManager().removeSession(ctx.channel());
    }

    public static ChannelHandlerContext get() {
        return ctx;
    }


}
