package com.delivery.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class RiderReminder {
    private String id;
    private String orderId;
    private String riderId;
    private String riderName;
    private String type;
    private String content;
    private boolean read;
    private LocalDateTime createTime;

    public RiderReminder() {
        this.id = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        this.createTime = LocalDateTime.now();
        this.read = false;
    }
}
