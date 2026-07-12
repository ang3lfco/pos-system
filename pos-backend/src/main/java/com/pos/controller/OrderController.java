package com.pos.controller;

import com.pos.model.dto.request.CreateOrderRequest;
import com.pos.model.dto.response.OrderResponse;
import com.pos.model.enums.OrderStatus;
import com.pos.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController{
    private final OrderService orderService;

    /** POST /api/orders -> crear nueva orden */
    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request, @AuthenticationPrincipal UserDetails userDetails){
        OrderResponse response = orderService.createOrder(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** GET /api/orders/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> findById(@PathVariable Long id){
        return ResponseEntity.ok(orderService.findById(id));
    }

    /** GET /api/orders/active -> órdenes activas (OPEN, IN_PROGRESS, READY, DELIVERED) */
    @GetMapping("/active")
    public ResponseEntity<List<OrderResponse>> findActive(){
        return ResponseEntity.ok(orderService.findActiveOrders());
    }

    /** PATCH /api/orders/{id}/status?status=IN_PROGRESS */
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id, @RequestParam OrderStatus status){
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }
}