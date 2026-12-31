package com.sh.sh.pos.system.subscription.domain;

public enum SubscriptionStatus {
    PENDING_PAYMENT,
    TRIALING,
    ACTIVE,
    PAST_DUE,
    EXPIRED,
    CANCELLED,
    SUSPENDED
}
