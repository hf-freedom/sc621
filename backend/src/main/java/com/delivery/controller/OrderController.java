package com.delivery.controller;

import com.delivery.entity.Order;
import com.delivery.service.DispatchService;
import com.delivery.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private DispatchService dispatchService;

    @PostMapping
    public Map<String, Object> createOrder(@RequestBody Map<String, Object> orderData) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderService.createOrder(orderData);
            List<Map<String, Object>> priorities = dispatchService.calculateDispatchPriority(order);
            result.put("success", true);
            result.put("data", order);
            result.put("priorities", priorities);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping
    public Map<String, Object> getAllOrders() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Order> orders = orderService.getAllOrders();
            result.put("success", true);
            result.put("data", orders);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/{orderId}")
    public Map<String, Object> getOrderById(@PathVariable String orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderService.getOrderById(orderId);
            result.put("success", true);
            result.put("data", order);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/{orderId}/lock")
    public Map<String, Object> lockOrder(@PathVariable String orderId, @RequestBody Map<String, String> body) {
        Map<String, Object> result = new HashMap<>();
        try {
            String riderId = body.get("riderId");
            boolean success = orderService.lockOrder(orderId, riderId);
            result.put("success", success);
            if (success) {
                result.put("message", "订单锁定成功，请在30秒内确认接单");
                result.put("data", DataStore.orders.get(orderId));
            } else {
                result.put("message", "订单锁定失败，可能已被其他骑手锁定");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/{orderId}/unlock")
    public Map<String, Object> unlockOrder(@PathVariable String orderId, @RequestBody Map<String, String> body) {
        Map<String, Object> result = new HashMap<>();
        try {
            String riderId = body.get("riderId");
            boolean success = orderService.unlockOrder(orderId, riderId);
            result.put("success", success);
            result.put("message", success ? "订单解锁成功" : "订单解锁失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/{orderId}/accept")
    public Map<String, Object> acceptOrder(@PathVariable String orderId, @RequestBody Map<String, String> body) {
        Map<String, Object> result = new HashMap<>();
        try {
            String riderId = body.get("riderId");
            boolean success = orderService.acceptOrder(orderId, riderId);
            result.put("success", success);
            if (success) {
                result.put("message", "接单成功");
                result.put("data", DataStore.orders.get(orderId));
            } else {
                result.put("message", "接单失败，请先锁定订单");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/{orderId}/pickup")
    public Map<String, Object> pickUpOrder(@PathVariable String orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = orderService.pickUpOrder(orderId);
            result.put("success", success);
            result.put("message", success ? "取餐成功" : "取餐失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/{orderId}/deliver")
    public Map<String, Object> deliverOrder(@PathVariable String orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = orderService.deliverOrder(orderId);
            result.put("success", success);
            result.put("message", success ? "送达成功" : "送达失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/{orderId}/cancel")
    public Map<String, Object> cancelOrder(@PathVariable String orderId, @RequestBody Map<String, String> body) {
        Map<String, Object> result = new HashMap<>();
        try {
            String reason = body.get("reason");
            boolean success = orderService.cancelOrderByRider(orderId, reason);
            result.put("success", success);
            result.put("message", success ? "取消成功" : "取消失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/{orderId}/abnormal")
    public Map<String, Object> handleAbnormalOrder(@PathVariable String orderId, @RequestBody Map<String, String> body) {
        Map<String, Object> result = new HashMap<>();
        try {
            String reason = body.get("reason");
            String responsibleParty = body.get("responsibleParty");
            boolean success = orderService.handleAbnormalOrder(orderId, reason, responsibleParty);
            result.put("success", success);
            result.put("message", success ? "异常处理成功" : "异常处理失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/{orderId}/dispatch-priority")
    public Map<String, Object> getDispatchPriority(@PathVariable String orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderService.getOrderById(orderId);
            if (order != null) {
                List<Map<String, Object>> priorities = dispatchService.calculateDispatchPriority(order);
                result.put("success", true);
                result.put("data", priorities);
            } else {
                result.put("success", false);
                result.put("message", "订单不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/compensations")
    public Map<String, Object> getAllCompensations() {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("success", true);
            result.put("data", orderService.getAllCompensationRecords());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/reminders")
    public Map<String, Object> getAllReminders() {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("success", true);
            result.put("data", orderService.getAllRiderReminders());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/riders/{riderId}/reminders")
    public Map<String, Object> getRiderReminders(@PathVariable String riderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("success", true);
            result.put("data", orderService.getRiderRemindersByRiderId(riderId));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}
