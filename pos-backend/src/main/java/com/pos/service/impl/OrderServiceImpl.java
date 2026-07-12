package com.pos.service.impl;

import com.pos.exception.ResourceNotFoundException;
import com.pos.model.dto.request.CreateOrderRequest;
import com.pos.model.dto.response.OrderResponse;
import com.pos.model.entity.*;
import com.pos.model.enums.OrderStatus;
import com.pos.repository.*;
import com.pos.service.OrderService;
import com.pos.websocket.OrderNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService{
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final TablePosRepository tablePosRepository;
    private final OrderNotificationService notificationService;

    @Override
    public OrderResponse createOrder(CreateOrderRequest request, String username){
        User user = userRepository.findByUsername(username).orElseThrow(() -> 
            new ResourceNotFoundException("Usuario no encontrado: " + username)
        );

        Order order = Order.builder()
            .orderNumber(generateOrderNumber())
            .status(OrderStatus.OPEN)
            .user(user)
            .notes(request.getNotes())
            .build();

        if(request.getTableId() != null){
            TablePos table = tablePosRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Mesa no encontrada"));
            order.setTable(table);
        }

        BigDecimal subtotal = BigDecimal.ZERO;

        for(CreateOrderRequest.OrderItemRequest itemReq : request.getItems()){
            Product product = productRepository.findById(itemReq.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + itemReq.getProductId()));

            BigDecimal itemSubtotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));

            OrderItem item = OrderItem.builder()
                .order(order)
                .product(product)
                .quantity(itemReq.getQuantity())
                .unitPrice(product.getPrice())
                .subtotal(itemSubtotal)
                .notes(itemReq.getNotes())
                .build();

            order.getItems().add(item);
            subtotal = subtotal.add(itemSubtotal);
        }

        // hay que obtener tasa de IVA desde business_config
        BigDecimal taxRate = new BigDecimal("0.16");
        BigDecimal tax = subtotal.multiply(taxRate);

        order.setSubtotal(subtotal);
        order.setTax(tax);
        order.setTotal(subtotal.add(tax));

        Order saved = orderRepository.save(order);
        OrderResponse response = toResponse(saved);

        notificationService.notifyOrderCreated(response);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse findById(Long id){
        return orderRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> findActiveOrders(){
            List<OrderStatus> activeStatuses = List.of(
                OrderStatus.OPEN, OrderStatus.IN_PROGRESS, OrderStatus.READY, OrderStatus.DELIVERED
            );
            return orderRepository.findByStatusInOrderByCreatedAtDesc(activeStatuses)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public OrderResponse updateStatus(Long id, OrderStatus newStatus){
            Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + id));
            order.setStatus(newStatus);
            Order saved = orderRepository.save(order);
            OrderResponse response = toResponse(saved);

            notificationService.notifyOrderUpdated(response);
            return response;
    }


    // metodos auxiliares
    private String generateOrderNumber(){
        String ts = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
        return "ORD-" + ts + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private OrderResponse toResponse(Order o){
        List<OrderResponse.OrderItemResponse> items = o.getItems().stream().map(i ->
                OrderResponse.OrderItemResponse.builder()
                    .id(i.getId())
                    .productId(i.getProduct().getId())
                    .productName(i.getProduct().getName())
                    .quantity(i.getQuantity())
                    .unitPrice(i.getUnitPrice())
                    .subtotal(i.getSubtotal())
                    .notes(i.getNotes())
                    .build()
        ).toList();

        return OrderResponse.builder()
            .id(o.getId())
            .orderNumber(o.getOrderNumber())
            .status(o.getStatus())
            .tableId(o.getTable() != null ? o.getTable().getId() : null)
            .tableLabel(o.getTable() != null ? o.getTable().getLabel() : null)
            .userId(o.getUser().getId())
            .userFullName(o.getUser().getFullName())
            .subtotal(o.getSubtotal())
            .tax(o.getTax())
            .total(o.getTotal())
            .notes(o.getNotes())
            .items(items)
            .createdAt(o.getCreatedAt())
            .updatedAt(o.getUpdatedAt())
            .build();
    }
}