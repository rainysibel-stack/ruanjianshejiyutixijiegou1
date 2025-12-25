<template>
  <div class="device-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备列表</span>
          <div>
            <el-button type="primary" @click="fetchDevices">刷新列表</el-button>
            <el-button v-if="isAdmin" type="success" @click="openAddDialog">新增设备</el-button>
          </div>
        </div>
      </template>

      <el-table :data="devices" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="设备名称" min-width="150" />
        <el-table-column prop="sn" label="设备序列号 (SN)" min-width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ONLINE' ? 'success' : 'info'">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ratedPower" label="额定功率 (W)" min-width="120" />
        <el-table-column prop="building.name" label="所属建筑" min-width="150" />
        <el-table-column prop="roomNumber" label="房间号" min-width="100" />
        <el-table-column label="操作" :width="isAdmin ? 260 : 120" fixed="right">
          <template #default="scope">
            <el-button size="small" type="warning" @click="viewData(scope.row)">实时数据</el-button>
            <el-button v-if="isAdmin" size="small" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button v-if="isAdmin" size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Real-time Data Dialog -->
    <el-dialog v-model="dataDialogVisible" title="实时监测数据" width="60%">
      <div v-if="currentDevice">
        <h3>{{ currentDevice.name }} ({{ currentDevice.sn }})</h3>
        <el-descriptions border :column="2" style="margin-bottom: 20px;">
          <el-descriptions-item label="当前电压">{{ latestData.voltage }} V</el-descriptions-item>
          <el-descriptions-item label="当前电流">{{ latestData.current }} A</el-descriptions-item>
          <el-descriptions-item label="实时功率">
            <span :style="{ color: latestData.power > currentDevice.ratedPower ? 'red' : 'green' }">
              {{ latestData.power }} W
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ latestData.timestamp }}</el-descriptions-item>
        </el-descriptions>
        
        <div ref="powerChartRef" style="height: 300px; width: 100%;"></div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="fetchLatestData(currentDevice.id)" :loading="dataLoading">刷新数据</el-button>
          <el-button @click="dataDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- Add/Edit Device Dialog -->
    <el-dialog v-model="editDialogVisible" :title="isEdit ? '编辑设备' : '新增设备'" width="550px">
      <el-form :model="deviceForm" :rules="formRules" ref="formRef" label-width="110px">
        <el-form-item label="设备名称" prop="name">
          <el-input v-model="deviceForm.name" placeholder="请输入设备名称" />
        </el-form-item>
        <el-form-item label="设备序列号" prop="sn">
          <el-input v-model="deviceForm.sn" placeholder="如: METER_XXX_001" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="所属建筑" prop="buildingId">
          <el-select v-model="deviceForm.buildingId" placeholder="请选择所属建筑">
            <el-option 
              v-for="b in buildings" 
              :key="b.id" 
              :label="b.name" 
              :value="b.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="房间号" prop="roomNumber">
          <el-input v-model="deviceForm.roomNumber" placeholder="如: 301" />
        </el-form-item>
        <el-form-item label="额定功率 (W)" prop="ratedPower">
          <el-input-number v-model="deviceForm.ratedPower" :min="100" :max="50000" :step="100" />
        </el-form-item>
        <el-form-item label="设备状态" prop="status">
          <el-select v-model="deviceForm.status" placeholder="请选择设备状态">
            <el-option label="在线" value="ONLINE" />
            <el-option label="离线" value="OFFLINE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'
import * as echarts from 'echarts'

const devices = ref([])
const buildings = ref([])
const loading = ref(false)
const dataDialogVisible = ref(false)
const editDialogVisible = ref(false)
const currentDevice = ref(null)
const latestData = ref({})
const dataLoading = ref(false)
const powerChartRef = ref(null)
const isEdit = ref(false)
const editId = ref(null)
const submitLoading = ref(false)
const formRef = ref(null)
let chartInstance = null

const isAdmin = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'ROLE_ADMIN'
})

const deviceForm = reactive({
  name: '',
  sn: '',
  buildingId: null,
  roomNumber: '',
  ratedPower: 1000,
  status: 'ONLINE'
})

const formRules = {
  name: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  sn: [{ required: true, message: '请输入设备序列号', trigger: 'blur' }],
  buildingId: [{ required: true, message: '请选择所属建筑', trigger: 'change' }],
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  ratedPower: [{ required: true, message: '请输入额定功率', trigger: 'blur' }],
  status: [{ required: true, message: '请选择设备状态', trigger: 'change' }]
}

onMounted(() => {
  fetchDevices()
  fetchBuildings()
})

const fetchDevices = async () => {
  loading.value = true
  try {
    const res = await request.get('/devices')
    devices.value = res
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const fetchBuildings = async () => {
  try {
    const res = await request.get('/buildings')
    buildings.value = res
  } catch (error) {
    console.error(error)
  }
}

const viewData = async (device) => {
  currentDevice.value = device
  dataDialogVisible.value = true
  await fetchLatestData(device.id)
}

const fetchLatestData = async (deviceId) => {
  dataLoading.value = true
  try {
    const res = await request.get(`/energy-data/latest/${deviceId}`)
    if (res && res.length > 0) {
      latestData.value = res[0]
      initChart(res)
    } else {
      latestData.value = { voltage: '-', current: '-', power: '-', timestamp: '-' }
    }
  } catch (error) {
    console.error(error)
  } finally {
    dataLoading.value = false
  }
}

const initChart = (dataList) => {
  if (!dataDialogVisible.value) return
  
  const sortedData = [...dataList].sort((a, b) => new Date(a.timestamp) - new Date(b.timestamp))
  
  const times = sortedData.map(item => new Date(item.timestamp).toLocaleTimeString())
  const powers = sortedData.map(item => item.power)

  nextTick(() => {
    if (powerChartRef.value) {
      if (chartInstance) {
        chartInstance.dispose()
      }
      chartInstance = echarts.init(powerChartRef.value)
      chartInstance.setOption({
        title: { text: '最近10次采集功率趋势' },
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: times },
        yAxis: { type: 'value', name: '功率 (W)' },
        series: [{
          data: powers,
          type: 'line',
          smooth: true,
          markLine: {
            data: [{ yAxis: currentDevice.value.ratedPower, name: '额定功率' }],
            itemStyle: { color: 'red' }
          }
        }]
      })
    }
  })
}

const resetForm = () => {
  deviceForm.name = ''
  deviceForm.sn = ''
  deviceForm.buildingId = null
  deviceForm.roomNumber = ''
  deviceForm.ratedPower = 1000
  deviceForm.status = 'ONLINE'
}

const openAddDialog = () => {
  isEdit.value = false
  editId.value = null
  resetForm()
  editDialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  editId.value = row.id
  deviceForm.name = row.name
  deviceForm.sn = row.sn
  deviceForm.buildingId = row.building?.id
  deviceForm.roomNumber = row.roomNumber
  deviceForm.ratedPower = row.ratedPower
  deviceForm.status = row.status
  editDialogVisible.value = true
}

const handleSubmit = async () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await request.put(`/devices/${editId.value}`, deviceForm)
          ElMessage.success('更新成功')
        } else {
          await request.post('/devices', deviceForm)
          ElMessage.success('添加成功')
        }
        editDialogVisible.value = false
        fetchDevices()
      } catch (error) {
        console.error(error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除设备 "${row.name}" (${row.sn}) 吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await request.delete(`/devices/${row.id}`)
      ElMessage.success('删除成功')
      fetchDevices()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
:deep(.el-button--primary:hover) {
  background: #1d4ed8;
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
:deep(.el-button--danger) {
  background: #ef4444;
  border: none;
  color: #ffffff;
  border-radius: 6px;
}
:deep(.el-button--danger:hover) {
  background: #dc2626;
}
:deep(.el-button--info) {
  background: #6366f1;
  border: none;
  color: #ffffff;
  border-radius: 6px;
}
:deep(.el-button--info:hover) {
  background: #4f46e5;
}
:deep(.el-button--warning) {
  background: #d97706;
  border: none;
  color: #ffffff;
  border-radius: 6px;
}
:deep(.el-button--warning:hover) {
  background: #b45309;
}
:deep(.el-dialog) {
  border-radius: 12px;
  background: #ffffff;
}
:deep(.el-dialog__header) {
  background: #ffffff;
  border-bottom: 1px solid #e2e8f0;
  margin-right: 0;
  padding: 16px 20px;
}
:deep(.el-dialog__title) {
  color: #1e293b;
  font-weight: 600;
}
:deep(.el-dialog__body) {
  color: #334155;
}
:deep(.el-form-item__label) {
  color: #475569;
}
:deep(.el-input__wrapper) {
  background: #ffffff;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  border-radius: 6px;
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
:deep(.el-select .el-input__wrapper) {
  background: #ffffff;
}
:deep(.el-tag--success) {
  background: #22c55e;
  border-color: #22c55e;
  color: #ffffff;
}
:deep(.el-tag--info) {
  background: #64748b;
  border-color: #64748b;
  color: #ffffff;
}
</style>
