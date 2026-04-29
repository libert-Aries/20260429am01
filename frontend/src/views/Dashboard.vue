<template>
  <div>
    <div class="card-grid">
      <div class="stat-card">
        <el-icon class="stat-icon"><MedicineBox /></el-icon>
        <div class="stat-info">
          <div class="stat-title">药品总数</div>
          <div class="stat-value">{{ stats.drugCount }}</div>
        </div>
      </div>
      <div class="stat-card">
        <el-icon class="stat-icon"><Warning /></el-icon>
        <div class="stat-info">
          <div class="stat-title">低库存预警</div>
          <div class="stat-value">{{ stats.lowStockCount }}</div>
        </div>
      </div>
      <div class="stat-card">
        <el-icon class="stat-icon"><Clock /></el-icon>
        <div class="stat-info">
          <div class="stat-title">即将过期</div>
          <div class="stat-value">{{ stats.expiringCount }}</div>
        </div>
      </div>
      <div class="stat-card">
        <el-icon class="stat-icon"><FolderOpened /></el-icon>
        <div class="stat-info">
          <div class="stat-title">仓库数量</div>
          <div class="stat-value">{{ stats.warehouseCount }}</div>
        </div>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="page-container">
          <div class="page-header">
            <span class="page-title">低库存药品预警</span>
          </div>
          <el-table :data="lowStockList" style="width: 100%" v-loading="loading.lowStock">
            <el-table-column prop="drugName" label="药品名称" />
            <el-table-column prop="specification" label="规格" />
            <el-table-column prop="unit" label="单位" />
            <el-table-column prop="quantity" label="当前库存" />
            <el-table-column prop="minStock" label="最低库存" />
            <el-table-column prop="warehouseName" label="仓库" />
          </el-table>
          <el-empty v-if="lowStockList.length === 0 && !loading.lowStock" description="暂无低库存药品" />
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-container">
          <div class="page-header">
            <span class="page-title">即将过期药品预警</span>
          </div>
          <el-table :data="expiringList" style="width: 100%" v-loading="loading.expiring">
            <el-table-column prop="drugName" label="药品名称" />
            <el-table-column prop="specification" label="规格" />
            <el-table-column prop="unit" label="单位" />
            <el-table-column prop="quantity" label="库存数量" />
            <el-table-column prop="expiryDate" label="过期日期" />
            <el-table-column prop="daysToExpiry" label="剩余天数">
              <template #default="scope">
                <el-tag :type="scope.row.daysToExpiry < 7 ? 'danger' : 'warning'">
                  {{ scope.row.daysToExpiry }}天
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="expiringList.length === 0 && !loading.expiring" description="暂无即将过期药品" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { inventoryApi, drugApi, warehouseApi } from '../api'

const stats = ref({
  drugCount: 0,
  lowStockCount: 0,
  expiringCount: 0,
  warehouseCount: 0
})

const lowStockList = ref([])
const expiringList = ref([])
const loading = ref({
  lowStock: false,
  expiring: false
})

const loadStats = async () => {
  try {
    const [lowRes, expRes, drugRes, warehouseRes] = await Promise.all([
      inventoryApi.getLowStock(),
      inventoryApi.getExpiringSoon(),
      drugApi.getList(),
      warehouseApi.getList()
    ])

    lowStockList.value = lowRes.data || []
    expiringList.value = expRes.data || []
    stats.value.drugCount = drugRes.data?.length || 0
    stats.value.warehouseCount = warehouseRes.data?.length || 0
    stats.value.lowStockCount = lowRes.data?.length || 0
    stats.value.expiringCount = expRes.data?.length || 0
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  loadStats()
})
</script>
