package com.sh.sh.pos.system.stock.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.stock.model.StockTransferItem;

public interface StockTransferItemRepository extends JpaRepository<StockTransferItem,Long> {
    List<StockTransferItem> findByTransferId(Long transferId);
}
