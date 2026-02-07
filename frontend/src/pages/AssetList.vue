<template>
  <div class="asset-page">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="success" @click="openCreate">
          <el-icon><Plus /></el-icon>
          <span>新增资产</span>
        </el-button>
        <el-input v-model="filters.keyword" placeholder="搜索资产" style="width: 220px" />
        <el-select
          v-model="filters.category"
          placeholder="类别"
          clearable
          filterable
          style="width: 180px"
        >
          <el-option-group v-for="group in assetCategoryGroups" :key="group.label" :label="group.label">
            <el-option v-for="item in group.options" :key="item" :label="item" :value="item" />
          </el-option-group>
        </el-select>
        <el-select v-model="filters.status" placeholder="状态" clearable style="width: 160px">
          <el-option label="在库" value="IN_STOCK" />
          <el-option label="在用" value="IN_USE" />
          <el-option label="闲置" value="IDLE" />
          <el-option label="维修" value="MAINTENANCE" />
          <el-option label="报废" value="SCRAPPED" />
          <el-option label="处置" value="DISPOSED" />
        </el-select>
        <el-button type="primary" @click="load">
          <el-icon><Search /></el-icon>
          <span>搜索</span>
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-upload class="upload" action="" :show-file-list="false" :http-request="handleImport">
          <el-button>
            <el-icon><Upload /></el-icon>
            <span>导入表格</span>
          </el-button>
        </el-upload>
        <el-button @click="downloadTemplate">
          <el-icon><Download /></el-icon>
          <span>下载模板</span>
        </el-button>
        <el-button @click="exportExcel">
          <el-icon><Download /></el-icon>
          <span>导出表格</span>
        </el-button>
      </div>
    </div>

    <el-table :data="items" height="520" stripe @row-click="openDetail">
      <el-table-column prop="assetCode" label="资产编号" width="150" />
      <el-table-column prop="deviceCode" label="设备编号" width="150">
        <template #default="scope">{{ safeText(scope.row.deviceCode) }}</template>
      </el-table-column>
      <el-table-column prop="name" label="名称" min-width="160">
        <template #default="scope">{{ safeText(scope.row.name) }}</template>
      </el-table-column>
      <el-table-column prop="type" label="类型" width="100">
        <template #default="scope">{{ typeLabel(scope.row.type) }}</template>
      </el-table-column>
      <el-table-column prop="category" label="类别" width="140">
        <template #default="scope">{{ safeText(scope.row.category) }}</template>
      </el-table-column>
      <el-table-column prop="useDepartmentName" label="使用部门" width="140">
        <template #default="scope">{{ departmentLabel(scope.row) }}</template>
      </el-table-column>
      <el-table-column prop="usePersonName" label="使用人" width="120">
        <template #default="scope">{{ safeText(scope.row.usePersonName) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">{{ statusLabel(scope.row.status) }}</template>
      </el-table-column>
      <el-table-column prop="location" label="存放地点" width="140">
        <template #default="scope">{{ safeText(scope.row.location) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="scope">
          <el-button size="small" @click.stop="openEdit(scope.row)">
            <el-icon><Edit /></el-icon>
            <span>编辑</span>
          </el-button>
          <el-button size="small" type="danger" @click.stop="remove(scope.row)">
            <el-icon><Delete /></el-icon>
            <span>删除</span>
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="detailVisible" width="min(920px, 95vw)" title="资产详情">
      <div v-if="detail" class="detail-grid">
        <div>
          <div class="detail-label">资产编号</div>
          <div class="detail-value">{{ detail.assetCode }}</div>
        </div>
        <div>
          <div class="detail-label">设备编号</div>
          <div class="detail-value">{{ safeText(detail.deviceCode) }}</div>
        </div>
        <div>
          <div class="detail-label">名称</div>
          <div class="detail-value">{{ safeText(detail.name) }}</div>
        </div>
        <div>
          <div class="detail-label">类型</div>
          <div class="detail-value">{{ typeLabel(detail.type) }}</div>
        </div>
        <div>
          <div class="detail-label">状态</div>
          <div class="detail-value">{{ statusLabel(detail.status) }}</div>
        </div>
        <div>
          <div class="detail-label">类别</div>
          <div class="detail-value">{{ safeText(detail.category) }}</div>
        </div>
        <div>
          <div class="detail-label">使用部门</div>
          <div class="detail-value">{{ departmentLabel(detail) }}</div>
        </div>
        <div>
          <div class="detail-label">使用人</div>
          <div class="detail-value">{{ safeText(detail.usePersonName) }}</div>
        </div>
        <div>
          <div class="detail-label">存放地点</div>
          <div class="detail-value">{{ safeText(detail.location) }}</div>
        </div>
        <div>
          <div class="detail-label">采购时间</div>
          <div class="detail-value">{{ detail.purchaseDate }}</div>
        </div>
        <div>
          <div class="detail-label">原值</div>
          <div class="detail-value">{{ detail.originalValue }}</div>
        </div>
        <div>
          <div class="detail-label">备注</div>
          <div class="detail-value">{{ safeText(detail.remark) }}</div>
        </div>
      </div>

      <div v-if="detail?.type === 'COMPUTER'" class="detail-section">
        <div class="section-title">电脑信息</div>
        <div class="detail-grid">
          <div>
            <div class="detail-label">处理器</div>
            <div class="detail-value">{{ detail.computerDetail?.cpu }}</div>
          </div>
          <div>
            <div class="detail-label">内存</div>
            <div class="detail-value">{{ detail.computerDetail?.memory }}</div>
          </div>
          <div>
            <div class="detail-label">硬盘容量</div>
            <div class="detail-value">{{ detail.computerDetail?.storage }}</div>
          </div>
          <div>
            <div class="detail-label">硬盘类型</div>
            <div class="detail-value">{{ detail.computerDetail?.diskType }}</div>
          </div>
          <div>
            <div class="detail-label">硬盘序列号</div>
            <div class="detail-value">{{ detail.computerDetail?.diskSerialNumber }}</div>
          </div>
          <div>
            <div class="detail-label">显卡类型</div>
            <div class="detail-value">{{ detail.computerDetail?.graphics }}</div>
          </div>
          <div>
            <div class="detail-label">显示器尺寸</div>
            <div class="detail-value">{{ detail.computerDetail?.monitorSize }}</div>
          </div>
          <div>
            <div class="detail-label">操作系统</div>
            <div class="detail-value">{{ detail.computerDetail?.os }}</div>
          </div>
          <div>
            <div class="detail-label">系统安装日期</div>
            <div class="detail-value">{{ detail.computerDetail?.osInstallDate }}</div>
          </div>
          <div>
            <div class="detail-label">IP地址</div>
            <div class="detail-value">{{ detail.computerDetail?.ipAddress }}</div>
          </div>
          <div>
            <div class="detail-label">网卡地址</div>
            <div class="detail-value">{{ detail.computerDetail?.macAddress }}</div>
          </div>
          <div>
            <div class="detail-label">U口是否封禁</div>
            <div class="detail-value">{{ detail.computerDetail?.usbBlocked ? "是" : "否" }}</div>
          </div>
          <div>
            <div class="detail-label">质保截止日期</div>
            <div class="detail-value">{{ detail.computerDetail?.warrantyEndDate }}</div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">
          <el-icon><Close /></el-icon>
          <span>关闭</span>
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="formVisible" width="min(900px, 95vw)" :title="formTitle">
      <el-form :model="form" label-width="140px">
        <div class="form-section">
          <div class="section-title">基础信息</div>
          <el-form-item label="资产类型">
            <el-select v-model="form.type" style="width: 240px">
              <el-option label="电脑" value="COMPUTER" />
              <el-option label="办公设备" value="PHYSICAL" />
            </el-select>
          </el-form-item>
          <el-form-item label="资产编号">
            <el-input v-model="form.assetCode" placeholder="留空自动生成" />
          </el-form-item>
          <el-form-item label="设备编号">
            <el-input v-model="form.deviceCode" placeholder="填写设备编号" />
          </el-form-item>
          <el-form-item label="名称">
            <el-input v-model="form.name" />
          </el-form-item>
          <el-form-item label="类别">
            <el-select
              v-model="form.category"
              filterable
              allow-create
              default-first-option
              placeholder="选择或输入类别"
              style="width: 240px"
            >
              <el-option-group v-for="group in assetCategoryGroups" :key="group.label" :label="group.label">
                <el-option v-for="item in group.options" :key="item" :label="item" :value="item" />
              </el-option-group>
            </el-select>
          </el-form-item>
          <el-form-item label="存放地点">
            <el-input v-model="form.location" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="form.status" style="width: 240px">
              <el-option label="在库" value="IN_STOCK" />
              <el-option label="在用" value="IN_USE" />
              <el-option label="闲置" value="IDLE" />
              <el-option label="维修" value="MAINTENANCE" />
              <el-option label="报废" value="SCRAPPED" />
              <el-option label="处置" value="DISPOSED" />
            </el-select>
          </el-form-item>
          <el-form-item label="采购时间">
            <el-date-picker v-model="form.purchaseDate" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="原值">
            <el-input v-model="form.originalValue" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" rows="3" />
          </el-form-item>
        </div>

        <div class="form-section">
          <div class="section-title">使用信息</div>
          <el-form-item label="使用部门">
            <el-select v-model="form.departmentId" filterable clearable placeholder="选择部门" style="width: 240px">
              <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="使用人">
            <el-input v-model="form.usePersonName" placeholder="填写使用人" />
          </el-form-item>
          <el-form-item label="开始使用日期">
            <el-date-picker v-model="form.startUseDate" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
        </div>

        <div v-if="form.type === 'COMPUTER'" class="form-section">
          <div class="section-title">电脑信息</div>
          <el-form-item label="处理器">
            <el-input v-model="form.computerDetail.cpu" />
          </el-form-item>
          <el-form-item label="内存">
            <el-input v-model="form.computerDetail.memory" />
          </el-form-item>
          <el-form-item label="硬盘容量">
            <el-input v-model="form.computerDetail.storage" />
          </el-form-item>
          <el-form-item label="硬盘类型">
            <el-input v-model="form.computerDetail.diskType" />
          </el-form-item>
          <el-form-item label="硬盘序列号">
            <el-input v-model="form.computerDetail.diskSerialNumber" />
          </el-form-item>
          <el-form-item label="显卡类型">
            <el-input v-model="form.computerDetail.graphics" />
          </el-form-item>
          <el-form-item label="显示器尺寸">
            <el-input v-model="form.computerDetail.monitorSize" />
          </el-form-item>
          <el-form-item label="操作系统">
            <el-input v-model="form.computerDetail.os" />
          </el-form-item>
          <el-form-item label="系统安装日期">
            <el-date-picker v-model="form.computerDetail.osInstallDate" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="IP地址">
            <el-input v-model="form.computerDetail.ipAddress" />
          </el-form-item>
          <el-form-item label="网卡地址">
            <el-input v-model="form.computerDetail.macAddress" />
          </el-form-item>
          <el-form-item label="U口是否封禁">
            <el-switch v-model="form.computerDetail.usbBlocked" />
          </el-form-item>
          <el-form-item label="质保截止日期">
            <el-date-picker v-model="form.computerDetail.warrantyEndDate" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
        </div>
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
import { onMounted, reactive, ref, computed, watch } from "vue";
import { storeToRefs } from "pinia";
import { ElMessage } from "element-plus";
import { assetApi, type AssetListItem, type AssetDetail } from "../api/asset";
import { assetCategoryGroups } from "../constants/assetCategories";
import { useOrgStore } from "../store/org";
import { Check, Close, Delete, Download, Edit, Plus, Search, Upload } from "@element-plus/icons-vue";

const filters = reactive({
  keyword: "",
  category: "",
  status: ""
});

const orgStore = useOrgStore();
const { departments } = storeToRefs(orgStore);
const items = ref<AssetListItem[]>([]);
const detail = ref<AssetDetail | null>(null);
const detailVisible = ref(false);

const formVisible = ref(false);
const formTitle = computed(() => (form.id ? "编辑资产" : "新增资产"));
const typeLabelMap: Record<string, string> = {
  COMPUTER: "电脑",
  PHYSICAL: "办公设备"
};
const statusLabelMap: Record<string, string> = {
  IN_STOCK: "在库",
  IN_USE: "在用",
  IDLE: "闲置",
  MAINTENANCE: "维修",
  SCRAPPED: "报废",
  DISPOSED: "处置"
};
const typeLabel = (value: string) => typeLabelMap[value] ?? value;
const statusLabel = (value: string) => statusLabelMap[value] ?? value;

const form = reactive<any>({
  id: 0,
  type: "COMPUTER",
  assetCode: "",
  deviceCode: "",
  name: "",
  category: "",
  location: "",
  useDepartmentName: "",
  departmentId: undefined as number | undefined,
  usePersonName: "",
  status: "IN_STOCK",
  purchaseDate: "",
  startUseDate: "",
  originalValue: "",
  remark: "",
  computerDetail: {
    cpu: "",
    memory: "",
    storage: "",
    diskType: "",
    diskSerialNumber: "",
    graphics: "",
    monitorSize: "",
    os: "",
    osInstallDate: "",
    ipAddress: "",
    macAddress: "",
    usbBlocked: false,
    warrantyEndDate: ""
  }
});

const normalizeOptionalText = (value: unknown) => {
  if (value === null || value === undefined) return undefined;
  const text = String(value).trim();
  return text === "" ? undefined : text;
};

const normalizeOptionalNumber = (value: unknown) => {
  if (value === null || value === undefined) return undefined;
  const text = String(value).trim();
  if (text === "") return undefined;
  const parsed = Number(text);
  return Number.isFinite(parsed) ? parsed : undefined;
};

const toNullableDate = (value: unknown) => {
  const text = normalizeOptionalText(value);
  return text ?? null;
};

const errorMessage = (err: any, fallback: string) =>
  err?.response?.data?.message || err?.message || fallback;

const load = async () => {
  try {
    const response = await assetApi.list({
      keyword: filters.keyword || undefined,
      category: filters.category || undefined,
      status: filters.status || undefined,
      page: 0,
      size: 200
    });
    if (response.success) {
      items.value = response.data.items;
    }
  } catch (err: any) {
    ElMessage.error(errorMessage(err, "资产列表加载失败"));
  }
};

const openDetail = async (row: AssetListItem) => {
  try {
    const response = await assetApi.get(row.id);
    if (response.success) {
      detail.value = response.data;
      detailVisible.value = true;
    }
  } catch (err: any) {
    ElMessage.error(errorMessage(err, "资产详情加载失败"));
  }
};

const resetComputerDetail = () => ({
  cpu: "",
  memory: "",
  storage: "",
  diskType: "",
  diskSerialNumber: "",
  graphics: "",
  monitorSize: "",
  os: "",
  osInstallDate: "",
  ipAddress: "",
  macAddress: "",
  usbBlocked: false,
  warrantyEndDate: ""
});

const departmentName = (id?: number | null) => {
  if (!id) return "";
  return departments.value.find((dept) => dept.id === id)?.name ?? "";
};

const departmentLabel = (asset?: { useDepartmentName?: string; departmentId?: number | null }) => {
  if (!asset) return "";
  return safeText(asset.useDepartmentName) || departmentName(asset.departmentId) || "";
};

const openCreate = () => {
  Object.assign(form, {
    id: 0,
    type: "COMPUTER",
    assetCode: "",
    deviceCode: "",
    name: "",
    category: "",
    location: "",
    useDepartmentName: "",
    departmentId: undefined,
    usePersonName: "",
    status: "IN_STOCK",
    purchaseDate: "",
    startUseDate: "",
    originalValue: "",
    remark: "",
    computerDetail: resetComputerDetail()
  });
  formVisible.value = true;
};

const openEdit = async (row: AssetListItem) => {
  try {
    const response = await assetApi.get(row.id);
    if (response.success) {
      Object.assign(form, response.data);
      if (!form.computerDetail) {
        form.computerDetail = resetComputerDetail();
      }
      if (!form.departmentId && form.useDepartmentName) {
        const match = departments.value.find((dept) => dept.name === form.useDepartmentName);
        if (match) {
          form.departmentId = match.id;
        }
      }
      if (form.departmentId && !form.useDepartmentName) {
        form.useDepartmentName = departmentName(form.departmentId);
      }
      formVisible.value = true;
    }
  } catch (err: any) {
    ElMessage.error(errorMessage(err, "资产编辑数据加载失败"));
  }
};

const save = async () => {
  if (!normalizeOptionalText(form.name)) {
    ElMessage.error("请填写资产名称");
    return;
  }
  const payload: Record<string, any> = {
    ...form,
    name: normalizeOptionalText(form.name),
    type: form.type || "COMPUTER",
    assetCode: normalizeOptionalText(form.assetCode),
    deviceCode: normalizeOptionalText(form.deviceCode),
    category: normalizeOptionalText(form.category),
    location: normalizeOptionalText(form.location),
    usePersonName: normalizeOptionalText(form.usePersonName),
    departmentId: normalizeOptionalNumber(form.departmentId) ?? null,
    useDepartmentName: normalizeOptionalText(form.useDepartmentName),
    status: form.status || "IN_STOCK",
    purchaseDate: toNullableDate(form.purchaseDate),
    startUseDate: toNullableDate(form.startUseDate),
    originalValue: normalizeOptionalNumber(form.originalValue),
    remark: normalizeOptionalText(form.remark),
    computerDetail: form.type === "COMPUTER"
      ? {
          cpu: normalizeOptionalText(form.computerDetail?.cpu),
          memory: normalizeOptionalText(form.computerDetail?.memory),
          storage: normalizeOptionalText(form.computerDetail?.storage),
          diskType: normalizeOptionalText(form.computerDetail?.diskType),
          diskSerialNumber: normalizeOptionalText(form.computerDetail?.diskSerialNumber),
          graphics: normalizeOptionalText(form.computerDetail?.graphics),
          monitorSize: normalizeOptionalText(form.computerDetail?.monitorSize),
          os: normalizeOptionalText(form.computerDetail?.os),
          osInstallDate: toNullableDate(form.computerDetail?.osInstallDate),
          ipAddress: normalizeOptionalText(form.computerDetail?.ipAddress),
          macAddress: normalizeOptionalText(form.computerDetail?.macAddress),
          usbBlocked: Boolean(form.computerDetail?.usbBlocked),
          warrantyEndDate: toNullableDate(form.computerDetail?.warrantyEndDate)
        }
      : null
  };
  if (payload.departmentId && !payload.useDepartmentName) {
    payload.useDepartmentName = departmentName(payload.departmentId);
  }
  if (!payload.id) {
    delete payload.id;
  }
  if (!payload.assetCode) {
    delete payload.assetCode;
  }
  try {
    if (payload.id) {
      await assetApi.update(payload.id, payload);
      ElMessage.success("资产已更新");
    } else {
      await assetApi.create(payload);
      ElMessage.success("资产已创建");
    }
    formVisible.value = false;
    await load();
  } catch (err: any) {
    ElMessage.error(errorMessage(err, "保存失败，请检查填写内容"));
  }
};

watch(
  () => form.departmentId,
  (value) => {
    if (value) {
      form.useDepartmentName = departmentName(value);
    } else {
      form.useDepartmentName = "";
    }
  }
);

const remove = async (row: AssetListItem) => {
  try {
    await assetApi.remove(row.id);
    ElMessage.success("资产已删除");
    await load();
  } catch (err: any) {
    ElMessage.error(errorMessage(err, "删除失败"));
  }
};

const exportExcel = async () => {
  try {
    const blob = await assetApi.export({
      keyword: filters.keyword || undefined,
      category: filters.category || undefined,
      status: filters.status || undefined
    });
    const url = URL.createObjectURL(blob as unknown as Blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "资产台账.xlsx";
    link.click();
    URL.revokeObjectURL(url);
  } catch (err: any) {
    ElMessage.error(errorMessage(err, "导出失败"));
  }
};

const handleImport = async (options: any) => {
  try {
    const response = await assetApi.import(options.file);
    if (response.success) {
      if (response.data.errors && response.data.errors.length > 0) {
        ElMessage.error(response.data.errors[0]);
        return;
      }
      ElMessage.success(`导入成功：新增 ${response.data.created}，更新 ${response.data.updated}`);
      await load();
    }
  } catch (err: any) {
    const message = err?.response?.data?.message || "导入失败，请检查文件格式";
    ElMessage.error(message);
  }
};

const downloadTemplate = async () => {
  try {
    const blob = await assetApi.downloadTemplate();
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "资产导入模板.xlsx";
    link.click();
    URL.revokeObjectURL(url);
  } catch (err: any) {
    ElMessage.error(errorMessage(err, "模板下载失败"));
  }
};

const safeText = (value?: string | null) => {
  if (!value) return "";
  if (value.includes("??") || value.includes("\uFFFD")) {
    return "数据异常，请重新录入";
  }
  return value;
};

onMounted(async () => {
  await orgStore.loadDepartments();
  await load();
});
</script>

<style scoped>
.asset-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px 24px;
  padding: 12px 0;
}

.detail-section {
  margin-top: 24px;
}

.form-section {
  margin-bottom: 18px;
  padding-bottom: 6px;
  border-bottom: 1px dashed #e4edf3;
}

.section-title {
  font-weight: 700;
  margin-bottom: 12px;
  color: #0b4f6c;
}

.detail-label {
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  color: #6b7c87;
}

.detail-value {
  font-size: 15px;
  font-weight: 600;
  color: #0b1f29;
}
</style>
