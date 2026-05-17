package com.delivery.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class Order {
    private String id;
    private String userId;
    private String userName;
    private String merchantId;
    private String merchantName;
    private Location merchantLocation;
    private Location userLocation;
    private double distance;
    private OrderStatus status;
    private String riderId;
    private String riderName;
    private LocalDateTime createTime;
    private LocalDateTime assignTime;
    private LocalDateTime acceptTime;
    private LocalDateTime merchantReadyTime;
    private LocalDateTime pickUpTime;
    private LocalDateTime estimatedDeliveryTime;
    private LocalDateTime deliveryTime;
    private boolean merchantDelayed;
    private boolean deliveryDelayed;
    private String cancelReason;
    private String abnormalReason;
    private String responsibleParty;
    private int dispatchPriority;
    private int dispatchWeight;
    private int dispatchCount;
    private boolean locked;
    private String lockedBy;
    private LocalDateTime lockTime;

    public Order() {
        this.id = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        this.createTime = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
        this.dispatchPriority = 0;
        this.dispatchWeight = 1;
        this.dispatchCount = 0;
    }
}
