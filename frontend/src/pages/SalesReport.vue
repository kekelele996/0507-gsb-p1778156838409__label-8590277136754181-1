<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center;">
        <h3>销售报表</h3>
        <div style="display: flex; align-items: center;">
          <span style="margin-right: 10px; font-size: 14px; color: #606266;">日期范围：</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始"
            end-placeholder="结束"
            style="width: 250px"
            @change="handleDateChange"
          />
        </div>
      </div>
    </template>
    <div ref="salesChart" style="width: 100%; height: 400px;"></div>
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="6">
        <el-statistic title="开卡数量" :value="statistics.openCardCount || 0" />
      </el-col>
      <el-col :span="6">
        <el-statistic title="销卡数量" :value="statistics.cancelCardCount || 0" />
      </el-col>
      <el-col :span="6">
        <el-statistic title="套餐变更数量" :value="statistics.changePackageCount || 0" />
      </el-col>
      <el-col :span="6">
        <el-statistic title="宽带办理数量" :value="statistics.broadbandCount || 0" />
      </el-col>
    </el-row>
  </el-card>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { reportApi } from '../api'
import * as echarts from 'echarts'

const dateRange = ref(null)
const salesChart = ref(null)
const statistics = ref({})
let chartInstance = null

const formatDate = (date) => {
  if (!date) return null
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const handleDateChange = () => {
  loadData()
}

const loadData = async () => {
  try {
    const params = {}
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = formatDate(dateRange.value[0])
      params.endTime = formatDate(dateRange.value[1])
    }
    
    const res = await reportApi.getSalesReport(params)
    if (res.code === 200) {
      statistics.value = res.data || {}
      
      if (chartInstance) {
        chartInstance.dispose()
      }
      
      await nextTick()
      if (salesChart.value) {
        chartInstance = echarts.init(salesChart.value)
        const option = {
          title: {
            text: '销售数据统计',
            left: 'center'
          },
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['开卡', '销卡', '套餐变更', '宽带办理'],
            top: 30
          },
          xAxis: {
            type: 'category',
            data: ['开卡', '销卡', '套餐变更', '宽带办理']
          },
          yAxis: {
            type: 'value'
          },
          series: [
            {
              name: '数量',
              type: 'bar',
              data: [
                statistics.value.openCardCount || 0,
                statistics.value.cancelCardCount || 0,
                statistics.value.changePackageCount || 0,
                statistics.value.broadbandCount || 0
              ]
            }
          ]
        }
        chartInstance.setOption(option)
      }
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

onMounted(() => {
  loadData()
})
</script>
