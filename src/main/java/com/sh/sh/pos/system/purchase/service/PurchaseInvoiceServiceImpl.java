
package com.sh.sh.pos.system.purchase.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import com.sh.sh.pos.system.common.util.DocumentNumberGenerator;
import com.sh.sh.pos.system.domain.PurchaseOrderStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.PaymentStatus;
import com.sh.sh.pos.system.domain.PurchaseInvoiceStatus;
import com.sh.sh.pos.system.enums.GoodsReceiptStatus;
import com.sh.sh.pos.system.goodreceipt.model.GoodsReceiptItem;
import com.sh.sh.pos.system.goodreceipt.repository.GoodsReceiptItemRepository;
import com.sh.sh.pos.system.purchase.dto.PurchaseInvoiceCreateRequest;
import com.sh.sh.pos.system.purchase.dto.PurchaseInvoiceDTO;
import com.sh.sh.pos.system.purchase.dto.PurchaseInvoiceItemCreateRequest;
import com.sh.sh.pos.system.purchase.mapper.PurchaseInvoiceMapper;
import com.sh.sh.pos.system.purchase.model.PurchaseInvoice;
import com.sh.sh.pos.system.purchase.model.PurchaseInvoiceItem;
import com.sh.sh.pos.system.purchase.model.PurchaseOrder;
import com.sh.sh.pos.system.purchase.model.PurchaseOrderItem;
import com.sh.sh.pos.system.purchase.repository.PurchaseInvoiceItemRepository;
import com.sh.sh.pos.system.purchase.repository.PurchaseInvoiceRepository;
import com.sh.sh.pos.system.purchase.repository.PurchaseOrderItemRepository;
import com.sh.sh.pos.system.purchase.repository.PurchaseOrderRepository;
import com.sh.sh.pos.system.security.util.SecurityUtil;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PurchaseInvoiceServiceImpl implements PurchaseInvoiceService {

    private final PurchaseInvoiceRepository invoiceRepository;
    private final PurchaseInvoiceItemRepository invoiceItemRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final GoodsReceiptItemRepository goodsReceiptItemRepository;
    private final PurchaseInvoiceMapper invoiceMapper;
    private final SecurityUtil securityUtil;
    private final DocumentNumberGenerator documentNumberGenerator;

    // =========================================================
    // CREATE
    // =========================================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PurchaseInvoiceDTO create(PurchaseInvoiceCreateRequest request) {

        validateCreateRequest(request);

        Long storeId = getCurrentStoreId();

        /*
         * Load the PO only when it belongs to the current store.
         */
        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findByIdAndStoreIdForUpdate(
                        request.getPurchaseOrderId(),
                        storeId
                )
                .orElseThrow(() ->
                        new EntityNotFoundException("Purchase order not found.")
                );


        /*
         * Supplier, branch and store are derived from the PO.
         * Never trust these values from the client.
         */
        if (purchaseOrder.getSupplier() == null
                || purchaseOrder.getBranch() == null
                || purchaseOrder.getBranch().getStore() == null) {
            throw new IllegalStateException(
                    "Purchase order has incomplete supplier or branch information."
            );
        }

        validatePurchaseOrderForInvoicing(purchaseOrder);
        PurchaseInvoice invoice = new PurchaseInvoice();

        invoice.setInvoiceNumber(generateInvoiceNumber(storeId));
        invoice.setPurchaseOrder(purchaseOrder);
        invoice.setStore(purchaseOrder.getBranch().getStore());
        invoice.setSupplier(purchaseOrder.getSupplier());
        invoice.setBranch(purchaseOrder.getBranch());

        invoice.setSupplierInvoiceNo(request.getSupplierInvoiceNo().trim());
        invoice.setInvoiceDate(request.getInvoiceDate());
        invoice.setDueDate(request.getDueDate());
        invoice.setNote(request.getNote());

        invoice.setStatus(PurchaseInvoiceStatus.DRAFT);
        invoice.setPaymentStatus(PaymentStatus.UNPAID);
        invoice.setPaidAmount(BigDecimal.ZERO);

        invoice.setDiscount(orZero(request.getDiscount()));
        invoice.setTax(orZero(request.getTax()));
        invoice.setShippingCost(orZero(request.getShippingCost()));

        /*
         * Lock PO items in ascending order to reduce deadlock risk.
         */
        List<PurchaseInvoiceItemCreateRequest> requestedItems =
                new ArrayList<>(request.getItems());

        requestedItems.sort(
                java.util.Comparator.comparing(
                        PurchaseInvoiceItemCreateRequest::getPurchaseOrderItemId
                )
        );


        Set<Long> usedGoodsReceiptItemIds = new HashSet<>();
        List<PurchaseInvoiceItem> invoiceItems = new ArrayList<>();

        for (PurchaseInvoiceItemCreateRequest itemRequest : requestedItems) {

            if (!usedGoodsReceiptItemIds.add(
                    itemRequest.getGoodsReceiptItemId())) {
                throw new IllegalArgumentException(
                        "A goods receipt item cannot appear more than once in an invoice."
                );
            }

            PurchaseInvoiceItem invoiceItem =
                    buildInvoiceItem(
                            itemRequest,
                            purchaseOrder,
                            invoice
                    );

            invoiceItems.add(invoiceItem);
        }

        invoice.setItems(invoiceItems);

        BigDecimal subtotal = calculateSubtotal(invoiceItems);

        invoice.setSubtotal(subtotal);
        invoice.setTotalAmount(calculateTotal(invoice));
        invoice.setBalanceAmount(invoice.getTotalAmount());

        validateInvoiceAmounts(invoice);

        /*
         * Validate quantities before saving.
         * The current invoice is not yet included in the SUM query.
         */
        validateInvoiceReceiptQuantities(invoice, false);

        PurchaseInvoice savedInvoice = invoiceRepository.save(invoice);

        log.info(
                "Purchase invoice created. invoiceId={}, invoiceNumber={}, storeId={}",
                savedInvoice.getId(),
                savedInvoice.getInvoiceNumber(),
                storeId
        );

        return invoiceMapper.toDTO(savedInvoice);
    }

    // =========================================================
    // READ
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public PurchaseInvoiceDTO getById(Long id) {

        PurchaseInvoice invoice = findInvoiceWithItemForCurrentStore(id);

        return invoiceMapper.toDTO(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseInvoiceDTO> getAll() {

        Long storeId = getCurrentStoreId();

        return invoiceRepository
                .findAllByStoreIdOrderByCreatedAtDesc(storeId)
                .stream()
                .map(invoiceMapper::toDTO)
                .toList();
    }

    // =========================================================
    // APPROVE
    // =========================================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PurchaseInvoiceDTO approve(Long id) {

        PurchaseInvoice invoice = findInvoiceForCurrentStore(id);

        if (invoice.getStatus() != PurchaseInvoiceStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only DRAFT invoices can be approved."
            );
        }

        validateInvoiceHasItems(invoice);
        validateInvoiceAmounts(invoice);

        /*
         * Revalidate quantities because another invoice may have
         * been created after this invoice was drafted.
         *
         * The SUM includes this invoice because it has already
         * been saved.
         */
        validateInvoiceReceiptQuantities(invoice, true);

        invoice.setStatus(PurchaseInvoiceStatus.APPROVED);

        PurchaseInvoice savedInvoice = invoiceRepository.save(invoice);

        log.info(
                "Purchase invoice approved. invoiceId={}, storeId={}",
                id,
                getCurrentStoreId()
        );

        return invoiceMapper.toDTO(savedInvoice);
    }

    // =========================================================
    // POST
    // =========================================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PurchaseInvoiceDTO post(Long id) {

        PurchaseInvoice invoice = findInvoiceForCurrentStore(id);

        if (invoice.getStatus() != PurchaseInvoiceStatus.APPROVED) {
            throw new IllegalStateException(
                    "Only APPROVED invoices can be posted."
            );
        }

        validateInvoiceHasItems(invoice);
        validateInvoiceAmounts(invoice);
        validateInvoiceReceiptQuantities(invoice, true);

        /*
         * Posting recognizes the supplier payable.
         *
         * IMPORTANT:
         * Do not create ProductBatch records.
         * Do not create StockMovement records.
         * Do not update inventory quantities.
         *
         * GoodsReceiptService already handles inventory.
         */

        invoice.setStatus(PurchaseInvoiceStatus.POSTED);

        PurchaseInvoice savedInvoice = invoiceRepository.save(invoice);

        log.info(
                "Purchase invoice posted. invoiceId={}, invoiceNumber={}, total={}",
                savedInvoice.getId(),
                savedInvoice.getInvoiceNumber(),
                savedInvoice.getTotalAmount()
        );

        return invoiceMapper.toDTO(savedInvoice);
    }

    // =========================================================
    // CANCEL
    // =========================================================

    @Override
    @Transactional
    public PurchaseInvoiceDTO cancel(Long id) {

        PurchaseInvoice invoice = findInvoiceForCurrentStore(id);

        if (invoice.getStatus() != PurchaseInvoiceStatus.DRAFT
                && invoice.getStatus() != PurchaseInvoiceStatus.APPROVED) {
            throw new IllegalStateException(
                    "Only DRAFT or APPROVED invoices can be cancelled. "
                            + "Posted invoices require a credit note or reversal."
            );
        }

        invoice.setStatus(PurchaseInvoiceStatus.CANCELLED);

        PurchaseInvoice savedInvoice = invoiceRepository.save(invoice);

        log.info(
                "Purchase invoice cancelled. invoiceId={}, storeId={}",
                id,
                getCurrentStoreId()
        );

        return invoiceMapper.toDTO(savedInvoice);
    }

    // =========================================================
    // BUILD INVOICE ITEM
    // =========================================================

    private PurchaseInvoiceItem buildInvoiceItem(
            PurchaseInvoiceItemCreateRequest request,
            PurchaseOrder purchaseOrder,
            PurchaseInvoice invoice) {

        /*
         * Lock the PO item before checking invoiceable quantity.
         */
        PurchaseOrderItem poItem = purchaseOrderItemRepository
                .findByIdAndPurchaseOrderIdForUpdate(
                        request.getPurchaseOrderItemId(),
                        purchaseOrder.getId()
                )
                .orElseThrow(() -> new EntityNotFoundException(
                        "Purchase order item not found: "
                                + request.getPurchaseOrderItemId()
                ));

        GoodsReceiptItem receiptItem = goodsReceiptItemRepository
                .findByIdForUpdate(request.getGoodsReceiptItemId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Goods receipt item not found: "
                                + request.getGoodsReceiptItemId()
                ));

        validateReceiptMatchesPurchaseOrder(
                receiptItem,
                poItem,
                purchaseOrder
        );

        validateProductMatches(poItem, receiptItem);

        if (request.getQuantity() == null  || request.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Invoice item quantity must be greater than zero."
            );
        }

        int acceptedQuantity = nz(receiptItem.getAcceptedQuantity());
        int requestedQuantity = request.getQuantity();

        if (acceptedQuantity <= 0) {
            throw new IllegalStateException(
                    "This goods receipt item has no accepted quantity."
            );
        }

        /*
         * For a new invoice, the current request is not yet in the database.
         */
        Long alreadyInvoiced =
                invoiceItemRepository.sumInvoicedQuantityByGoodsReceiptItem(
                        receiptItem.getId(),
                        PurchaseInvoiceStatus.CANCELLED
                );

        long availableQuantity =
                acceptedQuantity - (alreadyInvoiced != null ? alreadyInvoiced : 0L);

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Invoice item quantity must be greater than zero."
            );
        }

        if (requestedQuantity > availableQuantity) {
            throw new IllegalArgumentException(
                    "Invoice quantity exceeds the available accepted quantity. "
                            + "GR item ID: " + receiptItem.getId()
                            + ", accepted: " + acceptedQuantity
                            + ", already invoiced: " + alreadyInvoiced
                            + ", requested: " + requestedQuantity
            );
        }

        BigDecimal unitCost = poItem.getUnitCost();

        if (unitCost == null || unitCost.signum() < 0) {
            throw new IllegalStateException(
                    "Purchase order item has an invalid unit cost."
            );
        }

        /*
         * Check the receipt's unit cost against the agreed PO cost.
         */
        if (receiptItem.getUnitCost() != null
                && receiptItem.getUnitCost().compareTo(unitCost) != 0) {
            throw new IllegalStateException(
                    "Goods receipt unit cost does not match purchase order unit cost."
            );
        }

        BigDecimal totalCost = unitCost.multiply(
                BigDecimal.valueOf(requestedQuantity)
        );

        return PurchaseInvoiceItem.builder()
                .purchaseInvoice(invoice)
                .purchaseOrderItem(poItem)
                .goodsReceiptItem(receiptItem)
                .product(poItem.getProduct())
                .variant(poItem.getVariant())
                .quantity(requestedQuantity)
                .unitCost(unitCost)
                .totalCost(totalCost)
                .batchNo(receiptItem.getBatchNumber())
                .expiryDate(receiptItem.getExpiryDate())
                .build();
    }

    // =========================================================
    // VALIDATION
    // =========================================================

    private void validateCreateRequest(PurchaseInvoiceCreateRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Purchase invoice request is required."
            );
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "Purchase invoice must contain at least one item."
            );
        }
        if (request.getSupplierInvoiceNo() == null
                || request.getSupplierInvoiceNo().isBlank()) {

            throw new IllegalArgumentException(
                    "Supplier invoice number is required."
            );
        }


        if (request.getInvoiceDate() == null) {
            throw new IllegalArgumentException(
                    "Invoice date is required."
            );
        }

        if (request.getDueDate() != null
                && request.getDueDate().isBefore(request.getInvoiceDate())) {
            throw new IllegalArgumentException(
                    "Due date cannot be before invoice date."
            );
        }
    }


    private void validateReceiptMatchesPurchaseOrder(
            GoodsReceiptItem receiptItem,
            PurchaseOrderItem poItem,
            PurchaseOrder purchaseOrder) {

        if (receiptItem.getGoodsReceipt() == null) {
            throw new IllegalStateException(
                    "Goods receipt item has no parent goods receipt."
            );
        }

        if (receiptItem.getGoodsReceipt().getStatus()
                != GoodsReceiptStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Only completed goods receipts can be invoiced."
            );
        }

        if (receiptItem.getGoodsReceipt().getPurchaseOrder() == null
                || !Objects.equals(
                receiptItem.getGoodsReceipt()
                        .getPurchaseOrder().getId(),
                purchaseOrder.getId())) {
            throw new IllegalArgumentException(
                    "Goods receipt does not belong to the selected purchase order."
            );
        }

        if (receiptItem.getPurchaseOrderItem() == null
                || !Objects.equals(
                receiptItem.getPurchaseOrderItem().getId(),
                poItem.getId())) {
            throw new IllegalArgumentException(
                    "Goods receipt item does not belong to the selected purchase order item."
            );
        }
    }

    private void validatePurchaseOrderForInvoicing(
            PurchaseOrder purchaseOrder) {

        if (purchaseOrder.getStatus() == null) {
            throw new IllegalStateException(
                    "Purchase order status is missing."
            );
        }

        if (purchaseOrder.getStatus()
                == PurchaseOrderStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Cannot create an invoice for a cancelled purchase order."
            );
        }
    }

    private void validateProductMatches(
            PurchaseOrderItem poItem,
            GoodsReceiptItem receiptItem) {

        if (poItem.getProduct() == null
                || receiptItem.getProduct() == null
                || !Objects.equals(
                poItem.getProduct().getId(),
                receiptItem.getProduct().getId())) {
            throw new IllegalArgumentException(
                    "Product does not match between purchase order and goods receipt."
            );
        }

        Long poVariantId = poItem.getVariant() != null
                ? poItem.getVariant().getId()
                : null;

        Long receiptVariantId = receiptItem.getProductVariant() != null
                ? receiptItem.getProductVariant().getId()
                : null;

        if (!Objects.equals(poVariantId, receiptVariantId)) {
            throw new IllegalArgumentException(
                    "Product variant does not match between purchase order and goods receipt."
            );
        }
    }

    /**
     * For a new invoice:
     *     existing invoiced quantity + requested quantity <= accepted quantity
     *
     * For a saved invoice:
     *     total quantity across all non-cancelled invoices <= accepted quantity
     */
    private void validateInvoiceReceiptQuantities(
            PurchaseInvoice invoice,
            boolean invoiceAlreadySaved) {

        if (invoice.getItems() == null || invoice.getItems().isEmpty()) {
            throw new IllegalStateException(
                    "Invoice has no items."
            );
        }

        for (PurchaseInvoiceItem item : invoice.getItems()) {
            if(item.getGoodsReceiptItem() == null){
                throw new IllegalStateException(
                        "Invoice Item must reference a goods receipt item."
                );
            }

            Long receiptItemId = item.getGoodsReceiptItem().getId();
            GoodsReceiptItem receiptItem = goodsReceiptItemRepository
                    .findByIdForUpdate(receiptItemId)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Goods receipt item not found: "
                                    + receiptItemId
                    ));

            if (receiptItem.getGoodsReceipt() == null) {
                throw new IllegalStateException(
                        "Invoice item must reference a goods receipt item."
                );
            }

            if (receiptItem.getGoodsReceipt().getStatus()
                    != GoodsReceiptStatus.COMPLETED) {
                throw new IllegalStateException(
                        "Only completed goods receipts can be invoiced."
                );
            }

            Long invoicedQuantity =
                    invoiceItemRepository.sumInvoicedQuantityByGoodsReceiptItem(
                            receiptItemId,
                            PurchaseInvoiceStatus.CANCELLED
                    );

            long alreadyInvoiced =
                    invoicedQuantity != null ? invoicedQuantity : 0L;

            long quantityToValidate = invoiceAlreadySaved
                    ? alreadyInvoiced
                    : alreadyInvoiced + item.getQuantity();

            int acceptedQuantity = nz(receiptItem.getAcceptedQuantity());

            if (quantityToValidate > acceptedQuantity) {
                throw new IllegalStateException(
                        "Invoiced quantity exceeds accepted quantity. "
                                + "Goods receipt item: " + receiptItemId
                                + ", accepted: " + acceptedQuantity
                                + ", invoiced: " + alreadyInvoiced
                );
            }
        }
    }

    private void validateInvoiceHasItems(PurchaseInvoice invoice) {

        if (invoice.getItems() == null || invoice.getItems().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot process an invoice without items."
            );
        }
    }

    // =========================================================
    // AMOUNTS
    // =========================================================

    private BigDecimal calculateSubtotal(List<PurchaseInvoiceItem> items) {

        return items.stream()
                .map(PurchaseInvoiceItem::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotal(PurchaseInvoice invoice) {

        BigDecimal subtotal = orZero(invoice.getSubtotal());
        BigDecimal discount = orZero(invoice.getDiscount());
        BigDecimal tax = orZero(invoice.getTax());
        BigDecimal shippingCost = orZero(invoice.getShippingCost());

        validateNonNegative("Subtotal", subtotal);
        validateNonNegative("Discount", discount);
        validateNonNegative("Tax", tax);
        validateNonNegative("Shipping cost", shippingCost);

        if (discount.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException(
                    "Discount cannot exceed invoice subtotal."
            );
        }

        return subtotal
                .subtract(discount)
                .add(tax)
                .add(shippingCost);
    }

    private void validateInvoiceAmounts(PurchaseInvoice invoice) {

        BigDecimal subtotal = orZero(invoice.getSubtotal());
        BigDecimal discount = orZero(invoice.getDiscount());
        BigDecimal tax = orZero(invoice.getTax());
        BigDecimal shippingCost = orZero(invoice.getShippingCost());
        BigDecimal total = orZero(invoice.getTotalAmount());

        validateNonNegative("Subtotal", subtotal);
        validateNonNegative("Discount", discount);
        validateNonNegative("Tax", tax);
        validateNonNegative("Shipping cost", shippingCost);
        validateNonNegative("Total", total);

        if (discount.compareTo(subtotal) > 0) {
            throw new IllegalStateException(
                    "Invoice discount cannot exceed subtotal."
            );
        }

        BigDecimal expectedTotal = subtotal
                .subtract(discount)
                .add(tax)
                .add(shippingCost);

        if (expectedTotal.compareTo(total) != 0) {
            throw new IllegalStateException(
                    "Invoice total does not match its calculated amount."
            );
        }

        if (invoice.getPaidAmount() != null
                && invoice.getPaidAmount().compareTo(total) > 0) {
            throw new IllegalStateException(
                    "Paid amount cannot exceed invoice total."
            );
        }
    }

    private void validateNonNegative(
            String fieldName,
            BigDecimal amount) {

        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be negative."
            );
        }
    }

    // =========================================================
    // FINDERS
    // =========================================================

    private PurchaseInvoice findInvoiceForCurrentStore(Long id) {

        Long storeId = getCurrentStoreId();

        return invoiceRepository
                .findByIdAndStoreId(id, storeId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Purchase invoice not found: " + id
                ));
    }

    private Long getCurrentStoreId() {
        return securityUtil.getCurrentStoreId();
    }

    private String generateInvoiceNumber(Long storeId) {

        for (int attempt = 0; attempt < 10; attempt++) {

            String invoiceNumber = documentNumberGenerator.generate(
                    "PINV",
                    storeId
            );

            if (!invoiceRepository.existsByStoreIdAndInvoiceNumber(
                    storeId,
                    invoiceNumber
            )) {
                return invoiceNumber;
            }
        }

        throw new IllegalStateException(
                "Unable to generate a unique purchase invoice number."
        );
    }

    private BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private int nz(Integer value) {
        return value != null ? value : 0;
    }

    private PurchaseInvoice findInvoiceWithItemForCurrentStore(Long id){
        Long storeId = getCurrentStoreId();

        return invoiceRepository.findByIdWithItemsAndStoreId(id, storeId).orElseThrow(
                () ->  new EntityNotFoundException(
                        "Purchase invoice not found:"+  id
                )
        );

    }
    @Override
    @Transactional(readOnly = true)
    public List<PurchaseInvoiceDTO> getByPurchaseOrderId(
            Long purchaseOrderId
    ) {

        Long storeId = getCurrentStoreId();

        // Confirm the purchase order belongs to the current store.
        purchaseOrderRepository
                .findByIdAndBranch_Store_Id(purchaseOrderId, storeId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Purchase order not found: " + purchaseOrderId
                ));

        return invoiceRepository
                .findAllByPurchaseOrderIdAndStoreId(
                        purchaseOrderId,
                        storeId
                )
                .stream()
                .map(invoiceMapper::toDTO)
                .toList();
    }


}
