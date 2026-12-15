package com.sh.sh.pos.system.validator;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.sh.sh.pos.system.enums.GoodsReceiptStatus;
import com.sh.sh.pos.system.exception.UserException;


import com.sh.sh.pos.system.goodreceipt.model.GoodsReceipt;
import com.sh.sh.pos.system.purchase.model.PurchaseOrder;
import com.sh.sh.pos.system.purchase.model.PurchaseOrderItem;
import com.sh.sh.pos.system.goodreceipt.dto.GoodsReceiptItemCreateDTO;

@Component
public class GoodsReceiptValidator {

    /*
     * ADAPT these values to your actual PurchaseOrderStatus enum.
     */
    private static final Set<String> RECEIVABLE_PO_STATUSES = Set.of(
            "APPROVED",
            "SENT",
            "PARTIALLY_RECEIVED"
    );

    private static final Set<GoodsReceiptStatus> EDITABLE_STATUSES =
            Set.of(GoodsReceiptStatus.DRAFT);

    private static final Set<GoodsReceiptStatus> CANCELLABLE_STATUSES =
            Set.of(
                    GoodsReceiptStatus.DRAFT,
                    GoodsReceiptStatus.RECEIVING
            );

    // --------------------------------------------------
    // Purchase Order validation
    // --------------------------------------------------

    public void validatePurchaseOrderReceivable(PurchaseOrder po) {

        if (po == null) {
            throw new UserException("Purchase order is required.");
        }

        if (po.getStatus() == null) {
            throw new UserException("Purchase order status is missing.");
        }

        String status = po.getStatus().name();

        if (!RECEIVABLE_PO_STATUSES.contains(status)) {
            throw new UserException(
                    "Purchase order " + po.getPoNumber()
                            + " is " + status
                            + " and cannot receive goods."
            );
        }
    }

    public void validateSupplierMatches(
            PurchaseOrder po,
            Long supplierId
    ) {

        if (po == null || po.getSupplier() == null) {
            throw new UserException(
                    "Purchase order supplier is required."
            );
        }

        if (supplierId == null ||
                !Objects.equals(po.getSupplier().getId(), supplierId)) {

            throw new UserException(
                    "Supplier does not match the purchase order's supplier."
            );
        }
    }

    // --------------------------------------------------
    // Receipt item validation
    // --------------------------------------------------

    public void validateItems(
            PurchaseOrder po,
            List<GoodsReceiptItemCreateDTO> items
    ) {

        if (po == null) {
            throw new UserException("Purchase order is required.");
        }

        if (items == null || items.isEmpty()) {
            throw new UserException(
                    "Goods receipt must contain at least one item."
            );
        }

        if (po.getItems() == null || po.getItems().isEmpty()) {
            throw new UserException(
                    "Purchase order has no items."
            );
        }

        Map<Long, PurchaseOrderItem> poItems = new HashMap<>();

        for (PurchaseOrderItem poItem : po.getItems()) {

            if (poItem.getId() == null) {
                throw new UserException(
                        "Purchase order contains an item without an ID."
                );
            }

            if (poItems.put(poItem.getId(), poItem) != null) {
                throw new UserException(
                        "Purchase order contains duplicate item IDs."
                );
            }
        }

        Set<Long> seen = new HashSet<>();

        for (GoodsReceiptItemCreateDTO dto : items) {

            if (dto == null) {
                throw new UserException(
                        "Goods receipt item cannot be null."
                );
            }

            Long poItemId = dto.getPurchaseOrderItemId();

            if (poItemId == null) {
                throw new UserException(
                        "Purchase order item ID is required."
                );
            }

            PurchaseOrderItem poItem = poItems.get(poItemId);

            if (poItem == null) {
                throw new UserException(
                        "Item " + poItemId
                                + " does not belong to purchase order "
                                + po.getPoNumber() + "."
                );
            }

            if (!seen.add(poItemId)) {
                throw new UserException(
                        "Duplicate line for purchase order item "
                                + poItemId + "."
                );
            }

            validateQuantities(poItem, dto);
            validateBatchTracking(dto);
        }
    }

    // --------------------------------------------------
    // Quantity validation
    // --------------------------------------------------

    private void validateQuantities(
            PurchaseOrderItem poItem,
            GoodsReceiptItemCreateDTO dto
    ) {

        int received = nz(dto.getReceivedQuantity());
        int accepted = nz(dto.getAcceptedQuantity());
        int damaged = nz(dto.getDamagedQuantity());
        int rejected = nz(dto.getRejectedQuantity());

        String product = productLabel(poItem);

        if (received <= 0) {
            throw new UserException(
                    "Received quantity for " + product
                            + " must be greater than zero."
            );
        }

        if (accepted < 0 || damaged < 0 || rejected < 0) {
            throw new UserException(
                    "Quantities for " + product
                            + " cannot be negative."
            );
        }

        /*
         * Only ACCEPTED quantity fulfills the purchase order.
         * Damaged and rejected quantities do not fulfill it.
         */
        int remaining = nz(poItem.getRemainingQuantity());

        if (accepted > remaining) {
            throw new UserException(
                    "Cannot accept " + accepted + " of " + product
                            + ". Only " + remaining
                            + " remaining on the purchase order."
            );
        }

        long total = (long) accepted + damaged + rejected;

        if (total != received) {
            throw new UserException(
                    "For " + product
                            + ": accepted (" + accepted + ") + damaged ("
                            + damaged + ") + rejected (" + rejected
                            + ") must equal received (" + received + ")."
            );
        }
    }

    // --------------------------------------------------
    // Batch and expiry validation
    // --------------------------------------------------

    private void validateBatchTracking(
            GoodsReceiptItemCreateDTO dto
    ) {

        boolean hasDates =
                dto.getExpiryDate() != null ||
                        dto.getManufactureDate() != null;

        if (hasDates && isBlank(dto.getBatchNumber())) {
            throw new UserException(
                    "Batch number is required when an expiry "
                            + "or manufacture date is provided."
            );
        }

        if (dto.getExpiryDate() != null &&
                dto.getExpiryDate().isBefore(LocalDate.now())) {

            throw new UserException(
                    "Cannot receive expired stock. Expiry date: "
                            + dto.getExpiryDate()
            );
        }

        if (dto.getManufactureDate() != null &&
                dto.getManufactureDate().isAfter(LocalDate.now())) {

            throw new UserException(
                    "Manufacture date cannot be in the future."
            );
        }

        if (dto.getExpiryDate() != null &&
                dto.getManufactureDate() != null &&
                dto.getManufactureDate().isAfter(dto.getExpiryDate())) {

            throw new UserException(
                    "Manufacture date cannot be after expiry date."
            );
        }
    }

    // --------------------------------------------------
    // Goods Receipt status validation
    // --------------------------------------------------

    public void validateEditable(GoodsReceipt grn) {

        validateReceiptExists(grn);

        if (!EDITABLE_STATUSES.contains(grn.getStatus())) {
            throw new UserException(
                    "Goods receipt " + grn.getGrnNumber()
                            + " is " + grn.getStatus()
                            + " and can no longer be modified. "
                            + "Only DRAFT receipts are editable."
            );
        }
    }

    public void validateCanStartReceiving(GoodsReceipt grn) {

        validateReceiptExists(grn);

        if (grn.getStatus() != GoodsReceiptStatus.DRAFT) {
            throw new UserException(
                    "Only DRAFT receipts can move to RECEIVING. "
                            + grn.getGrnNumber()
                            + " is " + grn.getStatus() + "."
            );
        }
    }

    public void validateCanComplete(GoodsReceipt grn) {

        validateReceiptExists(grn);

        /*
         * Only RECEIVING can be completed.
         */
        if (grn.getStatus() != GoodsReceiptStatus.RECEIVING) {
            throw new UserException(
                    "Only RECEIVING receipts can be completed. "
                            + grn.getGrnNumber()
                            + " is " + grn.getStatus() + "."
            );
        }
    }

    public void validateCanCancel(GoodsReceipt grn) {

        validateReceiptExists(grn);

        if (!CANCELLABLE_STATUSES.contains(grn.getStatus())) {
            throw new UserException(
                    "Goods receipt " + grn.getGrnNumber()
                            + " is " + grn.getStatus()
                            + " and cannot be cancelled. "
                            + "Completed receipts must be reversed with a return."
            );
        }
    }

    // --------------------------------------------------
    // Completion-time PO quantity validation
    // --------------------------------------------------

    public void validateRemainingAtCompletion(GoodsReceipt grn) {

        validateReceiptExists(grn);

        if (grn.getItems() == null || grn.getItems().isEmpty()) {
            throw new UserException(
                    "Goods receipt must contain at least one item."
            );
        }

        for (var item : grn.getItems()) {

            PurchaseOrderItem poItem = item.getPurchaseOrderItem();

            if (poItem == null) {
                throw new UserException(
                        "Goods receipt item has no purchase order item."
                );
            }

            /*
             * Accepted quantity, not physical received quantity,
             * is what fulfills the PO.
             */
            int accepted = nz(item.getAcceptedQuantity());
            int remaining = nz(poItem.getRemainingQuantity());

            if (accepted > remaining) {
                throw new UserException(
                        "Cannot complete " + grn.getGrnNumber()
                                + ": line for " + productLabel(poItem)
                                + " accepts " + accepted
                                + " but only " + remaining
                                + " remain on the purchase order. "
                                + "Another receipt may have been completed first."
                );
            }
        }
    }

    // --------------------------------------------------
    // Helpers
    // --------------------------------------------------

    private void validateReceiptExists(GoodsReceipt grn) {

        if (grn == null) {
            throw new UserException(
                    "Goods receipt not found."
            );
        }

        if (grn.getStatus() == null) {
            throw new UserException(
                    "Goods receipt status is missing."
            );
        }
    }

    private String productLabel(PurchaseOrderItem poItem) {

        if (poItem == null) {
            return "Unknown product";
        }

        if (poItem.getProduct() != null &&
                poItem.getProduct().getName() != null) {

            return poItem.getProduct().getName();
        }

        return "PO item #" + poItem.getId();
    }

    private static int nz(Integer value) {
        return value == null ? 0 : value;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}