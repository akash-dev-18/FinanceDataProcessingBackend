package com.finance.data.processing.backend.controller;


import com.finance.data.processing.backend.service.RecordService;
import com.finance.data.processing.backend.dto.response.CategorySummaryResponse;
import com.finance.data.processing.backend.dto.response.RecordResponse;
import com.finance.data.processing.backend.dto.response.SummaryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final RecordService service;

    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @GetMapping("/summary")
    public ResponseEntity<SummaryResponse> getSummary() {
        return ResponseEntity.ok(service.getSummary());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @GetMapping("/category")
    public ResponseEntity<List<CategorySummaryResponse>> getCategorySummary() {
        return ResponseEntity.ok(service.getCategorySummary());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @GetMapping("/recent")
    public ResponseEntity<List<RecordResponse>> getRecent() {
        return ResponseEntity.ok(service.getRecent());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @GetMapping("/monthly-trends")
    public ResponseEntity<Map<Integer, Double>> getMonthlyTrends() {
        return ResponseEntity.ok(service.getMonthlyTrends());
    }
}