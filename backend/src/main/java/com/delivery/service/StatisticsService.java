package com.delivery.service;

import com.delivery.entity.Merchant;
import com.delivery.entity.Order;
import com.delivery.entity.Rider;
import com.delivery.store.DataStore;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    public void updateRiderStatistics(String riderId, boolean onTime) {
        Rider rider = DataStore.riders.get(riderId);
        if (rider != null) {
            rider.setTotalOrders(rider.getTotalOrders() + 1);
            if (onTime) {
                rider.setOnTimeOrders(rider.getOnTimeOrders() + 1);
            }
            rider.setOnTimeRate((double) rider.getOnTimeOrders() / rider.getTotalOrders() * 100);
        }
    }

    public void updateMerchantStatistics(String merchantId, boolean onTime) {
        Merchant merchant = DataStore.merchants.get(merchantId);
        if (merchant != null) {
            merchant.setTotalOrders(merchant.getTotalOrders() + 1);
            if (onTime) {
                merchant.setOnTimePrepared(merchant.getOnTimePrepared() + 1);
            }
            merchant.setOnTimeRate((double) merchant.getOnTimePrepared() / merchant.getTotalOrders() * 100);
        }
    }

    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        List<Order> orders = getAllOrders();
        int totalOrders = orders.size();
        int abnormalOrders = 0;
        int delayedOrders = 0;

        for (Order order : orders) {
            if (order.getStatus().name().equals("ABNORMAL")) {
                abnormalOrders++;
            }
            if (order.isMerchantDelayed() || order.isDeliveryDelayed()) {
                delayedOrders++;
            }
        }

        stats.put("totalOrders", totalOrders);
        stats.put("abnormalOrders", abnormalOrders);
        stats.put("delayedOrders", delayedOrders);
        stats.put("abnormalRate", totalOrders > 0 ? (double) abnormalOrders / totalOrders * 100 : 0);

        List<Rider> riders = getAllRiders();
        double avgRiderOnTimeRate = riders.stream()
                .mapToDouble(Rider::getOnTimeRate)
                .average()
                .orElse(0.0);
        stats.put("avgRiderOnTimeRate", avgRiderOnTimeRate);

        List<Merchant> merchants = getAllMerchants();
        double avgMerchantOnTimeRate = merchants.stream()
                .mapToDouble(Merchant::getOnTimeRate)
                .average()
                .orElse(0.0);
        stats.put("avgMerchantOnTimeRate", avgMerchantOnTimeRate);

        return stats;
    }

    public List<Rider> getAllRiders() {
        return new java.util.ArrayList<>(DataStore.riders.values());
    }

    public List<Merchant> getAllMerchants() {
        return new java.util.ArrayList<>(DataStore.merchants.values());
    }

    public List<Order> getAllOrders() {
        return new java.util.ArrayList<>(DataStore.orders.values());
    }
}
