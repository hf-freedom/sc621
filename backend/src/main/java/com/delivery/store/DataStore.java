package com.delivery.store;

import com.delivery.entity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DataStore {
    public static final Map<String, Order> orders = new ConcurrentHashMap<>();
    public static final Map<String, Rider> riders = new ConcurrentHashMap<>();
    public static final Map<String, Merchant> merchants = new ConcurrentHashMap<>();
    public static final Map<String, CompensationRecord> compensationRecords = new ConcurrentHashMap<>();
    public static final Map<String, RiderReminder> riderReminders = new ConcurrentHashMap<>();

    static {
        initMockData();
    }

    private static void initMockData() {
        Rider rider1 = new Rider();
        rider1.setName("张师傅");
        rider1.setPhone("13800138001");
        rider1.setCurrentLocation(new Location(39.9042, 116.4074));
        rider1.setRating(4.8);
        rider1.setOnTimeRate(95.0);
        riders.put(rider1.getId(), rider1);

        Rider rider2 = new Rider();
        rider2.setName("李师傅");
        rider2.setPhone("13800138002");
        rider2.setCurrentLocation(new Location(39.9142, 116.4174));
        rider2.setRating(4.9);
        rider2.setOnTimeRate(98.0);
        riders.put(rider2.getId(), rider2);

        Rider rider3 = new Rider();
        rider3.setName("王师傅");
        rider3.setPhone("13800138003");
        rider3.setCurrentLocation(new Location(39.9242, 116.4274));
        rider3.setRating(4.7);
        rider3.setOnTimeRate(92.0);
        riders.put(rider3.getId(), rider3);

        Merchant merchant1 = new Merchant();
        merchant1.setName("肯德基(王府井店)");
        merchant1.setLocation(new Location(39.9082, 116.4054));
        merchants.put(merchant1.getId(), merchant1);

        Merchant merchant2 = new Merchant();
        merchant2.setName("麦当劳(西单店)");
        merchant2.setLocation(new Location(39.9152, 116.3834));
        merchants.put(merchant2.getId(), merchant2);

        Merchant merchant3 = new Merchant();
        merchant3.setName("必胜客(三里屯店)");
        merchant3.setLocation(new Location(39.9322, 116.4454));
        merchants.put(merchant3.getId(), merchant3);
    }

    public static List<Order> getOrdersByStatus(OrderStatus status) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders.values()) {
            if (order.getStatus() == status) {
                result.add(order);
            }
        }
        return result;
    }

    public static List<Rider> getAvailableRiders() {
        List<Rider> result = new ArrayList<>();
        for (Rider rider : riders.values()) {
            if (rider.getStatus() == RiderStatus.ONLINE && rider.getCurrentLoad() < rider.getMaxLoad()) {
                result.add(rider);
            }
        }
        return result;
    }
}
