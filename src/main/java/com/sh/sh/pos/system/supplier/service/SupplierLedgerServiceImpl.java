
package com.sh.sh.pos.system.supplier.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.PurchaseInvoiceStatus;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.supplier.mapper.SupplierLedgerMapper;
import com.sh.sh.pos.system.purchase.model.PurchaseInvoice;
import com.sh.sh.pos.system.supplier.model.Supplier;
import com.sh.sh.pos.system.supplier.dto.SupplierLedgerDTO;
import com.sh.sh.pos.system.supplier.dto.SupplierLedgerInvoiceDTO;
import com.sh.sh.pos.system.purchase.repository.PurchaseInvoiceRepository;
import com.sh.sh.pos.system.supplier.repository.SupplierRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierLedgerServiceImpl
        implements SupplierLedgerService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final SupplierRepository supplierRepository;
    private final PurchaseInvoiceRepository invoiceRepository;
    private final SecurityUtil securityUtil;
    private final SupplierLedgerMapper supplierLedgerMapper;

    @Override
    public SupplierLedgerDTO getLedger(Long supplierId) {

        // 1. Get current store from authenticated user.
        Long storeId = securityUtil.getCurrentStoreId();

        // 2. Find supplier within current store.
        Supplier supplier = supplierRepository
                .findByIdAndStore_Id(supplierId, storeId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Supplier not found")
                );

        // 3. Get posted invoices for this supplier and store.
        List<PurchaseInvoice> invoices =
                invoiceRepository.findAllBySupplier_IdAndStore_IdAndStatus(
                        supplierId,
                        storeId,
                        PurchaseInvoiceStatus.POSTED
                );

        // 4. Calculate total purchases.
        BigDecimal totalPurchases = invoices.stream()
                .map(invoice -> zeroIfNull(invoice.getTotalAmount()))
                .reduce(ZERO, BigDecimal::add);

        // 5. Calculate total paid.
        BigDecimal totalPaid = invoices.stream()
                .map(invoice -> zeroIfNull(invoice.getPaidAmount()))
                .reduce(ZERO, BigDecimal::add);

        // 6. Calculate outstanding balance.
        BigDecimal outstandingBalance = invoices.stream()
                .map(this::getOutstandingBalance)
                .reduce(ZERO, BigDecimal::add);

        // 7. Convert invoice entities to DTOs using MapStruct.
        List<SupplierLedgerInvoiceDTO> invoiceDTOs =
                supplierLedgerMapper.toInvoiceDTOs(invoices);

        // 8. Convert supplier and ledger data to response DTO.
        return supplierLedgerMapper.toLedgerDTO(
                supplier,
                totalPurchases,
                totalPaid,
                outstandingBalance,
                invoiceDTOs
        );
    }
    @Override
    public SupplierLedgerInvoiceDTO getSupplierInvoice(
            Long supplierId,
            Long invoiceId
    ) {

        // 1. Get current authenticated user's store.
        Long storeId = securityUtil.getCurrentStoreId();

        // 2. Verify supplier belongs to current store.
        Supplier supplier = supplierRepository
                .findByIdAndStore_Id(supplierId, storeId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Supplier not found")
                );

        // 3. Find invoice belonging to current store.
        PurchaseInvoice invoice = invoiceRepository
                .findByIdWithItemsAndStoreId(invoiceId, storeId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Purchase invoice not found")
                );

        // 4. Verify invoice belongs to the requested supplier.
        if (!invoice.getSupplier().getId().equals(supplier.getId())) {
            throw new EntityNotFoundException("Purchase invoice not found");
        }

        // 5. Only return posted invoices in supplier ledger.
        if (invoice.getStatus() != PurchaseInvoiceStatus.POSTED) {
            throw new EntityNotFoundException("Purchase invoice not found");
        }

        // 6. Convert invoice entity to DTO using MapStruct.
        return supplierLedgerMapper.toInvoiceDTO(invoice);
    }

    private BigDecimal getOutstandingBalance(PurchaseInvoice invoice) {

        if (invoice.getBalanceAmount() != null) {
            return invoice.getBalanceAmount();
        }

        return zeroIfNull(invoice.getTotalAmount())
                .subtract(zeroIfNull(invoice.getPaidAmount()));
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? ZERO : value;
    }
}
