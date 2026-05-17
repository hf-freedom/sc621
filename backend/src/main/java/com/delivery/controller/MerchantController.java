package com.delivery.controller;

import com.delivery.entity.Merchant;
import com.delivery.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/merchants")
@CrossOrigin(origins = "*")
public class MerchantController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping
    public Map<String, Object> getAllMerchants() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Merchant> merchants = statisticsService.getAllMerchants();
            result.put("success", true);
            result.put("data", merchants);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}
