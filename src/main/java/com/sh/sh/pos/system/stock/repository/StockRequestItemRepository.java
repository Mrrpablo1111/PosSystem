package com.sh.sh.pos.system.stock.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.stock.model.StockRequestItem;

public interface StockRequestItemRepository extends JpaRepository<StockRequestItem, Long> {
    List<StockRequestItem> findByRequestId(Long requestId);
}
