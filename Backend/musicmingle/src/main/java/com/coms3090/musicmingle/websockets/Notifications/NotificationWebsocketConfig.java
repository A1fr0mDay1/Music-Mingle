//package com.coms3090.musicmingle.websockets.Notifications;
//import jakarta.websocket.server.ServerContainer;
//import jakarta.websocket.server.ServerEndpoint;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.socket.server.standard.ServerEndpointExporter;
//import org.springframework.web.socket.server.standard.SpringConfigurator;
//
//@Configuration
//public class NotificationWebsocketConfig {
//    public NotificationWebsocketConfig(){}
//    @Bean
//    public ServerEndpointExporter serverEndpointExporter() throws InstantiationException {
//        ServerEndpointExporter see = new ServerEndpointExporter();
////        SpringConfigurator sc = new SpringConfigurator();
////        sc.getEndpointInstance(NotificationWebsocket.class);
//        see.setAnnotatedEndpointClasses(NotificationWebsocket.class);
//        return see;
//    }
//}
//
