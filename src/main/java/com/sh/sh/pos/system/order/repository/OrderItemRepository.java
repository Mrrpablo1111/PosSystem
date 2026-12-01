package com.sh.sh.pos.system.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.order.model.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long >{

}
