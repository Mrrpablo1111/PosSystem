package com.sh.sh.pos.system.order.repository;

import java.time.LocalDateTime;
import java.util.List;


import com.sh.sh.pos.system.domain.OrderStatus;
import com.sh.sh.pos.system.domain.PaymentType;
import com.sh.sh.pos.system.order.dto.OrderSummaryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.order.model.Order;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long>{

	@Query(
			value = """
            SELECT new com.sh.sh.pos.system.order.dto.OrderSummaryDTO(
                o.id,
                o.receiptNumber,
                o.totalAmount,
                o.taxAmount,
                o.discountAmount,
                o.grandTotal,
                o.cashier.id,
                o.customer.id,
                o.paymentType,
                o.status,
                o.createdAt
            )
            FROM Order o
            WHERE o.branch.id = :branchId
              AND (:customerId IS NULL OR o.customer.id = :customerId)
              AND (:cashierId IS NULL OR o.cashier.id = :cashierId)
              AND (:paymentType IS NULL OR o.paymentType = :paymentType)
              AND (:status IS NULL OR o.status = :status)
              AND o.createdAt >= :from
              AND o.createdAt < :to
            ORDER BY o.createdAt DESC, o.id DESC
            """,
			countQuery = """
            SELECT COUNT(o)
            FROM Order o
            WHERE o.branch.id = :branchId
              AND (:customerId IS NULL OR o.customer.id = :customerId)
              AND (:cashierId IS NULL OR o.cashier.id = :cashierId)
              AND (:paymentType IS NULL OR o.paymentType = :paymentType)
              AND (:status IS NULL OR o.status = :status)
              AND o.createdAt >= :from
              AND o.createdAt < :to
            """
	)
	Page<OrderSummaryDTO> findOrderSummaries(
			@Param("branchId") Long branchId,
			@Param("customerId") Long customerId,
			@Param("cashierId") Long cashierId,
			@Param("paymentType") PaymentType paymentType,
			@Param("status") OrderStatus status,
			@Param("from") LocalDateTime from,
			@Param("to") LocalDateTime to,
			Pageable pageable
	);

	// Orders belonging to one cashier during one shift.
	@Query("""
        SELECT DISTINCT o
        FROM Order o
        LEFT JOIN FETCH o.items item
        LEFT JOIN FETCH item.product
        WHERE o.branch.id = :branchId
          AND o.cashier.id = :cashierId
          AND o.status = :status
          AND o.createdAt >= :from
          AND o.createdAt < :to
        ORDER BY o.createdAt DESC
        """)
	List<Order> findCompletedOrdersForShift(
			@Param("branchId") Long branchId,
			@Param("cashierId") Long cashierId,
			@Param("status") OrderStatus status,
			@Param("from") LocalDateTime from,
			@Param("to") LocalDateTime to
	);
}
