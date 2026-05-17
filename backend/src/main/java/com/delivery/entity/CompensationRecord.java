package com.delivery.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CompensationRecord {
    private String id;
    private String orderId;
    private String userId;
    private String userName;
    private String riderId;
    private String riderName;
    private double amount;
    private String reason;
    private String status;
    private LocalDateTime createTime;

    public CompensationRecord() {
        this.id = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        this.createTime = LocalDateTime.now();
        this.status = "已发放";
    }
}
