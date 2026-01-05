package org.com.pravin.orders.service;

import jakarta.transaction.Transactional;
import lombok.*;
import org.com.pravin.orders.client.InventoryClient;
import org.com.pravin.orders.dto.CreateOrderRequestDto;
import org.com.pravin.orders.dto.OrderCancelledEventDto;
import org.com.pravin.orders.dto.OrderCreatedEventDto;
import org.com.pravin.orders.dto.OrderResponseDto;
import org.com.pravin.orders.entity.Order;
import org.com.pravin.orders.entity.OrderStatus;
import org.com.pravin.orders.exception.OrderNotFoundException;
import org.com.pravin.orders.exception.BadRequestException;
import org.com.pravin.orders.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    private final InventoryClient inventoryClient;
    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    public OrderService(OrderRepository orderRepository, InventoryClient inventoryClient, OrderEventProducer orderEventProducer) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
        this.orderEventProducer = orderEventProducer;
    }

    @Transactional
    public List<OrderResponseDto> createOrders(List<CreateOrderRequestDto> requests) {
        try {
            // 1️⃣ Reserve stock first
            for (CreateOrderRequestDto request : requests) {
                System.out.println("Reserving stock for: " + request.getProductName() + ", qty: " + request.getQuantity());
                inventoryClient.reserveStock(request.getProductName(), request.getQuantity());
            }

            List<Order> orders = requests.stream()
                    .map(request -> {
                        System.out.println("Creating order entity for: " + request.getProductName());
                        return Order.builder()
                                .productName(request.getProductName())
                                .quantity(request.getQuantity())
                                .price(request.getPrice())
                                .status(OrderStatus.CREATED)
                                .createdAt(LocalDateTime.now())
                                .build();
                    })
                    .toList();

            System.out.println("Saving orders to DB...");
            List<Order> savedOrders = orderRepository.saveAll(orders);
            System.out.println("Saved orders: " + savedOrders.size());

            for (Order savedOrder : savedOrders) {
                System.out.println("Publishing event for order id: " + savedOrder.getId());
                orderEventProducer.publishOrderCreated(
                        new OrderCreatedEventDto(
                                savedOrder.getId(),
                                savedOrder.getProductName(),
                                savedOrder.getQuantity()
                        )
                );
            }

            return savedOrders.stream()
                    .map(this::mapToResponse)
                    .toList();
        } catch (Exception ex) {
            ex.printStackTrace(); // This will print to console/log
            throw ex; // rethrow so Spring handles it
        }
    }


    //    public List<OrderResponseDto> getAllOrders(){
//        return orderRepository.findAllByStatusNot(OrderStatus.DELETED)
//                .stream()
//                .map(this::mapToResponse)
//                .toList();
//    }
    public Page<OrderResponseDto> getOptAllOrders(int page,int size,String sortBy,String direction){
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return orderRepository
                .findAllByStatusNot(OrderStatus.DELETED, pageable)
                .map(this::mapToResponse);
    }
    public OrderResponseDto getOrderById(Long id){

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        return mapToResponse(order);
    }

    @Transactional
    public OrderResponseDto updateOrder(Long id,CreateOrderRequestDto request){

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        order.setProductName(request.getProductName());
        order.setQuantity(request.getQuantity());
        order.setPrice(request.getPrice());
        order.setStatus(OrderStatus.UPDATED);
        order.setUpdatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        return mapToResponse(savedOrder);
    }
    @Transactional
    public OrderResponseDto deleteOrder(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        if (order.getStatus() == OrderStatus.DELETED) {
            throw new BadRequestException("Order already deleted");
        }

        // 1️⃣ Release stock first
        inventoryClient.releaseStock(
                order.getProductName(),
                order.getQuantity()
        );

        // 2️⃣ Mark order as deleted
        order.setStatus(OrderStatus.DELETED);
        order.setUpdatedAt(LocalDateTime.now());

        Order result = orderRepository.save(order);

        orderEventProducer.publishOrderCancelled(
                new OrderCancelledEventDto(
                        order.getId(),
                        order.getProductName(),
                        order.getQuantity()
                )
        );
        return mapToResponse(result);
    }
    private OrderResponseDto mapToResponse(Order order) {
        return OrderResponseDto.builder()
                .id(order.getId())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .price(order.getPrice())
                .status(order.getStatus().name())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

}
