<template>
  <div class="admin-page dept-page">
    <section class="admin-header">
      <div class="admin-heading">
        <div class="admin-title">部门管理</div>
        <div class="admin-subtitle">维护部门层级、编码与启停状态，供用户和资产模块统一引用</div>
      </div>
      <div class="admin-actions">
        <el-button size="small" :disabled="!canManage" @click="openForm()">
          <el-icon><Plus /></el-icon>
          <span>新增部门</span>
        </el-button>
      </div>
    </section>

    <section class="admin-card">
      <el-table :data="departments" size="small" height="540">
        <el-table-column prop="name" label="部门名称" min-width="180" />
        <el-table-column prop="code" label="部门编码" width="140" />
        <el-table-column prop="parentId" label="上级部门" min-width="180">
          <template #default="scope">{{ departmentName(scope.row.parentId) }}</template>
        </el-table-column>
        <el-table-column prop="path" label="层级路径" min-width="220" show-overflow-tooltip />
        <el-table-column prop="active" label="状态" width="90">
          <template #default="scope">{{ scope.row.active ? "启用" : "停用" }}</template>
        </el-table-column>
        <el-table-column label="操作" width="170">
          <template #default="scope">
            <div class="table-actions">
              <el-button link type="primary" :disabled="!canManage" @click.stop="openForm(scope.row)">
                <el-icon><Edit /></el-icon>
                <span>编辑</span>
              </el-button>
              <el-button link type="danger" :disabled="!canManage" @click.stop="remove(scope.row)">
                <el-icon><Delete /></el-icon>
                <span>删除</span>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="formVisible" width="min(520px, 92vw)" :title="formTitle">
      <el-form :model="form" label-width="90px">
        <el-form-item label="部门名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="部门编码">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="上级部门">
          <el-select v-model="form.parentId" clearable style="width: 240px">
            <el-option v-for="dept in parentOptions" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.active" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">
          <el-icon><Close /></el-icon>
          <span>取消</span>
        </el-button>
        <el-button type="primary" @click="save">
          <el-icon><Check /></el-icon>
          <span>保存</span>
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { storeToRefs } from "pinia";
import { ElMessage, ElMessageBox } from "element-plus";
import { Check, Close, Delete, Edit, Plus } from "@element-plus/icons-vue";
import { orgApi, type Department } from "../api/org";
import { useOrgStore } from "../store/org";
import { useAuthStore } from "../store/auth";

const orgStore = useOrgStore();
const auth = useAuthStore();
const { departments } = storeToRefs(orgStore);
const formVisible = ref(false);
const canManage = computed(() => auth.hasPermission("org:manage"));

const form = reactive({
  id: 0,
  name: "",
  code: "",
  parentId: undefined as number | undefined,
  active: true
});

const formTitle = computed(() => (form.id ? "编辑部门" : "新增部门"));

const departmentName = (id?: number | null) => {
  if (!id) return "-";
  return departments.value.find((dept) => dept.id === id)?.name ?? "-";
};

const parentOptions = computed(() =>
  departments.value.filter((dept) => (form.id ? dept.id !== form.id : true))
);

const load = async () => {
  try {
    await orgStore.loadDepartments();
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "部门列表加载失败");
  }
};

const openForm = (dept?: Department) => {
  if (dept) {
    Object.assign(form, {
      id: dept.id,
      name: dept.name,
      code: dept.code,
      parentId: dept.parentId ?? undefined,
      active: dept.active
    });
  } else {
    Object.assign(form, {
      id: 0,
      name: "",
      code: "",
      parentId: undefined,
      active: true
    });
  }
  formVisible.value = true;
};

const save = async () => {
  if (!canManage.value) {
    ElMessage.error("当前账号没有部门管理权限");
    return;
  }
  if (!form.name || !form.code) {
    ElMessage.error("请填写部门名称和编码");
    return;
  }
  try {
    if (form.id) {
      await orgApi.updateDepartment(form.id, {
        name: form.name,
        code: form.code,
        parentId: form.parentId ?? null,
        active: form.active
      });
      ElMessage.success("部门已更新");
    } else {
      await orgApi.createDepartment({
        name: form.name,
        code: form.code,
        parentId: form.parentId ?? null
      });
      ElMessage.success("部门已创建");
    }
    formVisible.value = false;
    await orgStore.refreshDepartments();
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "保存失败，请检查部门信息");
  }
};

const remove = async (dept: Department) => {
  if (!canManage.value) {
    ElMessage.error("当前账号没有部门管理权限");
    return;
  }
  try {
    await ElMessageBox.confirm("确认删除该部门吗？", "提示", {
      confirmButtonText: "删除",
      cancelButtonText: "取消",
      type: "warning"
    });
  } catch {
    return;
  }
  try {
    await orgApi.deleteDepartment(dept.id);
    ElMessage.success("部门已删除");
    await orgStore.refreshDepartments();
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "删除部门失败");
  }
};

onMounted(load);
</script>

<style scoped>
.table-actions {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}
</style>
