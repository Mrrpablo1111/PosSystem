package com.sh.sh.pos.system.purchase.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.sh.sh.pos.system.security.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.PurchaseOrderStatus;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.purchase.mapper.PurchaseOrderMapper;
import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.currency.model.Currency;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.purchase.model.PurchaseOrder;
import com.sh.sh.pos.system.purchase.model.PurchaseOrderItem;
import com.sh.sh.pos.system.supplier.model.Supplier;
import com.sh.sh.pos.system.purchase.dto.PurchaseOrderDTO;
import com.sh.sh.pos.system.purchase.dto.CreatePurchaseOrderRequest;
import com.sh.sh.pos.system.purchase.dto.CreatePurchaseOrderRequest.PurchaseOrderItemRequest;

import com.sh.sh.pos.system.goodreceipt.dto.ReceiveGoodsRequestDTO;

import com.sh.sh.pos.system.purchase.dto.UpdateTrackingRequestDTO;
import com.sh.sh.pos.system.branch.repository.BranchRepository;
import com.sh.sh.pos.system.currency.repository.CurrencyRepository;
import com.sh.sh.pos.system.product.repository.ProductRepository;
import com.sh.sh.pos.system.product.repository.ProductVariantRepository;
import com.sh.sh.pos.system.purchase.repository.PurchaseOrderRepository;
import com.sh.sh.pos.system.supplier.repository.SupplierRepository;
import com.sh.sh.pos.system.notification.email.service.EmailService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

        private final PurchaseOrderRepository purchaseOrderRepository;
        private final SupplierRepository supplierRepository;
        private final BranchRepository branchRepository;
        private final CurrencyRepository currencyRepository;
        private final ProductRepository productRepository;
        private final ProductVariantRepository variantRepository;
        private final PurchaseOrderMapper mapper;
        private  final SecurityUtil securityUtil;
        private final EmailService emailService;

        // ── Read ──────────────────────────────────────────────────────────────

        @Override
        public List<PurchaseOrderDTO> getAllByStore(Long storeId) {
                return purchaseOrderRepository.findByBranchStoreId(storeId)
                                .stream()
                                .map(mapper::toDTO)
                                .toList();
        }

        @Override
        @Transactional(readOnly = true)
        public List<PurchaseOrderDTO> getAll() {
                Long storeId = securityUtil.getCurrentStoreId();

                return purchaseOrderRepository.findByBranchStoreId(storeId)
                        .stream()
                        .map(mapper::toDTO)
                        .toList();
        }

        @Override
        @Transactional(readOnly = true)
        public PurchaseOrderDTO getById(Long id) {
                return mapper.toDTO(findOrThrow(id));
        }

        // ── Create ────────────────────────────────────────────────────────────

        @Override
        @Transactional
        public PurchaseOrderDTO create(CreatePurchaseOrderRequest req) {

                if (req.getItems() == null || req.getItems().isEmpty()) {
                        throw new UserException(
                                "Purchase order must contain at least one item"
                        );
                }

                Supplier supplier = findSupplier(req.getSupplierId());
                Branch branch = findBranch(req.getBranchId());

                // Validate branch access
                securityUtil.checkAuthority(branch);

                // Validate branch belongs to current user's store
                Long storeId = securityUtil.getCurrentStoreId();

                if (!branch.getStore().getId().equals(storeId)) {
                        throw new UserException(
                                "Branch does not belong to your store"
                        );
                }

                Currency currency = resolveCurrency(req.getCurrencyId());



                List<PurchaseOrderItem> items = req.getItems()
                        .stream()
                        .map(item -> toOrderItem(item, branch))
                        .toList();

                int paymentTermDays = req.getPaymentTermDays() != null
                        ? req.getPaymentTermDays()
                        : 0;

                LocalDate paymentDueDate = LocalDate.now()
                        .plusDays(paymentTermDays);


                PurchaseOrder order = mapper.toEntity(
                        req,
                        supplier,
                        branch,
                        currency,
                        items,
                        paymentDueDate
                );

                // New purchase orders always start as DRAFT
                order.setStatus(PurchaseOrderStatus.DRAFT);

                order.setPoNumber(generatePoNumber());

                order.setSubtotal(calculateSubtotal(items));

                order.setTotalAmount(calculateTotal(order));

                PurchaseOrder saved = purchaseOrderRepository.save(order);

                return mapper.toDTO(saved);
        }

        // ── Approve ───────────────────────────────────────────────────────────

        @Override
        @Transactional
        public PurchaseOrderDTO approve(Long id) {

                PurchaseOrder order = findOrThrow(id);

                if (order.getStatus() != PurchaseOrderStatus.PENDING) {
                        throw new UserException(
                                "Only pending purchase orders can be approved"
                        );
                }

                order.setStatus(PurchaseOrderStatus.APPROVED);

                return mapper.toDTO(order);
        }
        // ── Cancel ────────────────────────────────────────────────────────────

        @Override
        @Transactional
        public PurchaseOrderDTO cancel(Long id) {
                PurchaseOrder order = findOrThrow(id);

                if (order.getStatus() == PurchaseOrderStatus.CANCELLED ||
                        order.getStatus() == PurchaseOrderStatus.RECEIVED ||
                        order.getStatus() == PurchaseOrderStatus.CLOSED ||
                        order.getStatus() == PurchaseOrderStatus.PARTIALLY_RECEIVED) {

                        throw new UserException(
                                "Cannot cancel purchase order with status: "
                                        + order.getStatus()
                        );
                }

                order.setStatus(PurchaseOrderStatus.CANCELLED);

                return mapper.toDTO(
                        purchaseOrderRepository.save(order)
                );
        }

        // ── Receive goods ─────────────────────────────────────────────────────

        @Override
        @Transactional
        public PurchaseOrderDTO receiveGoods(ReceiveGoodsRequestDTO req) {
                PurchaseOrder order = findOrThrow(req.getPurchaseOrderId());

                if (order.getStatus() == PurchaseOrderStatus.CANCELLED ||
                                order.getStatus() == PurchaseOrderStatus.CLOSED) {
                        throw new IllegalStateException(
                                        "Cannot receive goods on a " + order.getStatus() + " order");
                }

                req.getItems().forEach(receipt -> {
                        PurchaseOrderItem item = order.getItems().stream()
                                        .filter(it -> it.getId().equals(receipt.getPurchaseOrderItemId()))
                                        .findFirst()
                                        .orElseThrow(() -> new EntityNotFoundException(
                                                        "Item not found on PO: " + receipt.getPurchaseOrderItemId()));

                        int newReceived = item.getReceivedQuantity() + receipt.getQuantityReceived();

                        if (newReceived > item.getRequestedQuantity()) {
                                throw new IllegalArgumentException(
                                                "Received qty exceeds requested for item: " + item.getId());
                        }



                        if (receipt.getNote() != null && !receipt.getNote().isBlank()) {
                                item.setNote(receipt.getNote());
                        }
                });

                boolean allReceived = order.getItems().stream()
                                .allMatch(PurchaseOrderItem::isFullyReceived);
                boolean anyReceived = order.getItems().stream()
                                .anyMatch(it -> it.getReceivedQuantity() > 0);

                if (allReceived) {
                        order.setStatus(PurchaseOrderStatus.RECEIVED);
                        order.setReceivedDate(
                                        req.getReceivedDate() != null
                                                        ? req.getReceivedDate()
                                                        : LocalDate.now());
                } else if (anyReceived) {
                        order.setStatus(PurchaseOrderStatus.PARTIALLY_RECEIVED);
                }
                PurchaseOrder saved = purchaseOrderRepository.save(order);

                if (saved.getStatus() == PurchaseOrderStatus.RECEIVED) {
                        log.info("📧 Sending receipt confirmation email for PO={}", saved.getPoNumber());
                        emailService.sendReceiptConfirmationEmail(saved);
                }
                return mapper.toDTO(saved);
        }

        // ── Send to supplier ──────────────────────────────────────────────────

        @Override
        @Transactional
        public PurchaseOrderDTO sendToSupplier(Long id) {
                PurchaseOrder order = findOrThrow(id);

                if (order.getStatus() != PurchaseOrderStatus.APPROVED) {
                        throw new UserException(
                                "Only approved purchase orders can be sent to suppliers"
                        );
                }

                if (order.getSentToSupplierAt() != null) {
                        throw new UserException(
                                "Purchase order has already been sent"
                        );
                }

                order.setSentToSupplierAt(LocalDateTime.now());

                PurchaseOrder saved = purchaseOrderRepository.save(order);

                emailService.sendPurchaseOrderEmail(saved);

                return mapper.toDTO(saved);
        }

        @Override
        @Transactional(readOnly = true)
        public void resendToSupplier(Long id) {
                PurchaseOrder order = purchaseOrderRepository.findByIdWithAllRelations(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Purchase order not found with id: " + id));

                if (order.getStatus() != PurchaseOrderStatus.PENDING
                                && order.getStatus() != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
                        throw new UserException(
                                        "Can only send a reminder for a pending or partially-received order, current status: "
                                                        + order.getStatus());
                }

                emailService.sendOutstandingItemsReminderEmail(order);
        }
        // ── Update tracking ───────────────────────────────────────────────────

        @Override
        @Transactional
        public PurchaseOrderDTO updateTracking(Long id, UpdateTrackingRequestDTO req) {
                PurchaseOrder order = findOrThrow(id);

                if (order.getStatus() == PurchaseOrderStatus.CLOSED ||
                                order.getStatus() == PurchaseOrderStatus.CANCELLED) {
                        throw new IllegalStateException(
                                        "Cannot update tracking on a " + order.getStatus() + " order");
                }

                String tracking = (req.getTrackingNo() != null && !req.getTrackingNo().isBlank())
                                ? req.getTrackingNo().trim()
                                : null;

                order.setTrackingNo(tracking);

                if (req.getCarrierId() != null) {
                        order.setCarrierId(req.getCarrierId());
                }

                return mapper.toDTO(purchaseOrderRepository.save(order));
        }

        // ── Private helpers ───────────────────────────────────────────────────

        /**
         * Resolves currency safely:
         * - null or 0 → falls back to the first active currency (usually USD)
         * - valid id → loads and validates it is active
         * - not found → throws a clear EntityNotFoundException
         */
        private Currency resolveCurrency(Long currencyId) {
                // null or 0 means frontend did not send a currency → use default
                if (currencyId == null || currencyId == 0L) {
                        return currencyRepository.findByActiveTrue()
                                        .stream()
                                        .findFirst()
                                        .orElseThrow(() -> new EntityNotFoundException(
                                                        "No active currency found. Please seed the currencies table first."));
                }

                return currencyRepository.findById(currencyId)
                                .filter(c -> Boolean.TRUE.equals(c.getActive()))
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Currency not found or inactive: " + currencyId));
        }

        private PurchaseOrderItem toOrderItem(
                PurchaseOrderItemRequest req,
                Branch branch
        ) {
                Product product = findProduct(req.getProductId());

                // Validate product belongs to the branch's store
                securityUtil.checkAuthority(product);

                if (product.getStore() == null ||
                        branch.getStore() == null ||
                        !product.getStore().getId().equals(branch.getStore().getId())) {

                        throw new UserException(
                                "Product does not belong to the selected branch's store"
                        );
                }

                ProductVariant variant = req.getVariantId() != null
                        ? findVariant(req.getVariantId())
                        : null;

                // Validate variant belongs to selected product
                if (variant != null &&
                        (variant.getProduct() == null ||
                                !variant.getProduct().getId().equals(product.getId()))) {

                        throw new UserException(
                                "Selected variant does not belong to the selected product"
                        );
                }

                if (req.getRequestedQuantity() == null ||
                        req.getRequestedQuantity() <= 0) {
                        throw new UserException(
                                "Requested quantity must be greater than zero"
                        );
                }

                if (req.getUnitCost() == null ||
                        req.getUnitCost().compareTo(BigDecimal.ZERO) < 0) {
                        throw new UserException(
                                "Unit cost cannot be negative"
                        );
                }

                BigDecimal discount = req.getDiscountPct() != null
                        ? req.getDiscountPct()
                        : BigDecimal.ZERO;

                if (discount.compareTo(BigDecimal.ZERO) < 0 ||
                        discount.compareTo(BigDecimal.valueOf(100)) > 0) {
                        throw new UserException(
                                "Discount must be between 0 and 100"
                        );
                }

                BigDecimal base = req.getUnitCost()
                        .multiply(BigDecimal.valueOf(req.getRequestedQuantity()));

                BigDecimal total = base.subtract(
                        base.multiply(discount)
                                .divide(BigDecimal.valueOf(100))
                );

                return PurchaseOrderItem.builder()
                        .product(product)
                        .variant(variant)
                        .requestedQuantity(req.getRequestedQuantity())
                        .receivedQuantity(0)
                        .remainingQuantity(req.getRequestedQuantity())
                        .unitCost(req.getUnitCost())
                        .discountPct(discount)
                        .totalCost(total)
                        .note(req.getNote())
                        .build();
        }
        private BigDecimal calculateSubtotal(List<PurchaseOrderItem> items) {
                return items.stream()
                                .map(PurchaseOrderItem::getTotalCost)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        private BigDecimal calculateTotal(PurchaseOrder order) {
                BigDecimal subtotal = orZero(order.getSubtotal());
                BigDecimal discount = orZero(order.getDiscount());
                BigDecimal tax = orZero(order.getTax());
                BigDecimal shipping = orZero(order.getShippingCost());
                return subtotal.subtract(discount).add(tax).add(shipping);
        }

        private String generatePoNumber() {
                return "PO-" + System.currentTimeMillis();
        }

        private PurchaseOrder findOrThrow(Long id) {
                Long storeId = securityUtil.getCurrentStoreId();

                return purchaseOrderRepository
                        .findByIdAndBranch_Store_Id(id, storeId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Purchase order not found: " + id
                                )
                        );
        }

        private BigDecimal orZero(BigDecimal v) {
                return v != null ? v : BigDecimal.ZERO;
        }

        private Supplier findSupplier(Long id) {
                return supplierRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Supplier not found: " + id));
        }

        private Branch findBranch(Long id) {
                return branchRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Branch not found: " + id));
        }

        private Product findProduct(Long id) {
                return productRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Product not found: " + id));
        }

        private ProductVariant findVariant(Long id) {
                return variantRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Variant not found: " + id));
        }

        @Override
        @Transactional
        public PurchaseOrderDTO submitForApproval(Long id) {

                PurchaseOrder order = findOrThrow(id);

                if (order.getStatus() != PurchaseOrderStatus.DRAFT) {
                        throw new UserException(
                                "Only draft purchase orders can be submitted"
                        );
                }

                if (order.getItems() == null || order.getItems().isEmpty()) {
                        throw new UserException(
                                "Purchase order must contain at least one item"
                        );
                }

                order.setStatus(PurchaseOrderStatus.PENDING);

                return mapper.toDTO(order);
        }
}