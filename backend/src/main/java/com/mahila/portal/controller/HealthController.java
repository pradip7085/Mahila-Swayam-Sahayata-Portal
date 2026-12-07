package com.mahila.portal.controller;

import com.mahila.portal.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.ok("Mahila Swayam Sahayata Portal API is running",
                Map.of("status", "UP", "service", "mahila-swayam-sahayata-portal"));
    }
}
