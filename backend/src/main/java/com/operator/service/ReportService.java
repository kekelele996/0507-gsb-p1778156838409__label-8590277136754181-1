package com.operator.service;

import com.operator.mapper.ReportMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReportService {
    
    @Autowired
    private ReportMapper reportMapper;
    
    public List<Map<String, Object>> getPackageReport(String startTime, String endTime) {
        return reportMapper.getPackageUserCount(startTime, endTime);
    }
    
    public List<Map<String, Object>> getPackageChangeHistory(String startTime, String endTime) {
        return reportMapper.getPackageChangeHistory(startTime, endTime);
    }
    
    public Map<String, Object> getSalesReport(String startTime, String endTime) {
        return reportMapper.getSalesStatistics(startTime, endTime);
    }
    
    public Map<String, Object> getFinanceReport(String startTime, String endTime) {
        Map<String, Object> income = reportMapper.getIncomeSummary(startTime, endTime);
        Map<String, Object> expense = reportMapper.getExpenseSummary(startTime, endTime);
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("income", income);
        result.put("expense", expense);
        
        Double totalIncome = ((Number) income.get("totalIncome")).doubleValue();
        Double totalExpense = ((Number) expense.get("totalExpense")).doubleValue();
        result.put("profit", totalIncome - totalExpense);
        
        return result;
    }
}
