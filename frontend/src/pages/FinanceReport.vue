<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center;">
        <h3>财务报表</h3>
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
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <el-statistic
            title="总收入"
            :value="financeData.income?.totalIncome || 0"
            :precision="2"
            prefix="¥"
          />
          <div style="margin-top: 10px; font-size: 12px; color: #909399;">
            订单数：{{ financeData.income?.orderCount || 0 }}
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <el-statistic
            title="总支出"
            :value="financeData.expense?.totalExpense || 0"
            :precision="2"
            prefix="¥"
          />
          <div style="margin-top: 10px; font-size: 12px; color: #909399;">
            支出项：{{ financeData.expense?.expenseCount || 0 }}
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <el-statistic
            title="净利润"
            :value="financeData.profit || 0"
            :precision="2"
            prefix="¥"
            :value-style="financeData.profit >= 0 ? { color: '#3f8600' } : { color: '#cf1322' }"
          />
        </el-card>
      </el-col>
    </el-row>
    <div ref="financeChart" style="width: 100%; height: 400px; margin-top: 20px;"></div>
  </el-card>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { reportApi } from '../api'
import * as echarts from 'echarts'

const dateRange = ref(null)
const financeChart = ref(null)
const financeData = ref({})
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
    
    const res = await reportApi.getFinanceReport(params)
    if (res.code === 200) {
      financeData.value = res.data || {}
      
      if (chartInstance) {
        chartInstance.dispose()
      }
      
      await nextTick()
      if (financeChart.value) {
        chartInstance = echarts.init(financeChart.value)
        const income = financeData.value.income?.totalIncome || 0
        const expense = financeData.value.expense?.totalExpense || 0
        const profit = financeData.value.profit || 0
        
        const option = {
          title: {
            text: '财务数据对比',
            left: 'center'
          },
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['收入', '支出', '利润'],
            top: 30
          },
          xAxis: {
            type: 'category',
            data: ['收入', '支出', '利润']
          },
          yAxis: {
            type: 'value'
          },
          series: [
            {
              name: '金额',
              type: 'bar',
              data: [income, expense, profit],
              itemStyle: {
                color: function(params) {
                  const colors = ['#409eff', '#f56c6c', profit >= 0 ? '#67c23a' : '#f56c6c']
                  return colors[params.dataIndex]
                }
              }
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
