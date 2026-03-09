<template>
  <div class="admin-page user-page">
    <section class="admin-header">
      <div class="admin-heading">
        <div class="admin-title">用户管理</div>
        <div class="admin-subtitle">维护账号、部门归属与角色分配，控制系统的菜单展示与操作权限</div>
      </div>
      <div class="admin-actions">
        <el-select v-model="filters.departmentId" placeholder="按部门筛选" clearable style="width: 180px">
          <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
        </el-select>
        <el-button size="small" :disabled="!canManage" @click="openUserForm()">
          <el-icon><Plus /></el-icon>
          <span>新增用户</span>
        </el-button>
      </div>
    </section>

    <section class="admin-card">
      <el-table :data="users" size="small" height="540" @row-click="selectUser">
        <el-table-column prop="username" label="账号" width="140" />
        <el-table-column prop="displayName" label="姓名" width="140" />
        <el-table-column prop="departmentId" label="部门" min-width="160">
          <template #default="scope">{{ departmentName(scope.row.departmentId) }}</template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="phone" label="电话" width="150" />
        <el-table-column prop="active" label="状态" width="80">
          <template #default="scope">{{ scope.row.active ? "启用" : "停用" }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="190">
          <template #default="scope">
            <div class="table-actions">
              <el-button link type="primary" :disabled="!canManage" @click.stop="openUserForm(scope.row)">
                <el-icon><Edit /></el-icon>
                <span>编辑</span>
              </el-button>
              <el-button link type="primary" :disabled="!canManage" @click.stop="openUserRoles(scope.row)">
                <el-icon><Key /></el-icon>
                <span>分配角色</span>
              </el-button>
              <el-button link type="danger" :disabled="!canManage" @click.stop="deactivate(scope.row)">
                <el-icon><Close /></el-icon>
                <span>停用</span>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="userFormVisible" width="min(640px, 92vw)" :title="userFormTitle">
      <el-form :model="userForm" label-width="100px">
        <el-form-item label="账号">
          <el-input v-model="userForm.username" :disabled="!!userForm.id" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="userForm.displayName" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="userForm.password" type="password" placeholder="编辑时可留空" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="userForm.departmentId" clearable style="width: 240px">
            <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userForm.email" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="userForm.phone" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="userForm.active" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userFormVisible = false">
          <el-icon><Close /></el-icon>
          <span>取消</span>
        </el-button>
        <el-button type="primary" :disabled="!canManage" @click="saveUser">
          <el-icon><Check /></el-icon>
          <span>保存</span>
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roleAssignVisible" width="min(520px, 92vw)" title="分配角色">
      <div v-if="selectedUser" class="role-assign">
        <div class="assign-title">{{ selectedUser.displayName }}（{{ selectedUser.username }}）</div>
        <el-checkbox-group v-model="selectedRoleIds">
          <el-checkbox v-for="role in roles" :key="role.id" :label="role.id">
            {{ role.name }}
          </el-checkbox>
        </el-checkbox-group>
      </div>
      <template #footer>
        <el-button @click="roleAssignVisible = false">
          <el-icon><Close /></el-icon>
          <span>取消</span>
        </el-button>
        <el-button type="primary" :disabled="!canManage" @click="saveUserRoles">
          <el-icon><Check /></el-icon>
          <span>保存</span>
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from "vue";
import { storeToRefs } from "pinia";
import { ElMessage } from "element-plus";
import { Check, Close, Edit, Key, Plus } from "@element-plus/icons-vue";
import { orgApi, type UserAccount } from "../api/org";
import { useOrgStore } from "../store/org";
import { useAuthStore } from "../store/auth";

const orgStore = useOrgStore();
const auth = useAuthStore();
const { departments, roles } = storeToRefs(orgStore);
const canManage = computed(() => auth.hasPermission("org:manage"));
const users = ref<UserAccount[]>([]);
const selectedUser = ref<UserAccount | null>(null);

const userFormVisible = ref(false);
const roleAssignVisible = ref(false);
const selectedRoleIds = ref<number[]>([]);

const filters = reactive({
  departmentId: undefined as number | undefined
});

const userForm = reactive({
  id: 0,
  username: "",
  displayName: "",
  password: "",
  departmentId: undefined as number | undefined,
  email: "",
  phone: "",
  active: true
});

const userFormTitle = computed(() => (userForm.id ? "编辑用户" : "新增用户"));

const loadUsers = async () => {
  try {
    const resp = await orgApi.listUsers({ page: 0, size: 200, departmentId: filters.departmentId });
    if (resp.success) {
      users.value = resp.data.items;
    }
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "用户列表加载失败");
  }
};

const loadDepartments = async () => {
  try {
    await orgStore.loadDepartments();
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "部门数据加载失败");
  }
};

const loadRoles = async () => {
  try {
    await orgStore.loadRoles();
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "角色数据加载失败");
  }
};

const departmentName = (id?: number) => departments.value.find((dept) => dept.id === id)?.name ?? "";

const selectUser = (user: UserAccount) => {
  selectedUser.value = user;
};

const openUserForm = (user?: UserAccount) => {
  if (user) {
    Object.assign(userForm, {
      id: user.id,
      username: user.username,
      displayName: user.displayName,
      password: "",
      departmentId: user.departmentId,
      email: user.email ?? "",
      phone: user.phone ?? "",
      active: user.active
    });
  } else {
    Object.assign(userForm, {
      id: 0,
      username: "",
      displayName: "",
      password: "",
      departmentId: undefined,
      email: "",
      phone: "",
      active: true
    });
  }
  userFormVisible.value = true;
};

const saveUser = async () => {
  if (!canManage.value) {
    ElMessage.error("当前账号没有用户管理权限");
    return;
  }
  if (!userForm.username || !userForm.displayName) {
    ElMessage.error("请填写账号与姓名");
    return;
  }
  if (!userForm.id && !userForm.password) {
    ElMessage.error("新建用户必须设置密码");
    return;
  }
  try {
    if (userForm.id) {
      await orgApi.updateUser(userForm.id, {
        displayName: userForm.displayName,
        password: userForm.password || undefined,
        departmentId: userForm.departmentId ?? null,
        email: userForm.email,
        phone: userForm.phone,
        active: userForm.active
      });
      ElMessage.success("用户已更新");
    } else {
      await orgApi.createUser({
        username: userForm.username,
        displayName: userForm.displayName,
        password: userForm.password,
        departmentId: userForm.departmentId ?? null,
        email: userForm.email,
        phone: userForm.phone
      });
      ElMessage.success("用户已创建");
    }
    userFormVisible.value = false;
    await orgStore.refreshUsers();
    await loadUsers();
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "用户保存失败");
  }
};

const deactivate = async (user: UserAccount) => {
  if (!canManage.value) {
    ElMessage.error("当前账号没有用户管理权限");
    return;
  }
  try {
    await orgApi.deactivateUser(user.id);
    ElMessage.success("用户已停用");
    await orgStore.refreshUsers();
    await loadUsers();
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "停用用户失败");
  }
};

const openUserRoles = async (user: UserAccount) => {
  selectedUser.value = user;
  try {
    const resp = await orgApi.listUserRoles(user.id);
    if (resp.success) {
      selectedRoleIds.value = resp.data;
    }
    roleAssignVisible.value = true;
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "用户角色加载失败");
  }
};

const saveUserRoles = async () => {
  if (!canManage.value) {
    ElMessage.error("当前账号没有用户管理权限");
    return;
  }
  if (!selectedUser.value) return;
  try {
    await orgApi.assignRoles(selectedUser.value.id, selectedRoleIds.value);
    ElMessage.success("角色已分配");
    await orgStore.refreshUsers();
    roleAssignVisible.value = false;
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "角色分配失败");
  }
};

watch(() => filters.departmentId, loadUsers);

onMounted(async () => {
  await loadDepartments();
  await loadRoles();
  await loadUsers();
});
</script>

<style scoped>
.table-actions,
.role-assign {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.role-assign {
  flex-direction: column;
}

.assign-title {
  font-size: 13px;
  font-weight: 700;
  color: #1f3447;
}
</style>
