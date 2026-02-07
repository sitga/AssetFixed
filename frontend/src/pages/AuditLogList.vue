<template>
  <div class="audit-page">
    <div class="page-header">
      <div>
        <div class="page-title">审计日志</div>
        <div class="page-sub">查看系统关键操作记录与访问轨迹</div>
      </div>
      <div class="page-actions">
        <el-button @click="resetFilters">
          <el-icon><RefreshLeft /></el-icon>
          <span>重置</span>
        </el-button>
        <el-button @click="load">
          <el-icon><Refresh /></el-icon>
          <span>刷新</span>
        </el-button>
      </div>
    </div>

    <div class="panel">
      <div class="filter-row">
        <el-input v-model="filters.action" placeholder="操作动作（如 ASSET_CREATE）" clearable style="width: 220px" />
        <el-input v-model="filters.resourceType" placeholder="资源类型（如 ASSET）" clearable style="width: 220px" />
        <el-input
          v-model="filters.resourceId"
          placeholder="资源ID"
          clearable
          style="width: 180px"
          @keyup.enter="load"
        />
        <el-button @click="load">
          <el-icon><Search /></el-icon>
          <span>查询</span>
        </el-button>
      </div>

      <el-table :data="items" size="small" v-loading="loading" height="480">
        <el-table-column prop="id" label="编号" width="90" />
        <el-table-column prop="createdAt" label="时间" width="180">
          <template #default="scope">{{ formatTime(scope.row.createdAt) }}</template>
        </el-table-column>
        <el-table-column prop="username" label="操作人" width="130">
          <template #default="scope">{{ scope.row.username || "-" }}</template>
        </el-table-column>
        <el-table-column prop="action" label="动作" width="180" />
        <el-table-column prop="resourceType" label="资源类型" width="120">
          <template #default="scope">{{ scope.row.resourceType || "-" }}</template>
        </el-table-column>
        <el-table-column prop="resourceId" label="资源ID" width="110">
          <template #default="scope">{{ scope.row.resourceId ?? "-" }}</template>
        </el-table-column>
        <el-table-column prop="detail" label="详情" min-width="240">
          <template #default="scope">{{ scope.row.detail || "-" }}</template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :total="total"
          :page-size="size"
          :current-page="page + 1"
          :page-sizes="[10, 20, 50, 100]"
          @current-change="onPageChange"
          @size-change="onSizeChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { auditApi, type AuditLogItem } from "../api/audit";
import { Refresh, RefreshLeft, Search } from "@element-plus/icons-vue";

const loading = ref(false);
const items = ref<AuditLogItem[]>([]);
const total = ref(0);
const page = ref(0);
const size = ref(20);

const filters = reactive({
  action: "",
  resourceType: "",
  resourceId: ""
});

const formatTime = (value?: string | null) => {
  if (!value) return "-";
  return value.replace("T", " ").replace("Z", "");
};

const load = async () => {
  loading.value = true;
  try {
    const resp = await auditApi.list({
      page: page.value,
      size: size.value,
      action: filters.action || undefined,
      resourceType: filters.resourceType || undefined,
      resourceId: filters.resourceId ? Number(filters.resourceId) : undefined
    });
    if (resp.success) {
      items.value = resp.data.items;
      total.value = resp.data.total;
    }
  } catch (error: any) {
    ElMessage.error(error?.response?.data?.message || "加载审计日志失败");
  } finally {
    loading.value = false;
  }
};

const onPageChange = (nextPage: number) => {
  page.value = nextPage - 1;
  load();
};

const onSizeChange = (nextSize: number) => {
  size.value = nextSize;
  page.value = 0;
  load();
};

const resetFilters = () => {
  filters.action = "";
  filters.resourceType = "";
  filters.resourceId = "";
  page.value = 0;
  load();
};

onMounted(load);
</script>

<style scoped>
.audit-page {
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

.page-actions {
  display: flex;
  gap: 10px;
}

.panel {
  background: #f9fafb;
  border: 1px solid #e3e8ec;
  border-radius: 14px;
  padding: 16px;
}

.filter-row {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}
</style>
