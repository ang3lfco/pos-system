package com.pos.service;

import com.pos.model.dto.request.CreateOrderRequest;
import com.pos.model.dto.response.OrderResponse;
import com.pos.model.enums.OrderStatus;
import java.util.List;

public interface OrderService{
    OrderResponse createOrder(CreateOrderRequest request, String username);
    OrderResponse findById(Long id);
    List<OrderResponse> findActiveOrders();
    OrderResponse updateStatus(Long id, OrderStatus newStatus);
}
