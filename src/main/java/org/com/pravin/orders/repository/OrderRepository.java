package org.com.pravin.orders.repository;

import lombok.RequiredArgsConstructor;
import org.com.pravin.orders.entity.Order;
import org.com.pravin.orders.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>
{
    Page<Order> findAllByStatusNot(OrderStatus status, Pageable pageable);
}
