<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">库存查询</span>
    </div>

    <el-tabs v-model="activeTab" type="card">
      <el-tab-pane label="全部库存" name="all">
        <div class="search-bar">
          <el-form :inline="true" :model="searchForm">
            <el-form-item label="药品名称">
              <el-input v-model="searchForm.keyword" placeholder="请输入药品名称/编码" clearable @keyup.enter="handleSearch" />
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
          <el-table-column prop="drugCode" label="药品编码" width="120" />
          <el-table-column prop="drugName" label="药品名称" />
          <el-table-column prop="genericName" label="通用名" width="150" />
          <el-table-column prop="specification" label="规格" width="120" />
          <el-table-column prop="unit" label="单位" width="80" />
          <el-table-column prop="batchNumber" label="批号" width="120" />
          <el-table-column prop="warehouseName" label="仓库" width="120" />
          <el-table-column prop="location" label="存放位置" width="120" />
          <el-table-column prop="quantity" label="库存数量" width="100">
            <template #default="scope">
              <span :class="{ 'text-danger': isLowStock(scope.row) }">
                {{ scope.row.quantity }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="minStock" label="最低库存" width="100" />
          <el-table-column prop="maxStock" label="最高库存" width="100" />
          <el-table-column prop="expiryDate" label="有效期" width="120">
            <template #default="scope">
              <span :class="{ 'text-danger': isExpiringSoon(scope.row) }">
                {{ scope.row.expiryDate }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="daysToExpiry" label="剩余天数" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.daysToExpiry != null" :type="getExpiryTagType(scope.row.daysToExpiry)" size="small">
                {{ scope.row.daysToExpiry }}天
              </el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="scope">
              <el-button type="primary" link size="small" @click="handleSetThreshold(scope.row)">设置阈值</el-button>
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
      </el-tab-pane>

      <el-tab-pane label="低库存预警" name="lowStock">
        <el-table :data="lowStockList" style="width: 100%" v-loading="loadingLowStock">
          <el-table-column prop="drugCode" label="药品编码" width="120" />
          <el-table-column prop="drugName" label="药品名称" />
          <el-table-column prop="specification" label="规格" width="120" />
          <el-table-column prop="unit" label="单位" width="80" />
          <el-table-column prop="batchNumber" label="批号" width="120" />
          <el-table-column prop="warehouseName" label="仓库" width="120" />
          <el-table-column prop="quantity" label="当前库存" width="100">
            <template #default="scope">
              <el-tag type="danger" size="small">{{ scope.row.quantity }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="minStock" label="最低库存" width="100" />
        </el-table>
        <el-empty v-if="lowStockList.length === 0 && !loadingLowStock" description="暂无低库存药品" />
      </el-tab-pane>

      <el-tab-pane label="即将过期预警" name="expiring">
        <el-table :data="expiringList" style="width: 100%" v-loading="loadingExpiring">
          <el-table-column prop="drugCode" label="药品编码" width="120" />
          <el-table-column prop="drugName" label="药品名称" />
          <el-table-column prop="specification" label="规格" width="120" />
          <el-table-column prop="unit" label="单位" width="80" />
          <el-table-column prop="batchNumber" label="批号" width="120" />
          <el-table-column prop="warehouseName" label="仓库" width="120" />
          <el-table-column prop="quantity" label="库存数量" width="100" />
          <el-table-column prop="expiryDate" label="过期日期" width="120" />
          <el-table-column prop="daysToExpiry" label="剩余天数" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.daysToExpiry < 7 ? 'danger' : 'warning'" size="small">
                {{ scope.row.daysToExpiry }}天
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="expiringList.length === 0 && !loadingExpiring" description="暂无即将过期药品" />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="thresholdDialogVisible" title="设置库存阈值" width="400px">
      <el-form :model="thresholdForm" label-width="100px">
        <el-form-item label="药品名称">
          <el-input :value="thresholdForm.drugName" disabled />
        </el-form-item>
        <el-form-item label="批号">
          <el-input :value="thresholdForm.batchNumber" disabled />
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input :value="thresholdForm.quantity" disabled />
        </el-form-item>
        <el-form-item label="最低库存">
          <el-input-number v-model="thresholdForm.minStock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="最高库存">
          <el-input-number v-model="thresholdForm.maxStock" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="thresholdDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveThreshold">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { inventoryApi } from '../../api'

const activeTab = ref('all')
const loading = ref(false)
const loadingLowStock = ref(false)
const loadingExpiring = ref(false)
const tableData = ref([])
const lowStockList = ref([])
const expiringList = ref([])
const thresholdDialogVisible = ref(false)

const searchForm = reactive({
  keyword: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const thresholdForm = reactive({
  id: null,
  drugName: '',
  batchNumber: '',
  quantity: 0,
  minStock: 0,
  maxStock: 0
})

const isLowStock = (row) => {
  return row.minStock > 0 && row.quantity <= row.minStock
}

const isExpiringSoon = (row) => {
  return row.daysToExpiry != null && row.daysToExpiry <= 30
}

const getExpiryTagType = (days) => {
  if (days < 7) return 'danger'
  if (days < 30) return 'warning'
  return 'success'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await inventoryApi.getPage({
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

const loadLowStock = async () => {
  loadingLowStock.value = true
  try {
    const res = await inventoryApi.getLowStock()
    lowStockList.value = res.data || []
  } catch (error) {
    console.error('加载低库存数据失败:', error)
  } finally {
    loadingLowStock.value = false
  }
}

const loadExpiringSoon = async () => {
  loadingExpiring.value = true
  try {
    const res = await inventoryApi.getExpiringSoon()
    expiringList.value = res.data || []
  } catch (error) {
    console.error('加载即将过期数据失败:', error)
  } finally {
    loadingExpiring.value = false
  }
}

const handleSetThreshold = (row) => {
  thresholdForm.id = row.id
  thresholdForm.drugName = row.drugName
  thresholdForm.batchNumber = row.batchNumber
  thresholdForm.quantity = row.quantity
  thresholdForm.minStock = row.minStock || 0
  thresholdForm.maxStock = row.maxStock || 0
  thresholdDialogVisible.value = true
}

const saveThreshold = async () => {
  try {
    await inventoryApi.updateThreshold({
      id: thresholdForm.id,
      minStock: thresholdForm.minStock,
      maxStock: thresholdForm.maxStock
    })
    ElMessage.success('设置成功')
    thresholdDialogVisible.value = false
    loadData()
    loadLowStock()
  } catch (error) {
    console.error('保存失败:', error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.keyword = ''
  handleSearch()
}

watch(activeTab, (val) => {
  if (val === 'lowStock') {
    loadLowStock()
  } else if (val === 'expiring') {
    loadExpiringSoon()
  }
})

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
</style>
