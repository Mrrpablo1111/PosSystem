
package com.sh.sh.pos.system.supplier.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.supplier.dto.SupplierPaymentHistoryDTO;
import com.sh.sh.pos.system.supplier.mapper.SupplierPaymentHistoryMapper;
import com.sh.sh.pos.system.supplier.repository.SupplierPaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupplierPaymentHistoryServiceImpl
        implements SupplierPaymentHistoryService {

    private final SupplierPaymentRepository paymentRepository;
    private final SupplierPaymentHistoryMapper historyMapper;
    private final SecurityUtil securityUtil;

    @Override
    @Transactional(readOnly = true)
    public List<SupplierPaymentHistoryDTO> getBySupplier(
            Long supplierId) {

        Long storeId = securityUtil.getCurrentStoreId();

        return paymentRepository
                .findAllBySupplier_IdAndPurchaseInvoice_Store_IdOrderByPaymentDateDescIdDesc(
                        supplierId,
                        storeId
                )
                .stream()
                .map(historyMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierPaymentHistoryDTO> getByInvoice(
            Long invoiceId) {

        Long storeId = securityUtil.getCurrentStoreId();

        return paymentRepository
                .findAllByPurchaseInvoice_IdAndPurchaseInvoice_Store_IdOrderByPaymentDateDescIdDesc(
                        invoiceId,
                        storeId
                )
                .stream()
                .map(historyMapper::toDTO)
                .toList();
    }
}
