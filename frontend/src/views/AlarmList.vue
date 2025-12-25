<template>
  <div class="alarm-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>历史告警记录</span>
          <div class="filter-box">
            <el-button type="primary" @click="fetchAlarms">刷新列表</el-button>
            <el-select v-model="searchField" style="width: 100px; margin-left: 10px;">
              <el-option label="全部" value="all" />
              <el-option label="记录ID" value="recordId" />
              <el-option label="设备ID" value="deviceId" />
              <el-option label="设备名称" value="deviceName" />
              <el-option label="设备SN" value="deviceSn" />
            </el-select>
            <el-input 
              v-model="searchKeyword" 
              placeholder="输入搜索内容" 
              style="width: 200px; margin-left: 10px; margin-right: 10px;"
              clearable
              @clear="clearSearch"
              @keyup.enter="handleSearch"
            />
            <el-button type="success" @click="handleSearch">查询</el-button>
          </div>
        </div>
      </template>

      <el-table :data="paginatedAlarms" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="记录ID" min-width="5%" />
        <el-table-column prop="device.id" label="设备ID" min-width="5%" />
        <el-table-column prop="device.name" label="设备名称" min-width="10%" />
        <el-table-column prop="device.sn" label="设备SN" min-width="13%" />
        <el-table-column prop="alarmType" label="告警类型" min-width="8%">
          <template #default="scope">
            <el-tag :type="scope.row.alarmType === 'POWER_OVERLOAD' ? 'danger' : 'warning'">
              {{ formatType(scope.row.alarmType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="alarmValue" label="告警数值" min-width="8%" />
        <el-table-column prop="detail" label="告警详情" min-width="34%" />
        <el-table-column prop="triggerTime" label="触发时间" min-width="15%">
          <template #default="scope">
            {{ new Date(scope.row.triggerTime).toLocaleString() }}
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="alarms.length"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 16px; justify-content: flex-end;"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const alarms = ref([])
const allAlarms = ref([])
const loading = ref(false)
const searchField = ref('all')
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(20)

const paginatedAlarms = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return alarms.value.slice(start, end)
})

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val) => {
  currentPage.value = val
}

onMounted(() => {
  fetchAlarms()
})

const fetchAlarms = async () => {
  loading.value = true
  try {
    const res = await request.get('/alarms')
    // Sort by triggerTime descending (latest first)
    const sorted = res.sort((a, b) => new Date(b.triggerTime) - new Date(a.triggerTime))
    allAlarms.value = sorted
    alarms.value = sorted
    currentPage.value = 1
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  const keyword = searchKeyword.value.trim()
  
  if (!keyword) {
    alarms.value = allAlarms.value
    currentPage.value = 1
    return
  }
  
  const keywordLower = keyword.toLowerCase()
  const field = searchField.value
  
  alarms.value = allAlarms.value.filter(alarm => {
    const recordId = String(alarm.id || '')
    const deviceId = String(alarm.device?.id || '')
    const deviceName = (alarm.device?.name || '').toLowerCase()
    const deviceSn = (alarm.device?.sn || '').toLowerCase()
    
    if (field === 'all') {
      // 全部: 记录ID/设备ID完全匹配, 名称/SN模糊匹配
      return recordId === keyword ||
             deviceId === keyword ||
             deviceName.includes(keywordLower) ||
             deviceSn.includes(keywordLower)
    } else if (field === 'recordId') {
      return recordId === keyword
    } else if (field === 'deviceId') {
      return deviceId === keyword
    } else if (field === 'deviceName') {
      return deviceName.includes(keywordLower)
    } else if (field === 'deviceSn') {
      return deviceSn.includes(keywordLower)
    }
    return false
  })
  currentPage.value = 1
}

const clearSearch = () => {
  searchKeyword.value = ''
  alarms.value = allAlarms.value
  currentPage.value = 1
}

const formatType = (type) => {
  const map = {
    'POWER_OVERLOAD': '功率超限',
    'VOLTAGE_UNSTABLE': '电压不稳'
  }
  return map[type] || type
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.filter-box {
  display: flex;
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
}
:deep(.el-table) {
  background: #ffffff;
  --el-table-border-color: #e2e8f0;
  --el-table-header-bg-color: #f8fafc;
  --el-table-header-text-color: #1e293b;
  --el-table-row-hover-bg-color: #f1f5f9;
  --el-table-tr-bg-color: #ffffff;
  --el-table-text-color: #334155;
  border-radius: 8px;
  overflow: hidden;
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
:deep(.el-button--primary) {
  background: #2563eb;
  border: none;
  border-radius: 6px;
}
:deep(.el-button--success) {
  background: #22c55e;
  border: none;
  color: #ffffff;
  border-radius: 6px;
}
:deep(.el-button--success:hover) {
  background: #16a34a;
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
.filter-box :deep(.el-select .el-select__wrapper .el-select__selected-item) {
  flex: 1;
  text-align: center;
  padding-right: 0;
}
:deep(.el-input__wrapper) {
  border-radius: 6px;
  background: #ffffff;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
}
:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #cbd5e1 inset;
}
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #2563eb inset;
}
:deep(.el-input__inner) {
  color: #1e293b;
}
:deep(.el-input__inner::placeholder) {
  color: #94a3b8;
}
</style>
