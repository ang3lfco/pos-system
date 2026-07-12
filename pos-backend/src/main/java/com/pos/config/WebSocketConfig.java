package com.pos.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer{
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry){
        // prefijo para que el servidor envie mensajes a los clientes
        registry.enableSimpleBroker("/topic");
        // prefijo para mensajes del cliente al servidor (si se necesitan)
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry){
        // endpoint de conexion websocket
        // cliente: ws://SERVER_IP:8080/ws
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*");
        // en produccion: solo limitar a IPs de la red local
    }
}