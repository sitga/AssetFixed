<template>
  <div v-if="isLogin" class="login-wrapper">
    <RouterView />
  </div>
  <div v-else class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark"></div>
        <div>
          <div class="brand-title">固定资产管理</div>
          <div class="brand-sub">企业内网资产台账</div>
        </div>
      </div>
      <el-menu class="nav" :default-active="route.path" router>
        <el-menu-item v-if="canAssetRead" index="/dashboard">仪表盘</el-menu-item>
        <el-menu-item v-if="canAssetRead" index="/assets">资产台账</el-menu-item>
        <el-sub-menu v-if="canApproval" index="approvals">
          <template #title>审批中心</template>
          <el-menu-item index="/approvals">审批概览</el-menu-item>
          <el-menu-item index="/approvals/change">资产变更</el-menu-item>
          <el-menu-item index="/approvals/transfer">资产调拨</el-menu-item>
        </el-sub-menu>
        <el-menu-item v-if="canDepreciation" index="/depreciation">折旧管理</el-menu-item>
        <el-sub-menu v-if="canOrg" index="org">
          <template #title>组织管理</template>
          <el-menu-item index="/org/departments">部门管理</el-menu-item>
          <el-menu-item index="/org/roles">角色权限</el-menu-item>
          <el-menu-item index="/org/users">用户管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </aside>
    <main class="content">
      <header class="topbar">
        <div>
          <div class="topbar-title">固定资产管理系统</div>
          <div class="topbar-meta">支持高并发的企业内网部署</div>
        </div>
        <el-button size="small" @click="logout">退出登录</el-button>
      </header>
      <section class="page">
        <RouterView />
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useAuthStore } from "./store/auth";
import { useOrgStore } from "./store/org";

const route = useRoute();
const router = useRouter();
const auth = useAuthStore();
const orgStore = useOrgStore();
const isLogin = computed(() => route.path === "/login");
const canAssetRead = computed(() => auth.hasPermission("asset:read"));
const canApproval = computed(() => auth.hasAny(["approval:read", "approval:write"]));
const canDepreciation = computed(() => auth.hasPermission("depreciation:read"));
const canOrg = computed(() => auth.hasPermission("org:manage"));

const logout = () => {
  auth.clear();
  orgStore.clear();
  router.push("/login");
};
</script>

<style scoped>
.login-wrapper {
  min-height: 100vh;
}
</style>
