<template>
  <div class="admin-page org-page">
    <section class="admin-header">
      <div class="admin-heading">
        <div class="admin-title">组织管理</div>
        <div class="admin-subtitle">统一维护部门、角色权限和用户信息</div>
      </div>
    </section>

    <section class="admin-card org-tabs-wrap">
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
    </section>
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
.org-tabs-wrap {
  padding-top: 8px;
}
</style>
