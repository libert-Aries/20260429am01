<template>
  <el-container style="height: 100vh">
    <el-header>
      <div class="logo">
        <el-icon size="28"><MedicineBox /></el-icon>
        <span>医院药品管理系统</span>
      </div>
      <div class="user-info">
        <el-icon><User /></el-icon>
        <span>管理员</span>
      </div>
    </el-header>
    <el-container>
      <el-aside width="200px">
        <el-menu
          :default-active="activeMenu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409eff"
          router
        >
          <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/category">
            <el-icon><Grid /></el-icon>
            <span>药品分类</span>
          </el-menu-item>
          <el-menu-item index="/drug">
            <el-icon><MedicineBox /></el-icon>
            <span>药品管理</span>
          </el-menu-item>
          <el-menu-item index="/inbound">
            <el-icon><Download /></el-icon>
            <span>药品入库</span>
          </el-menu-item>
          <el-menu-item index="/outbound">
            <el-icon><Upload /></el-icon>
            <span>药品出库</span>
          </el-menu-item>
          <el-menu-item index="/delivery">
            <el-icon><Van /></el-icon>
            <span>药品配送</span>
          </el-menu-item>
          <el-menu-item index="/inventory">
            <el-icon><FolderOpened /></el-icon>
            <span>库存查询</span>
          </el-menu-item>
          <el-menu-item index="/supplier">
            <el-icon><OfficeBuilding /></el-icon>
            <span>供应商管理</span>
          </el-menu-item>
          <el-menu-item index="/warehouse">
            <el-icon><OfficeBuilding /></el-icon>
            <span>仓库管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.el-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.logo {
  font-size: 22px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
}

.el-aside {
  background-color: #304156;
}

.el-menu {
  border-right: none;
}

.el-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
