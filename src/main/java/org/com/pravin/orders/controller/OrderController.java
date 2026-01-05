package org.com.pravin.orders.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.com.pravin.orders.dto.CreateOrderRequestDto;
import org.com.pravin.orders.dto.OrderResponseDto;
import org.com.pravin.orders.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderservice;

    @PostMapping
    public ResponseEntity<List<OrderResponseDto>> createOrder(@Valid @RequestBody List<CreateOrderRequestDto> requests) {
        return ResponseEntity.ok(orderservice.createOrders(requests));
    }
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> getOrder(@PathVariable Long id){
        return ResponseEntity.ok(orderservice.getOrderById(id));
    }
    @GetMapping
    public ResponseEntity<Page<OrderResponseDto>> getAllOrders(@RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "10") int size,
                                                               @RequestParam(defaultValue = "createdAt") String sortBy,
                                                               @RequestParam(defaultValue = "desc") String direction){
        return ResponseEntity.ok(orderservice.getOptAllOrders(page, size, sortBy, direction));
    }
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateOrder(@Valid @RequestBody CreateOrderRequestDto request, @PathVariable Long id){
        Map<String,Object> response =  new HashMap<>();
        OrderResponseDto responseDto = orderservice.updateOrder(id, request);
        response.put("message", "Order updated successfully");
        response.put("order", responseDto);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteOrder(@PathVariable Long id){
        Map<String,Object> response =  new HashMap<>();
        OrderResponseDto responseDto = orderservice.deleteOrder(id);
        response.put("message", "Order Deleted successfully");
        response.put("order", responseDto);
        return ResponseEntity.ok(response);
    }
}
