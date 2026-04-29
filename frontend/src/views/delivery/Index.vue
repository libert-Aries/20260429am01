<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">药品配送管理</span>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增配送
      </el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="配送单号">
          <el-input v-model="searchForm.keyword" placeholder="请输入配送单号/批号" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="tableData" style="width: 100%" v-loading="loading">
      <el-table-column prop="deliveryNo" label="配送单号" width="180" />
      <el-table-column prop="drugName" label="药品名称" />
      <el-table-column prop="drugCode" label="药品编码" width="120" />
      <el-table-column prop="batchNumber" label="批号" width="120" />
      <el-table-column prop="quantity" label="配送数量" width="100" />
      <el-table-column prop="sourceWarehouseName" label="源仓库" width="100" />
      <el-table-column prop="targetWarehouseName" label="目标仓库" width="100" />
      <el-table-column prop="targetDepartment" label="目标科室" width="120" />
      <el-table-column prop="deliveryPerson" label="配送人" width="100" />
      <el-table-column prop="receiver" label="接收人" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusTag(scope.row.status)" size="small">
            {{ scope.row.statusName }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="scope">
          <el-button type="primary" link size="small" @click="handleDetail(scope.row)">详情</el-button>
          <el-button 
            v-if="scope.row.status === 0" 
            type="success" 
            link 
            size="small" 
            @click="handleStart(scope.row)"
          >
            开始配送
          </el-button>
          <el-button 
            v-if="scope.row.status === 1" 
            type="warning" 
            link 
            size="small" 
            @click="handleReceive(scope.row)"
          >
            确认接收
          </el-button>
          <el-button 
            v-if="scope.row.status === 0 || scope.row.status === 1" 
            type="danger" 
            link 
            size="small" 
            @click="handleCancel(scope.row)"
          >
            取消
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <el-dialog v-model="dialogVisible" title="新增配送" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="药品" prop="drugId">
              <el-select 
                v-model="form.drugId" 
                placeholder="请选择药品" 
                style="width: 100%" 
                filterable
                @change="handleDrugChange"
              >
                <el-option v-for="item in drugList" :key="item.id" :label="item.drugName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="批号" prop="batchNumber">
              <el-select 
                v-model="form.batchNumber" 
                placeholder="请选择批次" 
                style="width: 100%" 
                :disabled="!form.drugId"
              >
                <el-option 
                  v-for="item in inventoryList" 
                  :key="item.batchNumber" 
                  :label="`${item.batchNumber} (库存:${item.quantity}, 仓库:${item.warehouseName})`" 
                  :value="item.batchNumber" 
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="配送数量" prop="quantity">
              <el-input-number 
                v-model="form.quantity" 
                :min="1" 
                :max="maxQuantity"
                style="width: 100%" 
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="源仓库" prop="sourceWarehouseId">
              <el-select 
                v-model="form.sourceWarehouseId" 
                placeholder="请选择源仓库" 
                style="width: 100%"
              >
                <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="目标仓库" prop="targetWarehouseId">
              <el-select 
                v-model="form.targetWarehouseId" 
                placeholder="请选择目标仓库" 
                style="width: 100%"
              >
                <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="目标科室">
              <el-input v-model="form.targetDepartment" placeholder="请输入目标科室" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="操作人">
          <el-input v-model="form.operator" placeholder="请输入操作人" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="startDialogVisible" title="开始配送" width="400px">
      <el-form :model="startForm" label-width="80px">
        <el-form-item label="配送人">
          <el-input v-model="startForm.deliveryPerson" placeholder="请输入配送人" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="startDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmStart">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="receiveDialogVisible" title="确认接收" width="400px">
      <el-form :model="receiveForm" label-width="80px">
        <el-form-item label="接收人">
          <el-input v-model="receiveForm.receiver" placeholder="请输入接收人" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="receiveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReceive">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="配送详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="配送单号">{{ currentDetail.deliveryNo }}</el-descriptions-item>
        <el-descriptions-item label="药品名称">{{ currentDetail.drugName }}</el-descriptions-item>
        <el-descriptions-item label="药品编码">{{ currentDetail.drugCode }}</el-descriptions-item>
        <el-descriptions-item label="批号">{{ currentDetail.batchNumber }}</el-descriptions-item>
        <el-descriptions-item label="配送数量">{{ currentDetail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="源仓库">{{ currentDetail.sourceWarehouseName }}</el-descriptions-item>
        <el-descriptions-item label="目标仓库">{{ currentDetail.targetWarehouseName }}</el-descriptions-item>
        <el-descriptions-item label="目标科室">{{ currentDetail.targetDepartment }}</el-descriptions-item>
        <el-descriptions-item label="配送人">{{ currentDetail.deliveryPerson }}</el-descriptions-item>
        <el-descriptions-item label="接收人">{{ currentDetail.receiver }}</el-descriptions-item>
        <el-descriptions-item label="配送时间">{{ formatTime(currentDetail.deliveryTime) }}</el-descriptions-item>
        <el-descriptions-item label="接收时间">{{ formatTime(currentDetail.receiveTime) }}</el-descriptions-item>
        <el-descriptions-item label="状态" :span="2">
          <el-tag :type="getStatusTag(currentDetail.status)">
            {{ currentDetail.statusName }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentDetail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deliveryApi, drugApi, warehouseApi, inventoryApi } from '../../api'

const loading = ref(false)
const tableData = ref([])
const drugList = ref([])
const warehouseList = ref([])
const inventoryList = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const startDialogVisible = ref(false)
const receiveDialogVisible = ref(false)
const formRef = ref(null)
const currentDetail = ref({})
const currentRow = ref(null)

const searchForm = reactive({
  keyword: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  drugId: null,
  batchNumber: '',
  quantity: 1,
  sourceWarehouseId: null,
  targetWarehouseId: null,
  targetDepartment: '',
  operator: '',
  remark: ''
})

const startForm = reactive({
  deliveryPerson: ''
})

const receiveForm = reactive({
  receiver: ''
})

const rules = {
  drugId: [{ required: true, message: '请选择药品', trigger: 'change' }],
  batchNumber: [{ required: true, message: '请选择批次', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入配送数量', trigger: 'blur' }],
  sourceWarehouseId: [{ required: true, message: '请选择源仓库', trigger: 'change' }],
  targetWarehouseId: [{ required: true, message: '请选择目标仓库', trigger: 'change' }]
}

const maxQuantity = computed(() => {
  const item = inventoryList.value.find(i => i.batchNumber === form.batchNumber)
  return item ? item.quantity : 9999
})

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

const getStatusTag = (status) => {
  const tags = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return tags[status] || 'info'
}

const loadDrugList = async () => {
  try {
    const res = await drugApi.getList()
    drugList.value = res.data || []
  } catch (error) {
    console.error('加载药品列表失败:', error)
  }
}

const loadWarehouseList = async () => {
  try {
    const res = await warehouseApi.getList()
    warehouseList.value = res.data || []
  } catch (error) {
    console.error('加载仓库列表失败:', error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await deliveryApi.getPage({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword
    })
    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.drugId = null
  form.batchNumber = ''
  form.quantity = 1
  form.sourceWarehouseId = null
  form.targetWarehouseId = null
  form.targetDepartment = ''
  form.operator = ''
  form.remark = ''
  inventoryList.value = []
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleDrugChange = async (drugId) => {
  form.batchNumber = ''
  form.quantity = 1
  form.sourceWarehouseId = null
  if (drugId) {
    try {
      const res = await inventoryApi.getByDrugId(drugId)
      inventoryList.value = res.data || []
    } catch (error) {
      console.error('加载库存失败:', error)
    }
  } else {
    inventoryList.value = []
  }
}

const handleDetail = (row) => {
  currentDetail.value = { ...row }
  detailVisible.value = true
}

const handleStart = (row) => {
  currentRow.value = row
  startForm.deliveryPerson = ''
  startDialogVisible.value = true
}

const confirmStart = async () => {
  if (!startForm.deliveryPerson) {
    ElMessage.warning('请输入配送人')
    return
  }
  try {
    await deliveryApi.start({
      id: currentRow.value.id,
      deliveryPerson: startForm.deliveryPerson
    })
    ElMessage.success('开始配送成功')
    startDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('开始配送失败:', error)
  }
}

const handleReceive = (row) => {
  currentRow.value = row
  receiveForm.receiver = ''
  receiveDialogVisible.value = true
}

const confirmReceive = async () => {
  if (!receiveForm.receiver) {
    ElMessage.warning('请输入接收人')
    return
  }
  try {
    await deliveryApi.receive({
      id: currentRow.value.id,
      receiver: receiveForm.receiver
    })
    ElMessage.success('接收成功')
    receiveDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('接收失败:', error)
  }
}

const handleCancel = (row) => {
  ElMessageBox.confirm(`确定要取消配送单"${row.deliveryNo}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deliveryApi.cancel(row.id)
      ElMessage.success('取消成功')
      loadData()
    } catch (error) {
      console.error('取消失败:', error)
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await deliveryApi.create(form)
        ElMessage.success('新增成功')
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error('提交失败:', error)
      }
    }
  })
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.keyword = ''
  handleSearch()
}

onMounted(() => {
  loadDrugList()
  loadWarehouseList()
  loadData()
})
</script>
