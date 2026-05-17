package com.delivery.service;

import com.delivery.entity.*;
import com.delivery.store.DataStore;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DispatchService {

    public List<Map<String, Object>> calculateDispatchPriority(Order order) {
        List<Rider> availableRiders = DataStore.getAvailableRiders();
        List<Map<String, Object>> riderScores = new ArrayList<>();

        for (Rider rider : availableRiders) {
            double distance = rider.getCurrentLocation().distanceTo(order.getMerchantLocation());
            double distanceScore = Math.max(0, 10 - distance);
            double loadScore = (1 - (double) rider.getCurrentLoad() / rider.getMaxLoad()) * 10;
            double ratingScore = rider.getRating() * 2;
            double onTimeRateScore = rider.getOnTimeRate() / 10;
            double totalScore = (distanceScore * 0.4 + loadScore * 0.3 + ratingScore * 0.15 + onTimeRateScore * 0.15) * order.getDispatchWeight();

            Map<String, Object> scoreMap = new HashMap<>();
            scoreMap.put("rider", rider);
            scoreMap.put("distance", distance);
            scoreMap.put("score", totalScore);
            riderScores.add(scoreMap);
        }

        riderScores.sort((a, b) -> Double.compare((Double) b.get("score"), (Double) a.get("score")));
        return riderScores;
    }

    public boolean dispatchOrder(String orderId) {
        Order order = DataStore.orders.get(orderId);
        if (order == null || order.getStatus() != OrderStatus.PENDING) {
            return false;
        }

        List<Map<String, Object>> riderScores = calculateDispatchPriority(order);
        if (riderScores.isEmpty()) {
            order.setDispatchCount(order.getDispatchCount() + 1);
            return false;
        }

        Rider bestRider = (Rider) riderScores.get(0).get("rider");
        order.setRiderId(bestRider.getId());
        order.setRiderName(bestRider.getName());
        order.setStatus(OrderStatus.ASSIGNED);
        order.setAssignTime(LocalDateTime.now());
        order.setDispatchCount(order.getDispatchCount() + 1);

        Merchant merchant = DataStore.merchants.get(order.getMerchantId());
        if (merchant != null) {
            order.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(merchant.getAvgPrepareTime() + (long) (order.getDistance() * 5)));
        }

        return true;
    }

    public void dispatchAllPendingOrders() {
        List<Order> pendingOrders = DataStore.getOrdersByStatus(OrderStatus.PENDING);
        for (Order order : pendingOrders) {
            dispatchOrder(order.getId());
        }
    }
}
