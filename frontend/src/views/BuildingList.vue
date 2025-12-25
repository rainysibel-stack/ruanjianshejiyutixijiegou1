<template>
  <div class="building-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>建筑列表</span>
          <div>
            <el-button type="primary" @click="fetchBuildings">刷新列表</el-button>
            <el-button v-if="isAdmin" type="success" @click="openAddDialog">新增建筑</el-button>
          </div>
        </div>
      </template>

      <el-table :data="buildings" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="建筑名称" min-width="200" />
        <el-table-column prop="locationCode" label="位置编号" min-width="150" />
        <el-table-column prop="floors" label="楼层数" width="100" />
        <el-table-column prop="buildingType" label="建筑用途" min-width="150">
          <template #default="scope">
            <el-tag :type="getTypeTag(scope.row.buildingType)">
              {{ formatBuildingType(scope.row.buildingType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="180">
          <template #default="scope">
            {{ scope.row.createTime ? new Date(scope.row.createTime).toLocaleString() : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="关联设备数" width="120">
          <template #default="scope">
            {{ getDeviceCount(scope.row.id) }}
          </template>
        </el-table-column>
        <el-table-column v-if="isAdmin" label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 建筑统计信息 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>总建筑数</template>
          <div class="stat-value">{{ buildings.length }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>教学楼</template>
          <div class="stat-value">{{ buildings.filter(b => b.buildingType === 'TEACHING').length }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>宿舍楼</template>
          <div class="stat-value">{{ buildings.filter(b => b.buildingType === 'DORMITORY').length }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑建筑' : '新增建筑'" width="500px">
      <el-form :model="buildingForm" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="建筑名称" prop="name">
          <el-input v-model="buildingForm.name" placeholder="请输入建筑名称" />
        </el-form-item>
        <el-form-item label="位置编号" prop="locationCode">
          <el-input v-model="buildingForm.locationCode" placeholder="如: B_001" />
        </el-form-item>
        <el-form-item label="楼层数" prop="floors">
          <el-input-number v-model="buildingForm.floors" :min="1" :max="100" />
        </el-form-item>
        <el-form-item label="建筑用途" prop="buildingType">
          <el-select v-model="buildingForm.buildingType" placeholder="请选择建筑用途">
            <el-option label="教学楼" value="TEACHING" />
            <el-option label="宿舍楼" value="DORMITORY" />
            <el-option label="公共建筑" value="PUBLIC" />
            <el-option label="办公楼" value="OFFICE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const buildings = ref([])
const devices = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitLoading = ref(false)
const formRef = ref(null)

const isAdmin = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'ROLE_ADMIN'
})

const buildingForm = reactive({
  name: '',
  locationCode: '',
  floors: 1,
  buildingType: ''
})

const formRules = {
  name: [{ required: true, message: '请输入建筑名称', trigger: 'blur' }],
  locationCode: [{ required: true, message: '请输入位置编号', trigger: 'blur' }],
  floors: [{ required: true, message: '请输入楼层数', trigger: 'blur' }],
  buildingType: [{ required: true, message: '请选择建筑用途', trigger: 'change' }]
}

onMounted(() => {
  fetchBuildings()
  fetchDevices()
})

const fetchBuildings = async () => {
  loading.value = true
  try {
    const res = await request.get('/buildings')
    buildings.value = res
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const fetchDevices = async () => {
  try {
    const res = await request.get('/devices')
    devices.value = res
  } catch (error) {
    console.error(error)
  }
}

const getDeviceCount = (buildingId) => {
  return devices.value.filter(d => d.building && d.building.id === buildingId).length
}

const formatBuildingType = (type) => {
  const map = {
    'TEACHING': '教学楼',
    'DORMITORY': '宿舍楼',
    'PUBLIC': '公共建筑',
    'OFFICE': '办公楼'
  }
  return map[type] || type
}

const getTypeTag = (type) => {
  const map = {
    'TEACHING': 'primary',
    'DORMITORY': 'success',
    'PUBLIC': 'warning',
    'OFFICE': 'info'
  }
  return map[type] || 'info'
}

const resetForm = () => {
  buildingForm.name = ''
  buildingForm.locationCode = ''
  buildingForm.floors = 1
  buildingForm.buildingType = ''
}

const openAddDialog = () => {
  isEdit.value = false
  editId.value = null
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  editId.value = row.id
  buildingForm.name = row.name
  buildingForm.locationCode = row.locationCode
  buildingForm.floors = row.floors
  buildingForm.buildingType = row.buildingType
  dialogVisible.value = true
}

const handleSubmit = async () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await request.put(`/buildings/${editId.value}`, buildingForm)
          ElMessage.success('更新成功')
        } else {
          await request.post('/buildings', buildingForm)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        fetchBuildings()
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
    `确定要删除建筑 "${row.name}" 吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await request.delete(`/buildings/${row.id}`)
      ElMessage.success('删除成功')
      fetchBuildings()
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
.stat-value {
  font-size: 28px;
  font-weight: 600;
  text-align: center;
  color: #1e293b;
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
:deep(.el-tag--primary) {
  background: #2563eb;
  border-color: #2563eb;
  color: #ffffff;
}
:deep(.el-tag--success) {
  background: #22c55e;
  border-color: #22c55e;
  color: #ffffff;
}
:deep(.el-tag--warning) {
  background: #f59e0b;
  border-color: #f59e0b;
  color: #ffffff;
}
:deep(.el-tag--info) {
  background: #64748b;
  border-color: #64748b;
  color: #ffffff;
}
</style>
