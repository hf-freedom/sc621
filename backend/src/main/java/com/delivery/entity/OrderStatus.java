package com.delivery.entity;

public enum OrderStatus {
    PENDING,
    ASSIGNED,
    ACCEPTED,
    MERCHANT_PREPARING,
    MERCHANT_DELAYED,
    PICKED_UP,
    DELIVERED,
    CANCELLED,
    EXPIRED,
    ABNORMAL
}
