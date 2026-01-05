package org.com.pravin.orders.service;

import org.com.pravin.orders.dto.OrderCancelledEventDto;
import org.com.pravin.orders.dto.OrderCreatedEventDto;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventProducer {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrderCreated(OrderCreatedEventDto event) {
        kafkaTemplate.send("order-created-topic", event);
    }

    public void publishOrderCancelled(OrderCancelledEventDto event) {
        kafkaTemplate.send("order-cancelled-topic", event);
    }
}
