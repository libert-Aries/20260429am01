<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">药品出库管理</span>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增出库
      </el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="出库单号">
          <el-input v-model="searchForm.keyword" placeholder="请输入出库单号/批号" clearable @keyup.enter="handleSearch" />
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
      <el-table-column prop="outboundNo" label="出库单号" width="180" />
      <el-table-column prop="drugName" label="药品名称" />
      <el-table-column prop="drugCode" label="药品编码" width="120" />
      <el-table-column prop="batchNumber" label="批号" width="120" />
      <el-table-column prop="quantity" label="出库数量" width="100" />
      <el-table-column prop="outboundType" label="出库类型" width="100">
        <template #default="scope">
          <el-tag :type="getOutboundTypeTag(scope.row.outboundType)" size="small">
            {{ scope.row.outboundTypeName }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="department" label="领用部门" width="120" />
      <el-table-column prop="receiver" label="领取人" width="100" />
      <el-table-column prop="outboundTime" label="出库时间" width="170">
        <template #default="scope">
          {{ formatTime(scope.row.outboundTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
            {{ scope.row.status === 1 ? '正常' : '作废' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="scope">
          <el-button type="primary" link size="small" @click="handleDetail(scope.row)">详情</el-button>
          <el-button 
            v-if="scope.row.status === 1" 
            type="danger" 
            link 
            size="small" 
            @click="handleCancel(scope.row)"
          >
            作废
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

    <el-dialog v-model="dialogVisible" title="新增出库" width="700px">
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
                  :label="`${item.batchNumber} (库存:${item.quantity}, 有效期:${item.expiryDate})`" 
                  :value="item.batchNumber" 
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出库数量" prop="quantity">
              <el-input-number 
                v-model="form.quantity" 
                :min="1" 
                :max="maxQuantity"
                style="width: 100%" 
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出库类型" prop="outboundType">
              <el-select v-model="form.outboundType" placeholder="请选择出库类型" style="width: 100%">
                <el-option label="领用" :value="1" />
                <el-option label="退货" :value="2" />
                <el-option label="报废" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="领用部门">
              <el-input v-model="form.department" placeholder="请输入领用部门" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="领取人">
              <el-input v-model="form.receiver" placeholder="请输入领取人" />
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

    <el-dialog v-model="detailVisible" title="出库详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="出库单号">{{ currentDetail.outboundNo }}</el-descriptions-item>
        <el-descriptions-item label="药品名称">{{ currentDetail.drugName }}</el-descriptions-item>
        <el-descriptions-item label="药品编码">{{ currentDetail.drugCode }}</el-descriptions-item>
        <el-descriptions-item label="批号">{{ currentDetail.batchNumber }}</el-descriptions-item>
        <el-descriptions-item label="出库数量">{{ currentDetail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="出库类型">
          <el-tag :type="getOutboundTypeTag(currentDetail.outboundType)">
            {{ currentDetail.outboundTypeName }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="领用部门">{{ currentDetail.department }}</el-descriptions-item>
        <el-descriptions-item label="领取人">{{ currentDetail.receiver }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ currentDetail.operator }}</el-descriptions-item>
        <el-descriptions-item label="出库时间">{{ formatTime(currentDetail.outboundTime) }}</el-descriptions-item>
        <el-descriptions-item label="状态" :span="2">
          <el-tag :type="currentDetail.status === 1 ? 'success' : 'danger'">
            {{ currentDetail.status === 1 ? '正常' : '作废' }}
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
import { outboundApi, drugApi, inventoryApi } from '../../api'

const loading = ref(false)
const tableData = ref([])
const drugList = ref([])
const inventoryList = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref(null)
const currentDetail = ref({})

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
  outboundType: 1,
  department: '',
  receiver: '',
  operator: '',
  remark: ''
})

const rules = {
  drugId: [{ required: true, message: '请选择药品', trigger: 'change' }],
  batchNumber: [{ required: true, message: '请选择批次', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入出库数量', trigger: 'blur' }],
  outboundType: [{ required: true, message: '请选择出库类型', trigger: 'change' }]
}

const maxQuantity = computed(() => {
  const item = inventoryList.value.find(i => i.batchNumber === form.batchNumber)
  return item ? item.quantity : 9999
})

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

const getOutboundTypeTag = (type) => {
  const tags = { 1: 'primary', 2: 'success', 3: 'danger' }
  return tags[type] || 'info'
}

const loadDrugList = async () => {
  try {
    const res = await drugApi.getList()
    drugList.value = res.data || []
  } catch (error) {
    console.error('加载药品列表失败:', error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await outboundApi.getPage({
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
  form.outboundType = 1
  form.department = ''
  form.receiver = ''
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

const handleCancel = (row) => {
  ElMessageBox.confirm(`确定要作废出库单"${row.outboundNo}"吗？作废后库存将被恢复。`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await outboundApi.cancel(row.id)
      ElMessage.success('作废成功')
      loadData()
    } catch (error) {
      console.error('作废失败:', error)
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await outboundApi.save(form)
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
  loadData()
})
</script>
