<template>
  <div class="dashboard-container">
    <el-row :gutter="24">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon">📊</div>
          <div class="stat-number">{{ deviceStats.total }}</div>
          <div class="stat-label">总设备数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-card-success">
          <div class="stat-icon">✅</div>
          <div class="stat-number">{{ deviceStats.online }}</div>
          <div class="stat-label">在线设备</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-card-danger">
          <div class="stat-icon">⚠️</div>
          <div class="stat-number">{{ alarmStats.today }}</div>
          <div class="stat-label">今日告警</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-card-warning">
          <div class="stat-icon">⚡</div>
          <div class="stat-number">{{ energyStats.total }}</div>
          <div class="stat-label">总能耗 (kWh)</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>建筑用电占比</span>
          </template>
          <div ref="pieChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>实时功率趋势</span>
              <el-select v-model="selectedDeviceId" placeholder="选择设备" size="small" style="width: 200px;" @change="onDeviceChange">
                <el-option v-for="device in deviceList" :key="device.id" :label="device.name" :value="device.id" />
              </el-select>
            </div>
          </template>
          <div ref="lineChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最新告警列表 -->
    <el-row style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>最新告警记录</span>
          </template>
          <el-table :data="latestAlarms" stripe style="width: 100%" max-height="300">
            <el-table-column prop="device.name" label="设备名称" width="180" />
            <el-table-column prop="alarmType" label="告警类型" width="120">
              <template #default="scope">
                <el-tag :type="scope.row.alarmType === 'POWER_OVERLOAD' ? 'danger' : 'warning'">
                  {{ scope.row.alarmType === 'POWER_OVERLOAD' ? '功率超限' : '电压不稳' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="alarmValue" label="告警数值" width="100" />
            <el-table-column prop="detail" label="告警详情" />
            <el-table-column prop="triggerTime" label="触发时间" width="180">
              <template #default="scope">
                {{ new Date(scope.row.triggerTime).toLocaleString() }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, reactive } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'

const pieChartRef = ref(null)
const lineChartRef = ref(null)

const deviceStats = reactive({ total: 0, online: 0 })
const alarmStats = reactive({ today: 0 })
const energyStats = reactive({ total: 0 })
const latestAlarms = ref([])

const deviceList = ref([])
const selectedDeviceId = ref(null)
let refreshInterval = null
let lastDataJson = ''

onMounted(async () => {
  initCharts()
  await fetchStats()
  startRealTimeRefresh()
})

onUnmounted(() => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
    refreshInterval = null
  }
})

const fetchStats = async () => {
  try {
    const devices = await request.get('/devices')
    deviceStats.total = devices.length
    deviceStats.online = devices.filter(d => d.status === 'ONLINE').length
    
    // Store device list for dropdown
    deviceList.value = devices
    
    // Set initial selected device
    if (devices.length > 0 && !selectedDeviceId.value) {
      selectedDeviceId.value = devices[0].id
    }
    
    // Fetch alarms and display latest 10
    const alarms = await request.get('/alarms')
    alarmStats.today = alarms.length
    // Sort by triggerTime descending and take latest 10
    latestAlarms.value = [...alarms].sort((a, b) => new Date(b.triggerTime) - new Date(a.triggerTime)).slice(0, 10)
    
    // Real energy stats
    try {
      const usageStats = await request.get('/energy-data/stats/building-usage')
      if (usageStats && usageStats.length > 0) {
        // Calculate total energy from usageStats
        let totalEnergy = 0
        const pieData = usageStats.map(item => {
          totalEnergy += item.value
          return { value: parseFloat(item.value.toFixed(2)), name: item.name }
        })
        energyStats.total = totalEnergy.toFixed(2)
        
        // Update Pie Chart Data
        updatePieChart(pieData)
      }
    } catch (e) {
      console.error('Failed to fetch usage stats', e)
    }

    // Initial chart data for selected device
    await fetchDeviceTrendData()

  } catch (e) {
    console.error(e)
  }
}

const fetchDeviceTrendData = async () => {
  if (!selectedDeviceId.value) return
  
  const device = deviceList.value.find(d => d.id === selectedDeviceId.value)
  if (!device) return
  
  try {
    const trendData = await request.get(`/energy-data/latest/${selectedDeviceId.value}`)
    if (trendData && trendData.length > 0) {
      // Sort by time ascending
      const sorted = [...trendData].sort((a, b) => new Date(a.timestamp) - new Date(b.timestamp))
      const values = sorted.map(d => d.power)
      
      // Only update if data actually changed
      const currentDataJson = JSON.stringify(values)
      if (currentDataJson === lastDataJson) {
        return // Data unchanged, skip update
      }
      lastDataJson = currentDataJson
      
      const times = sorted.map(d => new Date(d.timestamp).toLocaleTimeString())
      updateLineChart(times, values, device.name)
    }
  } catch (e) {
    console.error('Failed to fetch trend data', e)
  }
}

const onDeviceChange = () => {
  lastDataJson = '' // Reset to force update on device change
  fetchDeviceTrendData()
}

const startRealTimeRefresh = () => {
  refreshInterval = setInterval(() => {
    fetchDeviceTrendData()
  }, 500)
}

let pieChartInstance = null
let lineChartInstance = null

const initCharts = () => {
  // Pie Chart
  pieChartInstance = echarts.init(pieChartRef.value)
  const pieOption = {
    tooltip: { trigger: 'item' },
    legend: { bottom: '0%' },
    series: [
      {
        name: '用电占比',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: false, position: 'center' },
        emphasis: {
          label: { show: true, fontSize: 20, fontWeight: 'bold' }
        },
        data: [] // Initial empty
      }
    ]
  }
  pieChartInstance.setOption(pieOption)

  // Line Chart
  lineChartInstance = echarts.init(lineChartRef.value)
  const lineOption = {
    title: { text: '实时功率趋势' },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: [] // Empty initial
    },
    yAxis: { type: 'value', name: '功率 (W)' },
    series: [
      {
        data: [], // Empty initial
        type: 'line',
        smooth: true,
        areaStyle: {}
      }
    ]
  }
  lineChartInstance.setOption(lineOption)
  
  // Responsive resize
  window.addEventListener('resize', () => {
    pieChartInstance && pieChartInstance.resize()
    lineChartInstance && lineChartInstance.resize()
  })
}

const updatePieChart = (data) => {
  if (pieChartInstance) {
    pieChartInstance.setOption({
      series: [{ data: data }]
    })
  }
}

const updateLineChart = (times, values, deviceName) => {
  if (lineChartInstance) {
    lineChartInstance.setOption({
      title: { text: `实时功率趋势 (${deviceName})` },
      xAxis: { data: times },
      series: [{ data: values }]
    })
  }
}
</script>

<style scoped>
.dashboard-container {
  min-height: calc(100vh - 120px);
}
.stat-card {
  border-radius: 10px;
  border: none;
  border-left: 4px solid #2563eb;
  overflow: hidden;
  transition: transform 0.2s, box-shadow 0.2s;
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}
.stat-card-success { border-left-color: #22c55e; }
.stat-card-danger { border-left-color: #ef4444; }
.stat-card-warning { border-left-color: #f59e0b; }
:deep(.stat-card .el-card__body) {
  padding: 20px 24px;
  text-align: center;
}
.stat-icon {
  font-size: 28px;
  margin-bottom: 8px;
}
.stat-number {
  font-size: 32px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 6px;
}
.stat-label {
  font-size: 13px;
  color: #64748b;
  letter-spacing: 1px;
}

:deep(.el-card) {
  border-radius: 10px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  background: #ffffff;
}
:deep(.el-card__header) {
  background: #ffffff;
  border-bottom: 1px solid #e2e8f0;
  color: #1e293b;
  font-weight: 600;
  font-size: 15px;
}
:deep(.el-table) {
  background: #ffffff;
  --el-table-border-color: #e2e8f0;
  --el-table-header-bg-color: #f8fafc;
  --el-table-header-text-color: #1e293b;
  --el-table-row-hover-bg-color: #f1f5f9;
  --el-table-tr-bg-color: #ffffff;
  --el-table-text-color: #334155;
}
:deep(.el-table__row--striped td) {
  background-color: #f8fafc !important;
}
:deep(.el-table tr) {
  background: #ffffff;
}
:deep(.el-table th.el-table__cell) {
  background: #f8fafc;
  font-weight: 600;
}
:deep(.el-tag--danger) {
  background: #ef4444;
  border-color: #ef4444;
  color: #ffffff;
}
:deep(.el-tag--warning) {
  background: #f59e0b;
  border-color: #f59e0b;
  color: #ffffff;
}
</style>
