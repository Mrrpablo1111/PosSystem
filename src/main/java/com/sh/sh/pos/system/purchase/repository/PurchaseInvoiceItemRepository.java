package com.sh.sh.pos.system.purchase.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.purchase.model.PurchaseInvoiceItem;

public interface PurchaseInvoiceItemRepository extends JpaRepository<PurchaseInvoiceItem, Long> {}