<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center;">
        <h3>手机套餐报表</h3>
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
    <el-tabs v-model="activeTab">
      <el-tab-pane label="套餐用户统计" name="userCount">
        <div ref="userCountChart" style="width: 100%; height: 400px;"></div>
      </el-tab-pane>
      <el-tab-pane label="套餐变更历史" name="changeHistory">
        <el-table :data="changeHistory" style="width: 100%">
          <el-table-column prop="changeTime" label="变更时间" width="180" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="phoneNumber" label="手机号" width="130" />
          <el-table-column prop="oldPackageName" label="原套餐" />
          <el-table-column prop="newPackageName" label="新套餐" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { reportApi } from '../api'
import * as echarts from 'echarts'

const dateRange = ref(null)
const activeTab = ref('userCount')
const userCountChart = ref(null)
const changeHistory = ref([])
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
    
    const res = await reportApi.getPackageReport(params)
    if (res.code === 200) {
      const userCount = res.data.userCount || []
      changeHistory.value = res.data.changeHistory || []
      
      if (chartInstance) {
        chartInstance.dispose()
      }
      
      await nextTick()
      if (userCountChart.value) {
        chartInstance = echarts.init(userCountChart.value)
        const option = {
          title: {
            text: '各套餐用户数量统计',
            left: 'center'
          },
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            }
          },
          xAxis: {
            type: 'category',
            data: userCount.map(item => item.packageName)
          },
          yAxis: {
            type: 'value'
          },
          series: [{
            name: '用户数',
            type: 'bar',
            data: userCount.map(item => item.userCount)
          }]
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
