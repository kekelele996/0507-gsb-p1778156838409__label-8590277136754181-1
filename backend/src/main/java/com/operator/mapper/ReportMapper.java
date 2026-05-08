package com.operator.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ReportMapper {
    // 手机套餐报表：各套餐用户数
    List<Map<String, Object>> getPackageUserCount(@Param("startTime") String startTime, @Param("endTime") String endTime);
    
    // 手机套餐报表：套餐变更历史
    List<Map<String, Object>> getPackageChangeHistory(@Param("startTime") String startTime, @Param("endTime") String endTime);
    
    // 销售报表：开卡数、销卡数、套餐变更数、宽带办理数
    Map<String, Object> getSalesStatistics(@Param("startTime") String startTime, @Param("endTime") String endTime);
    
    // 财务报表：收入汇总
    Map<String, Object> getIncomeSummary(@Param("startTime") String startTime, @Param("endTime") String endTime);
    
    // 财务报表：支出汇总（简化处理，实际需要支出表）
    Map<String, Object> getExpenseSummary(@Param("startTime") String startTime, @Param("endTime") String endTime);
}
