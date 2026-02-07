<template>
  <div v-if="isLogin" class="login-wrapper">
    <RouterView />
  </div>
  <div v-else class="app-shell" :class="{ 'drawer-collapsed': !drawerOpen }">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark has-logo" :style="brandLogoStyle"></div>
        <div class="brand-copy">
          <div class="brand-title">固定资产管理</div>
          <div class="brand-sub">企业资产台账系统</div>
        </div>
      </div>

      <el-menu class="nav" :default-active="route.path" router>
        <el-menu-item v-if="canAssetRead" index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item v-if="canAssetRead" index="/assets">
          <el-icon><Box /></el-icon>
          <span>资产台账</span>
        </el-menu-item>

        <el-sub-menu v-if="canApproval" index="approvals">
          <template #title>
            <el-icon><Finished /></el-icon>
            <span>审批中心</span>
          </template>
          <el-menu-item index="/approvals">
            <el-icon><List /></el-icon>
            <span>审批概览</span>
          </el-menu-item>
          <el-menu-item index="/approvals/acceptance">
            <el-icon><CircleCheck /></el-icon>
            <span>资产验收</span>
          </el-menu-item>
          <el-menu-item index="/approvals/assign">
            <el-icon><UserFilled /></el-icon>
            <span>资产领用</span>
          </el-menu-item>
          <el-menu-item index="/approvals/return">
            <el-icon><RefreshLeft /></el-icon>
            <span>资产归还</span>
          </el-menu-item>
          <el-menu-item index="/approvals/change">
            <el-icon><EditPen /></el-icon>
            <span>资产变更</span>
          </el-menu-item>
          <el-menu-item index="/approvals/transfer">
            <el-icon><Switch /></el-icon>
            <span>资产调拨</span>
          </el-menu-item>
          <el-menu-item index="/approvals/deactivate">
            <el-icon><VideoPause /></el-icon>
            <span>资产停用</span>
          </el-menu-item>
          <el-menu-item index="/approvals/repair">
            <el-icon><Tools /></el-icon>
            <span>资产维修</span>
          </el-menu-item>
          <el-menu-item index="/approvals/scrap">
            <el-icon><Delete /></el-icon>
            <span>资产报废</span>
          </el-menu-item>
          <el-menu-item index="/approvals/inventory">
            <el-icon><Search /></el-icon>
            <span>资产盘点</span>
          </el-menu-item>
          <el-menu-item v-if="canTemplateManage" index="/approvals/templates">
            <el-icon><Setting /></el-icon>
            <span>模板配置</span>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item v-if="canDepreciation" index="/depreciation">
          <el-icon><TrendCharts /></el-icon>
          <span>折旧管理</span>
        </el-menu-item>

        <el-menu-item v-if="canAudit" index="/audit">
          <el-icon><Document /></el-icon>
          <span>审计日志</span>
        </el-menu-item>

        <el-sub-menu v-if="canOrg" index="org">
          <template #title>
            <el-icon><OfficeBuilding /></el-icon>
            <span>组织管理</span>
          </template>
          <el-menu-item index="/org/departments">
            <el-icon><Folder /></el-icon>
            <span>部门管理</span>
          </el-menu-item>
          <el-menu-item index="/org/roles">
            <el-icon><Key /></el-icon>
            <span>角色权限</span>
          </el-menu-item>
          <el-menu-item index="/org/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </aside>

    <main class="content">
      <header class="topbar">
        <div class="topbar-main">
          <el-button size="small" class="drawer-toggle" @click="toggleDrawer">
            <el-icon><component :is="drawerOpen ? Fold : Expand" /></el-icon>
            <span>{{ drawerLabel }}</span>
          </el-button>
          <div class="topbar-title">固定资产管理系统</div>
        </div>
        <el-button size="small" @click="logout">
          <el-icon><SwitchButton /></el-icon>
          <span>退出登录</span>
        </el-button>
      </header>

      <section class="page">
        <RouterView />
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Box,
  CircleCheck,
  DataAnalysis,
  Delete,
  EditPen,
  Expand,
  Finished,
  Folder,
  Fold,
  Key,
  List,
  OfficeBuilding,
  RefreshLeft,
  Search,
  Setting,
  Switch,
  SwitchButton,
  Tools,
  TrendCharts,
  Document,
  User,
  UserFilled,
  VideoPause
} from "@element-plus/icons-vue";
import { useAuthStore } from "./store/auth";
import { useOrgStore } from "./store/org";
import logoUrl from "./assets/company-logo.svg";

const route = useRoute();
const router = useRouter();
const auth = useAuthStore();
const orgStore = useOrgStore();
const drawerOpen = ref(true);
const drawerLabel = computed(() => (drawerOpen.value ? "收起" : "展开"));
const brandLogoStyle = computed(() => ({
  backgroundImage: `url(${logoUrl})`
}));
const isLogin = computed(() => route.path === "/login");
const canAssetRead = computed(() => auth.hasPermission("asset:read"));
const canApproval = computed(() => auth.hasAny(["approval:read", "approval:submit", "approval:write"]));
const canTemplateManage = computed(() => auth.hasPermission("admin:all"));
const canDepreciation = computed(() => auth.hasPermission("admin:all"));
const canAudit = computed(() => auth.hasPermission("audit:read"));
const canOrg = computed(() => auth.hasPermission("admin:all"));

const syncDrawerByScreen = () => {
  drawerOpen.value = window.innerWidth > 1080;
};

const toggleDrawer = () => {
  drawerOpen.value = !drawerOpen.value;
};

const logout = () => {
  auth.clear();
  orgStore.clear();
  router.push("/login");
};

onMounted(() => {
  syncDrawerByScreen();
  window.addEventListener("resize", syncDrawerByScreen);
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", syncDrawerByScreen);
});
</script>

<style scoped>
.login-wrapper {
  min-height: 100vh;
}

.topbar-main {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
