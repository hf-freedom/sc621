package com.delivery.entity;

import lombok.Data;

import java.util.UUID;

@Data
public class Merchant {
    private String id;
    private String name;
    private Location location;
    private int totalOrders;
    private int onTimePrepared;
    private double onTimeRate;
    private int avgPrepareTime;

    public Merchant() {
        this.id = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        this.totalOrders = 0;
        this.onTimePrepared = 0;
        this.onTimeRate = 100.0;
        this.avgPrepareTime = 15;
    }
}
