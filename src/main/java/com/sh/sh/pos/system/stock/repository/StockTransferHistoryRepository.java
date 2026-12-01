package com.sh.sh.pos.system.stock.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.stock.model.StockTransferHistory;

public interface StockTransferHistoryRepository extends JpaRepository<StockTransferHistory, Long> {
    List<StockTransferHistory> findByTransferId(Long transferId);
}
