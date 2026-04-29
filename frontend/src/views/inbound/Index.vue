<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">药品入库管理</span>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增入库
      </el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="入库单号">
          <el-input v-model="searchForm.keyword" placeholder="请输入入库单号/批号" clearable @keyup.enter="handleSearch" />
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
      <el-table-column prop="inboundNo" label="入库单号" width="180" />
      <el-table-column prop="drugName" label="药品名称" />
      <el-table-column prop="drugCode" label="药品编码" width="120" />
      <el-table-column prop="batchNumber" label="批号" width="120" />
      <el-table-column prop="quantity" label="入库数量" width="100" />
      <el-table-column prop="unitPrice" label="单价" width="100">
        <template #default="scope">
          ¥{{ scope.row.unitPrice }}
        </template>
      </el-table-column>
      <el-table-column prop="totalAmount" label="总金额" width="120">
        <template #default="scope">
          ¥{{ scope.row.totalAmount }}
        </template>
      </el-table-column>
      <el-table-column prop="supplierName" label="供应商" width="120" />
      <el-table-column prop="warehouseName" label="仓库" width="100" />
      <el-table-column prop="expiryDate" label="有效期" width="120" />
      <el-table-column prop="inboundTime" label="入库时间" width="170">
        <template #default="scope">
          {{ formatTime(scope.row.inboundTime) }}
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

    <el-dialog v-model="dialogVisible" title="新增入库" width="700px">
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
            <el-form-item label="供应商" prop="supplierId">
              <el-select v-model="form.supplierId" placeholder="请选择供应商" style="width: 100%" filterable>
                <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="批号" prop="batchNumber">
              <el-input v-model="form.batchNumber" placeholder="请输入批号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入库数量" prop="quantity">
              <el-input-number v-model="form.quantity" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单价" prop="unitPrice">
              <el-input-number v-model="form.unitPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="仓库" prop="warehouseId">
              <el-select v-model="form.warehouseId" placeholder="请选择仓库" style="width: 100%">
                <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="生产日期">
              <el-date-picker 
                v-model="form.productionDate" 
                type="date" 
                placeholder="选择生产日期" 
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="有效期" prop="expiryDate">
              <el-date-picker 
                v-model="form.expiryDate" 
                type="date" 
                placeholder="选择有效期" 
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="存放位置">
          <el-input v-model="form.location" placeholder="请输入存放位置" />
        </el-form-item>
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

    <el-dialog v-model="detailVisible" title="入库详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="入库单号">{{ currentDetail.inboundNo }}</el-descriptions-item>
        <el-descriptions-item label="药品名称">{{ currentDetail.drugName }}</el-descriptions-item>
        <el-descriptions-item label="药品编码">{{ currentDetail.drugCode }}</el-descriptions-item>
        <el-descriptions-item label="批号">{{ currentDetail.batchNumber }}</el-descriptions-item>
        <el-descriptions-item label="入库数量">{{ currentDetail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="单价">¥{{ currentDetail.unitPrice }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentDetail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ currentDetail.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ currentDetail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="存放位置">{{ currentDetail.location }}</el-descriptions-item>
        <el-descriptions-item label="生产日期">{{ currentDetail.productionDate }}</el-descriptions-item>
        <el-descriptions-item label="有效期">{{ currentDetail.expiryDate }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ currentDetail.operator }}</el-descriptions-item>
        <el-descriptions-item label="入库时间">{{ formatTime(currentDetail.inboundTime) }}</el-descriptions-item>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { inboundApi, drugApi, supplierApi, warehouseApi } from '../../api'

const loading = ref(false)
const tableData = ref([])
const drugList = ref([])
const supplierList = ref([])
const warehouseList = ref([])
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
  supplierId: null,
  batchNumber: '',
  quantity: 1,
  unitPrice: 0,
  warehouseId: null,
  productionDate: '',
  expiryDate: '',
  location: '',
  operator: '',
  remark: ''
})

const rules = {
  drugId: [{ required: true, message: '请选择药品', trigger: 'change' }],
  batchNumber: [{ required: true, message: '请输入批号', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入入库数量', trigger: 'blur' }],
  warehouseId: [{ required: true, message: '请选择仓库', trigger: 'change' }]
}

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

const loadDrugList = async () => {
  try {
    const res = await drugApi.getList()
    drugList.value = res.data || []
  } catch (error) {
    console.error('加载药品列表失败:', error)
  }
}

const loadSupplierList = async () => {
  try {
    const res = await supplierApi.getList()
    supplierList.value = res.data || []
  } catch (error) {
    console.error('加载供应商列表失败:', error)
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
    const res = await inboundApi.getPage({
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
  form.supplierId = null
  form.batchNumber = ''
  form.quantity = 1
  form.unitPrice = 0
  form.warehouseId = null
  form.productionDate = ''
  form.expiryDate = ''
  form.location = ''
  form.operator = ''
  form.remark = ''
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleDrugChange = (drugId) => {
  const drug = drugList.value.find(item => item.id === drugId)
  if (drug && drug.price) {
    form.unitPrice = drug.price
  }
}

const handleDetail = (row) => {
  currentDetail.value = { ...row }
  detailVisible.value = true
}

const handleCancel = (row) => {
  ElMessageBox.confirm(`确定要作废入库单"${row.inboundNo}"吗？作废后库存将被扣除。`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await inboundApi.cancel(row.id)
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
        await inboundApi.save(form)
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
  loadSupplierList()
  loadWarehouseList()
  loadData()
})
</script>
