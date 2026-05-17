package com.delivery.service;

import com.delivery.entity.*;
import com.delivery.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderService {

    @Autowired
    private DispatchService dispatchService;

    @Autowired
    private StatisticsService statisticsService;

    public Order createOrder(Map<String, Object> orderData) {
        Order order = new Order();
        order.setUserId((String) orderData.get("userId"));
        order.setUserName((String) orderData.get("userName"));
        order.setMerchantId((String) orderData.get("merchantId"));

        Merchant merchant = DataStore.merchants.get(order.getMerchantId());
        if (merchant != null) {
            order.setMerchantName(merchant.getName());
            order.setMerchantLocation(merchant.getLocation());
        }

        Map<String, Double> userLoc = (Map<String, Double>) orderData.get("userLocation");
        if (userLoc != null) {
            Location location = new Location(userLoc.get("latitude"), userLoc.get("longitude"));
            order.setUserLocation(location);
            order.setDistance(order.getMerchantLocation().distanceTo(location));
        }

        order.setStatus(OrderStatus.MERCHANT_PREPARING);
        DataStore.orders.put(order.getId(), order);

        dispatchService.dispatchOrder(order.getId());
        return order;
    }

    public synchronized boolean lockOrder(String orderId, String riderId) {
        Order order = DataStore.orders.get(orderId);
        Rider rider = DataStore.riders.get(riderId);

        if (order == null || rider == null) {
            return false;
        }

        if (order.isLocked()) {
            return false;
        }

        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.ASSIGNED) {
            return false;
        }

        if (rider.getStatus() != RiderStatus.ONLINE) {
            return false;
        }

        if (rider.getCurrentLoad() >= rider.getMaxLoad()) {
            return false;
        }

        order.setLocked(true);
        order.setLockedBy(riderId);
        order.setLockTime(LocalDateTime.now());
        return true;
    }

    public boolean acceptOrder(String orderId, String riderId) {
        Order order = DataStore.orders.get(orderId);
        Rider rider = DataStore.riders.get(riderId);

        if (order == null || rider == null) {
            return false;
        }

        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.ASSIGNED) {
            return false;
        }

        if (!order.isLocked() || !order.getLockedBy().equals(riderId)) {
            return false;
        }

        if (rider.getCurrentLoad() >= rider.getMaxLoad()) {
            return false;
        }

        order.setStatus(OrderStatus.ACCEPTED);
        order.setAcceptTime(LocalDateTime.now());
        order.setRiderId(riderId);
        order.setRiderName(rider.getName());
        order.setLocked(false);
        order.setLockedBy(null);
        order.setLockTime(null);

        rider.setCurrentLoad(rider.getCurrentLoad() + 1);
        rider.setLastActiveTime(LocalDateTime.now());

        if (rider.getCurrentLoad() >= rider.getMaxLoad()) {
            rider.setStatus(RiderStatus.BUSY);
        }

        return true;
    }

    public boolean unlockOrder(String orderId, String riderId) {
        Order order = DataStore.orders.get(orderId);
        if (order == null) {
            return false;
        }

        if (!order.isLocked() || !order.getLockedBy().equals(riderId)) {
            return false;
        }

        order.setLocked(false);
        order.setLockedBy(null);
        order.setLockTime(null);
        return true;
    }

    public boolean pickUpOrder(String orderId) {
        Order order = DataStore.orders.get(orderId);
        if (order == null || order.getStatus() != OrderStatus.ACCEPTED) {
            return false;
        }

        order.setStatus(OrderStatus.PICKED_UP);
        order.setPickUpTime(LocalDateTime.now());

        int deliveryTimeMinutes = (int) (order.getDistance() * 8);
        order.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(deliveryTimeMinutes));

        return true;
    }

    public boolean deliverOrder(String orderId) {
        Order order = DataStore.orders.get(orderId);
        if (order == null || order.getStatus() != OrderStatus.PICKED_UP) {
            return false;
        }

        order.setStatus(OrderStatus.DELIVERED);
        order.setDeliveryTime(LocalDateTime.now());

        if (order.getEstimatedDeliveryTime() != null &&
                order.getDeliveryTime().isAfter(order.getEstimatedDeliveryTime())) {
            order.setDeliveryDelayed(true);
            createCompensationAndReminder(order);
        }

        Rider rider = DataStore.riders.get(order.getRiderId());
        if (rider != null) {
            rider.setCurrentLoad(rider.getCurrentLoad() - 1);
            rider.setLastActiveTime(LocalDateTime.now());
            if (rider.getCurrentLoad() < rider.getMaxLoad()) {
                rider.setStatus(RiderStatus.ONLINE);
            }
        }

        statisticsService.updateRiderStatistics(order.getRiderId(), !order.isDeliveryDelayed());
        return true;
    }

    private void createCompensationAndReminder(Order order) {
        long delayMinutes = Duration.between(order.getEstimatedDeliveryTime(), order.getDeliveryTime()).toMinutes();
        
        double compensationAmount = Math.min(delayMinutes * 0.5, 20.0);
        
        CompensationRecord compensation = new CompensationRecord();
        compensation.setOrderId(order.getId());
        compensation.setUserId(order.getUserId());
        compensation.setUserName(order.getUserName());
        compensation.setRiderId(order.getRiderId());
        compensation.setRiderName(order.getRiderName());
        compensation.setAmount(compensationAmount);
        compensation.setReason("配送超时" + delayMinutes + "分钟，已为您发放补偿金");
        DataStore.compensationRecords.put(compensation.getId(), compensation);

        RiderReminder reminder = new RiderReminder();
        reminder.setOrderId(order.getId());
        reminder.setRiderId(order.getRiderId());
        reminder.setRiderName(order.getRiderName());
        reminder.setType("配送超时");
        reminder.setContent("订单" + order.getId() + "配送超时" + delayMinutes + "分钟，请注意配送时效，已向用户发放补偿金" + compensationAmount + "元");
        DataStore.riderReminders.put(reminder.getId(), reminder);
    }

    public List<CompensationRecord> getAllCompensationRecords() {
        return new ArrayList<>(DataStore.compensationRecords.values());
    }

    public List<RiderReminder> getAllRiderReminders() {
        return new ArrayList<>(DataStore.riderReminders.values());
    }

    public List<RiderReminder> getRiderRemindersByRiderId(String riderId) {
        List<RiderReminder> result = new ArrayList<>();
        for (RiderReminder reminder : DataStore.riderReminders.values()) {
            if (riderId.equals(reminder.getRiderId())) {
                result.add(reminder);
            }
        }
        return result;
    }

    public boolean cancelOrderByRider(String orderId, String reason) {
        Order order = DataStore.orders.get(orderId);
        if (order == null) {
            return false;
        }

        if (order.getStatus() != OrderStatus.ASSIGNED &&
                order.getStatus() != OrderStatus.ACCEPTED) {
            return false;
        }

        Rider rider = DataStore.riders.get(order.getRiderId());
        if (rider != null) {
            rider.setCurrentLoad(rider.getCurrentLoad() - 1);
            if (rider.getCurrentLoad() < rider.getMaxLoad()) {
                rider.setStatus(RiderStatus.ONLINE);
            }
        }

        order.setStatus(OrderStatus.PENDING);
        order.setRiderId(null);
        order.setRiderName(null);
        order.setAssignTime(null);
        order.setAcceptTime(null);
        order.setCancelReason(reason);

        dispatchService.dispatchOrder(order.getId());
        return true;
    }

    public boolean handleAbnormalOrder(String orderId, String reason, String responsibleParty) {
        Order order = DataStore.orders.get(orderId);
        if (order == null) {
            return false;
        }

        order.setStatus(OrderStatus.ABNORMAL);
        order.setAbnormalReason(reason);
        order.setResponsibleParty(responsibleParty);

        Rider rider = DataStore.riders.get(order.getRiderId());
        if (rider != null) {
            rider.setCurrentLoad(Math.max(0, rider.getCurrentLoad() - 1));
            if (rider.getCurrentLoad() < rider.getMaxLoad()) {
                rider.setStatus(RiderStatus.ONLINE);
            }

            RiderReminder reminder = new RiderReminder();
            reminder.setOrderId(orderId);
            reminder.setRiderId(order.getRiderId());
            reminder.setRiderName(order.getRiderName());
            reminder.setType("异常订单");
            reminder.setContent("订单" + orderId + "被标记为异常，原因: " + reason + "，责任方: " + responsibleParty);
            DataStore.riderReminders.put(reminder.getId(), reminder);
        }

        order.setLocked(false);
        order.setLockedBy(null);
        order.setLockTime(null);

        return true;
    }

    public void checkMerchantDelay() {
        List<Order> preparingOrders = DataStore.getOrdersByStatus(OrderStatus.MERCHANT_PREPARING);
        for (Order order : preparingOrders) {
            Merchant merchant = DataStore.merchants.get(order.getMerchantId());
            if (merchant != null) {
                long minutes = Duration.between(order.getCreateTime(), LocalDateTime.now()).toMinutes();
                if (minutes > merchant.getAvgPrepareTime() + 5) {
                    order.setMerchantDelayed(true);
                    order.setStatus(OrderStatus.MERCHANT_DELAYED);
                    statisticsService.updateMerchantStatistics(order.getMerchantId(), false);
                }
            }
        }
    }

    public void checkDeliveryDelay() {
        List<Order> pickedUpOrders = DataStore.getOrdersByStatus(OrderStatus.PICKED_UP);
        for (Order order : pickedUpOrders) {
            if (order.getEstimatedDeliveryTime() != null &&
                    LocalDateTime.now().isAfter(order.getEstimatedDeliveryTime())) {
                order.setDeliveryDelayed(true);
            }
        }
    }

    public void increaseDispatchWeight() {
        List<Order> pendingOrders = DataStore.getOrdersByStatus(OrderStatus.PENDING);
        for (Order order : pendingOrders) {
            long minutes = Duration.between(order.getCreateTime(), LocalDateTime.now()).toMinutes();
            if (minutes > 3) {
                order.setDispatchWeight(Math.min(5, order.getDispatchWeight() + 1));
            }
        }
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(DataStore.orders.values());
    }

    public Order getOrderById(String orderId) {
        return DataStore.orders.get(orderId);
    }
}
