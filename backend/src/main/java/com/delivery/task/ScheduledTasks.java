package com.delivery.task;

import com.delivery.service.DispatchService;
import com.delivery.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTasks {

    @Autowired
    private DispatchService dispatchService;

    @Autowired
    private OrderService orderService;

    @Scheduled(fixedRate = 10000)
    public void dispatchOrders() {
        dispatchService.dispatchAllPendingOrders();
    }

    @Scheduled(fixedRate = 30000)
    public void checkMerchantDelay() {
        orderService.checkMerchantDelay();
    }

    @Scheduled(fixedRate = 30000)
    public void checkDeliveryDelay() {
        orderService.checkDeliveryDelay();
    }

    @Scheduled(fixedRate = 60000)
    public void increaseDispatchWeight() {
        orderService.increaseDispatchWeight();
    }
}
