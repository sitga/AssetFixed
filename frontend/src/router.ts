import { createRouter, createWebHistory } from "vue-router";
import Dashboard from "./pages/Dashboard.vue";
import AssetList from "./pages/AssetList.vue";
import ApprovalList from "./pages/ApprovalList.vue";
import DepreciationList from "./pages/DepreciationList.vue";
import AuditLogList from "./pages/AuditLogList.vue";
import Login from "./pages/Login.vue";
import DepartmentManagement from "./pages/DepartmentManagement.vue";
import RoleManagement from "./pages/RoleManagement.vue";
import UserManagement from "./pages/UserManagement.vue";
import { useAuthStore } from "./store/auth";
import pinia from "./store/pinia";

const routes = [
  { path: "/login", component: Login },
  { path: "/", redirect: "/dashboard" },
  { path: "/dashboard", component: Dashboard, meta: { anyPerm: ["asset:read"] } },
  { path: "/assets", component: AssetList, meta: { anyPerm: ["asset:read"] } },
  { path: "/approvals", component: ApprovalList, meta: { anyPerm: ["approval:read", "approval:submit", "approval:write"] } },
  { path: "/approvals/acceptance", component: ApprovalList, meta: { anyPerm: ["approval:read", "approval:submit", "approval:write"] } },
  { path: "/approvals/assign", component: ApprovalList, meta: { anyPerm: ["approval:read", "approval:submit", "approval:write"] } },
  { path: "/approvals/return", component: ApprovalList, meta: { anyPerm: ["approval:read", "approval:submit", "approval:write"] } },
  { path: "/approvals/change", component: ApprovalList, meta: { anyPerm: ["approval:read", "approval:submit", "approval:write"] } },
  { path: "/approvals/transfer", component: ApprovalList, meta: { anyPerm: ["approval:read", "approval:submit", "approval:write"] } },
  { path: "/approvals/deactivate", component: ApprovalList, meta: { anyPerm: ["approval:read", "approval:submit", "approval:write"] } },
  { path: "/approvals/repair", component: ApprovalList, meta: { anyPerm: ["approval:read", "approval:submit", "approval:write"] } },
  { path: "/approvals/scrap", component: ApprovalList, meta: { anyPerm: ["approval:read", "approval:submit", "approval:write"] } },
  { path: "/approvals/inventory", component: ApprovalList, meta: { anyPerm: ["approval:read", "approval:submit", "approval:write"] } },
  { path: "/approvals/templates", component: ApprovalList, meta: { anyPerm: ["admin:all"] } },
  { path: "/depreciation", component: DepreciationList, meta: { anyPerm: ["depreciation:read"] } },
  { path: "/audit", component: AuditLogList, meta: { anyPerm: ["audit:read"] } },
  { path: "/org/departments", component: DepartmentManagement, meta: { anyPerm: ["org:manage"] } },
  { path: "/org/roles", component: RoleManagement, meta: { anyPerm: ["org:manage"] } },
  { path: "/org/users", component: UserManagement, meta: { anyPerm: ["org:manage"] } },
  { path: "/:pathMatch(.*)*", redirect: "/login" }
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
});

router.beforeEach((to) => {
  const auth = useAuthStore(pinia);
  if (auth.token && auth.isTokenExpired()) {
    auth.clear();
  }
  if (to.path === "/login" && auth.token) {
    return "/dashboard";
  }
  if (to.path !== "/login" && !auth.token) {
    return "/login";
  }
  const requiredAny = (to.meta as any)?.anyPerm as string[] | undefined;
  if (requiredAny && !auth.hasAny(requiredAny)) {
    return "/dashboard";
  }
  return true;
});

export default router;
