<template>
  <div class="org-page">
    <div class="page-header">
      <div>
        <div class="page-title">组织管理</div>
        <div class="page-sub">统一维护部门、角色权限与用户信息</div>
      </div>
    </div>

    <el-tabs v-model="activeTab" class="org-tabs">
      <el-tab-pane label="部门管理" name="departments">
        <DepartmentManagement />
      </el-tab-pane>
      <el-tab-pane label="角色权限" name="roles">
        <RoleManagement />
      </el-tab-pane>
      <el-tab-pane label="用户管理" name="users">
        <UserManagement />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import DepartmentManagement from "./DepartmentManagement.vue";
import RoleManagement from "./RoleManagement.vue";
import UserManagement from "./UserManagement.vue";

const activeTab = ref("departments");
</script>

<style scoped>
.org-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  flex-wrap: wrap;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
}

.page-sub {
  color: #6b7c86;
  margin-top: 6px;
}

.org-tabs {
  background: #ffffff;
  border-radius: 14px;
}
</style>
