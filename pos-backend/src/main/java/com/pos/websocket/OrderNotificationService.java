package com.pos.websocket;

import com.pos.model.dto.response.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
* este es el servicio que se encarga de enviar las notificaciones en tiempo real
* a todos los clientes swing suscritos a los topics de websocket
*
* topics:
*   /topic/orders → nueva orden o cambio de estado
*/
@Service
@RequiredArgsConstructor
public class OrderNotificationService{
    private final SimpMessagingTemplate messagingTemplate;

    public void notifyOrderCreated(OrderResponse order){
        messagingTemplate.convertAndSend("/topic/orders", order);
    }

    public void notifyOrderUpdated(OrderResponse order){
        messagingTemplate.convertAndSend("/topic/orders", order);
    }
}
