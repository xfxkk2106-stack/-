package com.monitor.server;

import com.monitor.Iservice.*;
import com.monitor.pojo.*;
import com.monitor.utils.*;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.IOException;
import java.util.List;

//初始化
@Component
@Controller
public class ScanNettyServer implements CommandLineRunner {
    @Autowired
    IWarnConfigService iWarnConfigService;
    @Autowired
    IRoomService roomService;
    @Autowired
    IBaseDataConfigService iBaseDataConfigService;
    @Autowired
    IConsultMsgService iConsultMsgService;

    /*
    *   项目初始化信息
    * */
    @Override
    public void run(String... args) throws Exception {
        /*
            为不频繁调用数据库，将roomname以及roomid查询并存入
            如果不为null则存入（为防止关机后，再次开机）
         */
        System.out.println("scanNetty 初始化");
        List<RoomBean> list = roomService.list();
        for (RoomBean roomBean : list)      //将id和name绑定 （不能删）
            AlertNumUtil.getMap().put(roomBean.getRoomId().toLowerCase(), roomBean.getRoomName());          //toLowerCase 全部小写
        /*
        * 数据库配置初始化
        * */
        List<BaseDataConfigBean> baseDatas = iBaseDataConfigService.list();
        HuanCunUtil.setBaseDataConfigBean(baseDatas.size() > 0?baseDatas.get(0):new BaseDataConfigBean());
    }

    /*
    * spring注入玩bean后，会调用一次@PostConstruct注释
    * */
    @PostConstruct
    public void start() throws InterruptedException, IOException {
        // 1. 启动 WebSocket 服务器（端口 7565）
        startWebsokcet();

        // 2. 启动 TCP 传感器服务器（端口 9090）
        startTcpSensorServer();

        // 3. 启动 TCP 传感器服务器（端口 9091）        货位占用情况
//        startTcpSensorServer2();

        // 4.启动 WebSocket 传感器服务器（端口 7566）        货位占用情况
//        startWebsokcet2();
    }


    //处理连接请求线程组
    private final NioEventLoopGroup bossGruop = new NioEventLoopGroup(5);
    //处理读写业务线程组
    private final NioEventLoopGroup workGroup = new NioEventLoopGroup();



    /*
    * 连接初始化(websocket) 温湿度情况
    * */
    public void startWebsokcet() throws IOException, InterruptedException {
        //启动对象
        ServerBootstrap serverBootstrap = new ServerBootstrap();
        serverBootstrap.group(bossGruop, workGroup)
                //NioServerSocketChannel服务器的通道实现
                .channel(NioServerSocketChannel.class)
                //等待线程请求暂存队列长度
                .option(ChannelOption.SO_BACKLOG, 1024)
                //具体业务逻辑
                .childHandler(new ChannelInitializer<SocketChannel>(){
                      @Override
                      protected void initChannel(SocketChannel ch) throws Exception {
                          ChannelPipeline pipeline = ch.pipeline();
                          // HTTP 编解码器
                          pipeline.addLast(new HttpServerCodec());
                          // HTTP 消息聚合（用于处理 Upgrade 请求）
                          pipeline.addLast(new HttpObjectAggregator(65536));
                          // WebSocket 协议处理器，处理握手和帧类型转换，指定路径为 /ws
                          pipeline.addLast(new WebSocketServerProtocolHandler("/ws"));
                          // 自定义业务 Handler（必须放在最后）
                          pipeline.addLast(new WebsocketNettyServerHandler());
                      }
                  }).option(ChannelOption.SO_BACKLOG, 128)
                .childOption(ChannelOption.SO_KEEPALIVE, true);
        //阻塞式启动 port：7564
        ChannelFuture channelFuture = serverBootstrap.bind(7565).sync();
        System.out.println("WebSocket 服务器启动，端口 6575");
        channelFuture.channel().closeFuture().addListener(f -> System.out.println("WebSocket 服务器关闭"));
    }
    /*
    * 货位占用情况 websocket
    * */
    public void startWebsokcet2() throws IOException, InterruptedException {
        //启动对象
        ServerBootstrap serverBootstrap = new ServerBootstrap();
        serverBootstrap.group(bossGruop, workGroup)
                //NioServerSocketChannel服务器的通道实现
                .channel(NioServerSocketChannel.class)
                //等待线程请求暂存队列长度
                .option(ChannelOption.SO_BACKLOG, 1024)
                //具体业务逻辑
                .childHandler(new ChannelInitializer<SocketChannel>(){
                      @Override
                      protected void initChannel(SocketChannel ch) throws Exception {
                          ChannelPipeline pipeline = ch.pipeline();
                          // HTTP 编解码器
                          pipeline.addLast(new HttpServerCodec());
                          // HTTP 消息聚合（用于处理 Upgrade 请求）
                          pipeline.addLast(new HttpObjectAggregator(65536));
                          // WebSocket 协议处理器，处理握手和帧类型转换，指定路径为 /ws
                          pipeline.addLast(new WebSocketServerProtocolHandler("/ws-slots"));
                          // 自定义业务 Handler（必须放在最后）
                          pipeline.addLast(new WebsocketNetty2ServerHandler());
                      }
                  }).option(ChannelOption.SO_BACKLOG, 128)
                .childOption(ChannelOption.SO_KEEPALIVE, true);
        //阻塞式启动 port：7566
        ChannelFuture channelFuture = serverBootstrap.bind(7566).sync();
        System.out.println("货物占用情况WebSocket 服务器启动，端口 7566");
        channelFuture.channel().closeFuture().addListener(f -> System.out.println("货物占用情况 WebSocket 服务器关闭"));
    }

    /*
     * 连接初始化(温湿度传感器)
     * */
    private void startTcpSensorServer() throws InterruptedException {
        ServerBootstrap tcpBootstrap = new ServerBootstrap();
        tcpBootstrap.group(bossGruop, workGroup) // 共享线程池
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ChannelPipeline p = ch.pipeline();
                        // 添加 TCP 传感器所需的编解码器
//                        p.addLast(new LineBasedFrameDecoder(1024)); // 假设传感器数据以换行分隔
                        p.addLast(new TcpNettyServerHandler()); // 处理传感器数据
                    }
                })
                .option(ChannelOption.SO_BACKLOG, 128)
                .childOption(ChannelOption.SO_KEEPALIVE, true);
        ChannelFuture future = tcpBootstrap.bind(9090).sync();
        System.out.println("TCP 传感器服务器启动，端口 9090");
        future.channel().closeFuture().addListener(f -> System.out.println("TCP 服务器关闭"));
    }

    /*
     * 连接初始化(货位占用情况传感器)
     * */
    private void startTcpSensorServer2() throws InterruptedException {
        ServerBootstrap tcpBootstrap = new ServerBootstrap();
        tcpBootstrap.group(bossGruop, workGroup) // 共享线程池
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ChannelPipeline p = ch.pipeline();
                        // 添加 TCP 传感器所需的编解码器
                        p.addLast(new TcpNetty2ServerHandler()); // 处理传感器数据
                    }
                })
                .option(ChannelOption.SO_BACKLOG, 128)
                .childOption(ChannelOption.SO_KEEPALIVE, true);
        ChannelFuture future = tcpBootstrap.bind(9091).sync();
        System.out.println("货位占用情况传感器 传感器服务器启动，端口 9091");
        future.channel().closeFuture().addListener(f -> System.out.println("货位占用情况传感器 服务器关闭"));

    }

    /*
    * bean容器被销毁之前调用@PreDestroy
    * */
    @PreDestroy
    public void destroy() {
        bossGruop.shutdownGracefully();
        workGroup.shutdownGracefully();
    }

}
