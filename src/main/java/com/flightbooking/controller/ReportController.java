package com.flightbooking.controller;

import com.flightbooking.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/revenue")
    public Map<String, BigDecimal> revenueByRoute() {
        return reportService.revenueByRoute();
    }

    @GetMapping("/busiest-routes")
    public Map<String, Integer> busiestRoutes(@RequestParam(defaultValue = "3") int limit) {
        return reportService.busiestRoutes(limit);
    }
}
