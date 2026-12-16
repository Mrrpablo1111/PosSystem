package com.sh.sh.pos.system.purchase.service;

import java.util.List;

import com.sh.sh.pos.system.purchase.dto.PurchaseOrderDTO;
import com.sh.sh.pos.system.purchase.dto.CreatePurchaseOrderRequest;
import com.sh.sh.pos.system.goodreceipt.dto.ReceiveGoodsRequestDTO;
import com.sh.sh.pos.system.purchase.dto.UpdateTrackingRequestDTO;

public interface PurchaseOrderService {

    List<PurchaseOrderDTO> getAllByStore(Long storeId);

    PurchaseOrderDTO getById(Long id);

    // ── Write ─────────────────────────────────────────────────────────────

    PurchaseOrderDTO create(CreatePurchaseOrderRequest req);

    PurchaseOrderDTO approve(Long id);

    PurchaseOrderDTO cancel(Long id);

    // ── Receive goods ─────────────────────────────────────────────────────

    PurchaseOrderDTO receiveGoods(ReceiveGoodsRequestDTO req);

    // ── Email ─────────────────────────────────────────────────────────────

    PurchaseOrderDTO sendToSupplier(Long id);

    PurchaseOrderDTO submitForApproval(Long id);

    void resendToSupplier(Long id);

    // ── Tracking ──────────────────────────────────────────────────────────

    PurchaseOrderDTO updateTracking(Long id, UpdateTrackingRequestDTO req);

    List<PurchaseOrderDTO> getAll();
}
