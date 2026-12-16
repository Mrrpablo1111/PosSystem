package com.sh.sh.pos.system.supplier.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SupplierUpdateRequest {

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