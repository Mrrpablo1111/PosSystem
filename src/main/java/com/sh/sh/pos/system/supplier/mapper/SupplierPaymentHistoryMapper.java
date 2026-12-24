package com.sh.sh.pos.system.supplier.mapper;


import com.sh.sh.pos.system.supplier.dto.SupplierPaymentHistoryDTO;
import com.sh.sh.pos.system.supplier.model.SupplierPayment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface SupplierPaymentHistoryMapper {

    @Mapping(target = "paymentId", source = "id")
    @Mapping(target = "invoiceId", source = "purchaseInvoice.id")
    @Mapping(target = "invoiceNumber", source = "purchaseInvoice.invoiceNumber")
    @Mapping(target = "paymentMethod", expression = "java(payment.getPaymentMethod().name())")
    SupplierPaymentHistoryDTO toDTO(SupplierPayment payment);

}