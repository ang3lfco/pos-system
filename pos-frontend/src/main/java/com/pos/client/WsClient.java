package com.pos.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pos.client.dto.OrderDto;
import com.pos.config.AppConfig;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class WsClient{
    private static WsClient instance;
    private StompSession session;
    private final List<Consumer<OrderDto>> orderListeners = new ArrayList<>();

    private WsClient(){

    }

    public static WsClient getInstance(){
        if(instance == null) instance = new WsClient();
        return instance;
    }

    public void connect(){
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setObjectMapper(mapper);

        WebSocketStompClient stompClient = new WebSocketStompClient(new StandardWebSocketClient());
        stompClient.setMessageConverter(converter);

        String url = AppConfig.getWsUrl();
        stompClient.connectAsync(url, new StompSessionHandlerAdapter(){
            @Override
            public void afterConnected(StompSession s, StompHeaders headers){
                session = s;
                System.out.println("[WS] Conectado a " + url);
                subscribeOrders();
            }

            @Override
            public void handleTransportError(StompSession s, Throwable ex){
                System.err.println("[WS] Error de transporte: " + ex.getMessage());
            }
        });
    }

    private void subscribeOrders(){
        if(session == null) return;
        session.subscribe("/topic/orders", new StompFrameHandler(){
            @Override
            public Type getPayloadType(StompHeaders headers){
                return OrderDto.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload){
                OrderDto order = (OrderDto) payload;
                orderListeners.forEach(listener -> listener.accept(order));
            }
        });
    }

    public void onOrderEvent(Consumer<OrderDto> listener){
        orderListeners.add(listener);
    }

    public void disconnect(){
        if(session != null && session.isConnected()){
            session.disconnect();
        }
    }
}
