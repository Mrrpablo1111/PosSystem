package com.sh.sh.pos.system.order.controller;

import java.time.LocalDateTime;
import java.util.List;

import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.order.dto.OrderSummaryDTO;
import com.sh.sh.pos.system.order.dto.request.OrderCreateRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sh.sh.pos.system.domain.OrderStatus;
import com.sh.sh.pos.system.domain.PaymentType;
import com.sh.sh.pos.system.order.dto.OrderDTO;
import com.sh.sh.pos.system.order.service.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Validated
public class OrderController {

    private final OrderService orderService;

    /**
     * Create a new order.
     * Cashier and branch are resolved from the authenticated user.
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_CASHIER')")
    public ResponseEntity<OrderDTO> createOrder(
            @Valid @RequestBody OrderCreateRequest request) {

        OrderDTO createdOrder = orderService.createOrder(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdOrder);
    }

    /**
     * Get one order with its items.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_CASHIER', 'ROLE_BRANCH_MANAGER', 'ROLE_STORE_MANAGER', 'ROLE_STORE_ADMIN')")
    public ResponseEntity<OrderDTO> getOrderById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                orderService.getOrderById(id)
        );
    }

    /**
     * Get branch order history using pagination.
     * <p>
     * Date range is required to encourage bounded history queries.
     */
    @GetMapping("/branch/{branchId}")
    @PreAuthorize("hasAnyAuthority('ROLE_CASHIER', 'ROLE_BRANCH_MANAGER', 'ROLE_STORE_MANAGER', 'ROLE_STORE_ADMIN')")
    public ResponseEntity<Page<OrderSummaryDTO>> getOrdersByBranch(
            @PathVariable @Positive Long branchId,

            @RequestParam(required = false) Long customerId,

            @RequestParam(required = false) Long cashierId,

            @RequestParam(required = false) PaymentType paymentType,

            @RequestParam(required = false) OrderStatus status,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to,

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "20")
            @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.unsorted()
        );

        Page<OrderSummaryDTO> orders = orderService.getOrdersByBranch(
                branchId,
                customerId,
                cashierId,
                paymentType,
                status,
                from,
                to,
                pageable
        );

        return ResponseEntity.ok(orders);
    }

    /**
     * Delete an order only when the service's deletion rules allow it.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_STORE_MANAGER', 'ROLE_STORE_ADMIN')")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable @Positive Long id) {

        orderService.deleteOrder(id);

        return ResponseEntity.noContent().build();
    }
}
