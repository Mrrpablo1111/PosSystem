
package com.sh.sh.pos.system.domain;

public enum EmployeeApprovalStatus {

    NOT_REQUIRED,
    // Employee account created, waiting for email verification
    PENDING_VERIFICATION,

    // Email verified, waiting for Store Admin approval
    PENDING_APPROVAL,

    // Store Admin approved the employee
    APPROVED,

    // Store Admin rejected the employee
    REJECTED
}
