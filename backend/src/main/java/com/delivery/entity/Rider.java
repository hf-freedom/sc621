package com.delivery.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class Rider {
    private String id;
    private String name;
    private String phone;
    private RiderStatus status;
    private Location currentLocation;
    private int currentLoad;
    private int maxLoad;
    private double rating;
    private int totalOrders;
    private int onTimeOrders;
    private double onTimeRate;
    private LocalDateTime lastActiveTime;

    public Rider() {
        this.id = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        this.status = RiderStatus.ONLINE;
        this.currentLoad = 0;
        this.maxLoad = 5;
        this.rating = 5.0;
        this.totalOrders = 0;
        this.onTimeOrders = 0;
        this.onTimeRate = 100.0;
        this.lastActiveTime = LocalDateTime.now();
    }
}
