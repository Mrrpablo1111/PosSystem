package com.sh.sh.pos.system.branch.dto;

import com.sh.sh.pos.system.domain.BranchType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalTime;
import java.util.List;

public class BranchRequestDTO {
    @NotBlank
    private String name;

    private BranchType branchType;

    private String address;

    private String phone;

    @Email
    private String email;

    private List<String> workingDays;

    private LocalTime openTime;

    private LocalTime closeTime;

    private Long storeId;
}
