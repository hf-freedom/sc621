package com.delivery.controller;

import com.delivery.entity.Rider;
import com.delivery.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/riders")
@CrossOrigin(origins = "*")
public class RiderController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping
    public Map<String, Object> getAllRiders() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Rider> riders = statisticsService.getAllRiders();
            result.put("success", true);
            result.put("data", riders);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}
