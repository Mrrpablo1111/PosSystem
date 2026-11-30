package com.sh.sh.pos.system.supplier.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sh.sh.pos.system.supplier.mapper.SupplierPaymentHistoryMapper;
import com.sh.sh.pos.system.supplier.dto.SupplierPaymentHistoryDTO;
import com.sh.sh.pos.system.supplier.repository.SupplierPaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupplierPaymentHistoryServiceImpl
        implements SupplierPaymentHistoryService {

    private final SupplierPaymentRepository paymentRepository;

    @Override
    public List<SupplierPaymentHistoryDTO> getBySupplier(
            Long supplierId) {

        return paymentRepository.findBySupplierId(supplierId)
                .stream()
                .map(SupplierPaymentHistoryMapper::toDTO)
                .toList();
    }

    @Override
    public List<SupplierPaymentHistoryDTO> getByInvoice(
            Long invoiceId) {

        return paymentRepository.findByPurchaseInvoiceId(invoiceId)
                .stream()
                .map(SupplierPaymentHistoryMapper::toDTO)
                .toList();
    }
}
