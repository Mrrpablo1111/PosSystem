package com.sh.sh.pos.system.supplier.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SupplierCreateRequest {

    @NotBlank(message = "Supplier code is required")
    @Size(max = 100)
    private String code;

    @NotBlank(message = "Supplier name is required")
    @Size(max = 255)
    private String name;

    private String phone;

    @Email(message = "Invalid email format")
    private String email;

    private String address;

    private String taxNumber;

    private String country;

    private String contactPerson;

    @Min(value = 0, message = "Payment term days cannot be negative")
    private Integer paymentTermDays;

    @DecimalMin(value = "0.0", message = "Credit limit cannot be negative")
    private BigDecimal creditLimit;
}