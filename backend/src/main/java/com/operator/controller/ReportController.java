package com.operator.controller;

import com.operator.dto.Result;
import com.operator.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
@CrossOrigin
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    @GetMapping("/package")
    public Result<Map<String, Object>> getPackageReport(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            List<Map<String, Object>> userCount = reportService.getPackageReport(startTime, endTime);
            List<Map<String, Object>> changeHistory = reportService.getPackageChangeHistory(startTime, endTime);
            
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("userCount", userCount);
            result.put("changeHistory", changeHistory);
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/sales")
    public Result<Map<String, Object>> getSalesReport(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            Map<String, Object> result = reportService.getSalesReport(startTime, endTime);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/finance")
    public Result<Map<String, Object>> getFinanceReport(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            Map<String, Object> result = reportService.getFinanceReport(startTime, endTime);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
