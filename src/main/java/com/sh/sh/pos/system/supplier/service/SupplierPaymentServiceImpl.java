
package com.sh.sh.pos.system.supplier.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.supplier.dto.request.CreateSupplierPaymentRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.PaymentMethod;
import com.sh.sh.pos.system.domain.PaymentStatus;
import com.sh.sh.pos.system.domain.PurchaseInvoiceStatus;
import com.sh.sh.pos.system.purchase.model.PurchaseInvoice;
import com.sh.sh.pos.system.purchase.repository.PurchaseInvoiceRepository;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.supplier.dto.SupplierPaymentDTO;
import com.sh.sh.pos.system.supplier.mapper.SupplierPaymentMapper;
import com.sh.sh.pos.system.supplier.model.SupplierPayment;
import com.sh.sh.pos.system.supplier.repository.SupplierPaymentRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class SupplierPaymentServiceImpl
        implements SupplierPaymentService {

    private final SupplierPaymentRepository paymentRepository;
    private final PurchaseInvoiceRepository invoiceRepository;
    private final SupplierPaymentMapper paymentMapper;
    private final SecurityUtil securityUtil;

    @Override
    @Transactional
    public SupplierPaymentDTO create(CreateSupplierPaymentRequest request) {

        validateRequest(request);

        Long storeId = securityUtil.getCurrentStoreId();

        // 1. Load and lock invoice within current store.
        PurchaseInvoice invoice = invoiceRepository
                .findByIdAndStoreIdForPayment(
                        request.getInvoiceId(),
                        storeId
                )
                .orElseThrow(() ->
                        new EntityNotFoundException("Purchase invoice not found.")
                );

        // 2. Only POSTED invoices can receive payments.
        if (invoice.getStatus() != PurchaseInvoiceStatus.POSTED) {
            throw new UserException(
                    "Only posted purchase invoices can receive payments."
            );
        }

        // 3. Validate payment method.
        PaymentMethod paymentMethod =
                parsePaymentMethod(request.getPaymentMethod());

        // 4. Validate invoice amounts.
        BigDecimal totalAmount = requireAmount(
                invoice.getTotalAmount(),
                "Invoice total amount"
        );

        BigDecimal currentPaid = zeroIfNull(invoice.getPaidAmount());

        if (currentPaid.compareTo(BigDecimal.ZERO) < 0
                || currentPaid.compareTo(totalAmount) > 0) {
            throw new UserException(
                    "Invoice payment information is invalid."
            );
        }

        BigDecimal balance = totalAmount.subtract(currentPaid);

        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            throw new UserException(
                    "This invoice has already been fully paid."
            );
        }

        BigDecimal amount = request.getAmountPaid();

        // 5. Prevent overpayment.
        if (amount.compareTo(balance) > 0) {
            throw new UserException(
                    "Payment amount exceeds outstanding balance. "
                            + "Outstanding balance: " + balance
            );
        }

        // 6. Create supplier payment.
        SupplierPayment payment = SupplierPayment.builder()
                .paymentNumber(generatePaymentNumber())
                .supplier(invoice.getSupplier())
                .purchaseInvoice(invoice)
                .paymentDate(request.getPaymentDate())
                .paymentMethod(paymentMethod)
                .amountPaid(amount)
                .note(request.getNote())
                .build();

        SupplierPayment savedPayment = paymentRepository.save(payment);

        // 7. Update invoice payment totals.
        BigDecimal newPaid = currentPaid.add(amount);
        BigDecimal newBalance = totalAmount.subtract(newPaid);

        invoice.setPaidAmount(newPaid);
        invoice.setBalanceAmount(newBalance);
        invoice.setPaymentStatus(
                resolvePaymentStatus(newPaid, newBalance)
        );

        invoiceRepository.save(invoice);

        // 8. Return payment response.
        return paymentMapper.toDTO(savedPayment);
    }

    private void validateRequest(
            CreateSupplierPaymentRequest request
    ) {
        if (request == null) {
            throw new UserException("Payment request is required.");
        }

        if (request.getInvoiceId() == null
                || request.getInvoiceId() <= 0) {
            throw new UserException("A valid invoice ID is required.");
        }

        if (request.getPaymentDate() == null) {
            throw new UserException("Payment date is required.");
        }

        if (!StringUtils.hasText(request.getPaymentMethod())) {
            throw new UserException("Payment method is required.");
        }

        if (request.getAmountPaid() == null
                || request.getAmountPaid().compareTo(BigDecimal.ZERO) <= 0) {
            throw new UserException(
                    "Payment amount must be greater than zero."
            );
        }

        if (request.getAmountPaid().stripTrailingZeros().scale() > 4) {
            throw new UserException(
                    "Payment amount supports up to 4 decimal places."
            );
        }

        if (request.getNote() != null
                && request.getNote().length() > 500) {
            throw new UserException(
                    "Payment note cannot exceed 500 characters."
            );
        }
    }

    private PaymentMethod parsePaymentMethod(String value) {

        try {
            return PaymentMethod.valueOf(
                    value.trim().toUpperCase()
            );
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid payment method: " + value
            );
        }
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal requireAmount(
            BigDecimal value,
            String fieldName) {

        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    fieldName + " is invalid."
            );
        }

        return value;
    }

    private PaymentStatus resolvePaymentStatus(
            BigDecimal paid,
            BigDecimal balance) {

        if (paid.compareTo(BigDecimal.ZERO) == 0) {
            return PaymentStatus.UNPAID;
        }

        if (balance.compareTo(BigDecimal.ZERO) == 0) {
            return PaymentStatus.PAID;
        }

        return PaymentStatus.PARTIALLY_PAID;
    }

    private String generatePaymentNumber() {

        String date = LocalDate.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd")
        );

        String random = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();

        return "PAY-" + date + "-" + random;
    }
}
