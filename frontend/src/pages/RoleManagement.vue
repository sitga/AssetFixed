<template>
  <div class="role-page">
    <div class="page-header">
      <div>
        <div class="page-title">角色与权限</div>
        <div class="page-sub">管理员维护角色与权限分配</div>
      </div>
      <div class="page-actions">
        <el-button type="primary" :disabled="!canManage" @click="openRoleForm()">
          <el-icon><Plus /></el-icon>
          <span>新增角色</span>
        </el-button>
      </div>
    </div>

    <div class="page-grid">
      <div class="panel">
        <div class="panel-title">角色列表</div>
        <el-table :data="roles" height="420" @row-click="selectRole">
          <el-table-column prop="code" label="角色编码" width="140" />
          <el-table-column prop="name" label="角色名称" min-width="160" />
          <el-table-column prop="type" label="角色类型" width="120">
            <template #default="scope">{{ roleTypeLabel(scope.row.type) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="220">
            <template #default="scope">
            <el-button size="small" :disabled="!canManage" @click.stop="openRoleForm(scope.row)">
              <el-icon><Edit /></el-icon>
              <span>编辑</span>
            </el-button>
            <el-button size="small" type="primary" :disabled="!canManage" @click.stop="openPermission(scope.row)">
              <el-icon><Setting /></el-icon>
              <span>配置权限</span>
            </el-button>
            <el-button size="small" type="danger" :disabled="!canManage" @click.stop="removeRole(scope.row)">
              <el-icon><Delete /></el-icon>
              <span>删除</span>
            </el-button>
          </template>
        </el-table-column>
        </el-table>
      </div>

      <div class="panel">
        <div class="panel-title">权限概览</div>
        <div v-if="!selectedRole" class="panel-empty">请在左侧选择角色</div>
        <div v-else class="permission-preview">
          <div class="preview-header">
            <div class="preview-title">{{ selectedRole.name }}</div>
            <div class="preview-sub">{{ selectedRole.code }} · {{ roleTypeLabel(selectedRole.type) }}</div>
          </div>
          <div v-if="previewPermissions.length === 0" class="panel-empty">暂无权限配置</div>
          <div v-else class="permission-tags">
            <el-tag v-for="item in previewPermissions" :key="item.code" effect="plain">
              {{ item.label }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="roleFormVisible" width="min(520px, 92vw)" :title="roleFormTitle">
      <el-form :model="roleForm" label-width="100px">
        <el-form-item label="角色编码">
          <el-input v-model="roleForm.code" :disabled="!!roleForm.id" />
        </el-form-item>
        <el-form-item label="角色名称">
          <el-input v-model="roleForm.name" />
        </el-form-item>
        <el-form-item label="角色类型">
          <el-select v-model="roleForm.type" style="width: 240px">
            <el-option label="系统角色" value="SYSTEM" />
            <el-option label="部门角色" value="DEPARTMENT" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleFormVisible = false">
          <el-icon><Close /></el-icon>
          <span>取消</span>
        </el-button>
        <el-button type="primary" @click="saveRole">
          <el-icon><Check /></el-icon>
          <span>保存</span>
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="permissionVisible" width="min(760px, 94vw)" title="权限配置">
      <div v-if="selectedRole" class="permission-dialog">
        <div class="permission-tip">当前角色：{{ selectedRole.name }}</div>
        <div class="permission-group" v-for="group in permissionGroups" :key="group.label">
          <div class="group-title">{{ group.label }}</div>
          <el-checkbox-group v-model="selectedPermissions">
            <el-checkbox
              v-for="item in group.items"
              :key="item.code"
              :label="item.code"
            >
              {{ item.label }}
            </el-checkbox>
          </el-checkbox-group>
        </div>
      </div>
      <template #footer>
        <el-button @click="permissionVisible = false">
          <el-icon><Close /></el-icon>
          <span>取消</span>
        </el-button>
        <el-button type="primary" @click="savePermissions">
          <el-icon><Check /></el-icon>
          <span>保存权限</span>
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { storeToRefs } from "pinia";
import { ElMessage } from "element-plus";
import { orgApi, type Role } from "../api/org";
import { useOrgStore } from "../store/org";
import { useAuthStore } from "../store/auth";
import { permissionGroups, permissionOptions } from "../constants/permissions";
import { Check, Close, Delete, Edit, Plus, Setting } from "@element-plus/icons-vue";

const orgStore = useOrgStore();
const auth = useAuthStore();
const { roles } = storeToRefs(orgStore);
const canManage = computed(() => auth.hasPermission("org:manage"));
const selectedRole = ref<Role | null>(null);
const roleFormVisible = ref(false);
const permissionVisible = ref(false);
const selectedPermissions = ref<string[]>([]);
const previewPermissions = ref<{ code: string; label: string }[]>([]);

const roleForm = ref({
  id: 0,
  code: "",
  name: "",
  type: "DEPARTMENT"
});

const roleFormTitle = computed(() => (roleForm.value.id ? "编辑角色" : "新增角色"));

const roleTypeLabel = (value?: string) => (value === "SYSTEM" ? "系统角色" : "部门角色");

const loadRoles = async () => {
  try {
    await orgStore.loadRoles();
    if (selectedRole.value) {
      const match = roles.value.find((item) => item.id === selectedRole.value?.id) || null;
      selectedRole.value = match;
      if (match) {
        await loadRolePermissions(match.id);
      }
    }
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "角色列表加载失败");
  }
};

const selectRole = async (role: Role) => {
  selectedRole.value = role;
  await loadRolePermissions(role.id);
};

const openRoleForm = (role?: Role) => {
  if (role) {
    roleForm.value = { id: role.id, code: role.code, name: role.name, type: role.type };
  } else {
    roleForm.value = { id: 0, code: "", name: "", type: "DEPARTMENT" };
  }
  roleFormVisible.value = true;
};

const saveRole = async () => {
  if (!canManage.value) {
    ElMessage.error("当前账号没有角色管理权限");
    return;
  }
  if (!roleForm.value.code || !roleForm.value.name) {
    ElMessage.error("请填写角色编码与名称");
    return;
  }
  try {
    if (roleForm.value.id) {
      const payload = { name: roleForm.value.name, type: roleForm.value.type };
      await orgApi.updateRole(roleForm.value.id, payload);
      ElMessage.success("角色已更新");
    } else {
      const payload = { code: roleForm.value.code, name: roleForm.value.name, type: roleForm.value.type };
      await orgApi.createRole(payload);
      ElMessage.success("角色已创建");
    }
    roleFormVisible.value = false;
    await orgStore.refreshRoles();
    await loadRoles();
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "角色保存失败");
  }
};

const removeRole = async (role: Role) => {
  if (!canManage.value) {
    ElMessage.error("当前账号没有角色管理权限");
    return;
  }
  try {
    await orgApi.deleteRole(role.id);
    ElMessage.success("角色已删除");
    if (selectedRole.value?.id === role.id) {
      selectedRole.value = null;
      previewPermissions.value = [];
    }
    await orgStore.refreshRoles();
    await loadRoles();
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "角色删除失败");
  }
};

const openPermission = async (role: Role) => {
  selectedRole.value = role;
  await loadRolePermissions(role.id);
  permissionVisible.value = true;
};

const loadRolePermissions = async (roleId: number) => {
  try {
    const resp = await orgApi.listRolePermissions(roleId);
    if (resp.success) {
      selectedPermissions.value = resp.data;
      previewPermissions.value = permissionOptions.filter((item) => resp.data.includes(item.code));
    }
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "角色权限加载失败");
  }
};

const savePermissions = async () => {
  if (!canManage.value) {
    ElMessage.error("当前账号没有权限配置权限");
    return;
  }
  if (!selectedRole.value) return;
  try {
    await orgApi.updateRolePermissions(selectedRole.value.id, selectedPermissions.value);
    ElMessage.success("权限已保存");
    await orgStore.refreshRoles();
    permissionVisible.value = false;
    previewPermissions.value = permissionOptions.filter((item) => selectedPermissions.value.includes(item.code));
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "权限保存失败");
  }
};

onMounted(loadRoles);
</script>

<style scoped>
.role-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
}

.page-sub {
  color: #6b7c86;
  margin-top: 6px;
}

.page-actions {
  display: flex;
  gap: 12px;
}

.page-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 16px;
}

.panel {
  background: #f9fafb;
  border: 1px solid #e3e8ec;
  border-radius: 14px;
  padding: 18px;
  min-width: 0;
}

.panel-title {
  font-weight: 700;
  margin-bottom: 12px;
}

.panel-empty {
  color: #8a97a3;
  padding: 18px 0;
}

.permission-preview {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.preview-header {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.preview-title {
  font-size: 18px;
  font-weight: 700;
}

.preview-sub {
  color: #6b7c86;
}

.permission-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.permission-dialog {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.permission-tip {
  color: #4b5563;
}

.permission-group {
  background: #f8fafc;
  border-radius: 12px;
  padding: 12px;
  border: 1px solid #e2e8f0;
}

.group-title {
  font-weight: 600;
  margin-bottom: 8px;
  color: #0b4f6c;
}
</style>
