package com.sh.sh.pos.system.supplier.mapper;


import com.sh.sh.pos.system.supplier.dto.SupplierPaymentDTO;
import com.sh.sh.pos.system.supplier.model.SupplierPayment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface SupplierPaymentMapper {

    @Mapping(target = "supplierId", source = "supplier.id")
    @Mapping(target = "invoiceId", source = "purchaseInvoice.id")
    @Mapping(
            target = "paymentMethod",
            expression = "java(payment.getPaymentMethod().name())"
    )
    SupplierPaymentDTO toDTO(SupplierPayment payment);




}