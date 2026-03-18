<template>
  <div class="asset-page">
    <section class="page-head">
      <div class="admin-heading">
        <div class="admin-title">设备台账</div>
        <div class="admin-subtitle">按关键字、部门、类别和状态管理固定资产设备清单</div>
      </div>
      <div class="head-actions">
        <el-upload class="upload" action="" :show-file-list="false" :http-request="handleImport">
          <el-button>
            <el-icon><UploadFilled /></el-icon>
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
        <el-button @click="refreshList">
          <el-icon><Refresh /></el-icon>
          <span>刷新</span>
        </el-button>
      </div>
    </section>

    <section class="filter-panel">
      <div class="filter-row">
        <el-button type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>
          <span>新增设备</span>
        </el-button>
        <el-input
          v-model="filters.keyword"
          class="keyword-input"
          clearable
          placeholder="搜索资产编号、设备编号、名称、部门、使用人"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="filters.type" clearable placeholder="资产类型" class="filter-select">
          <el-option label="电脑" value="COMPUTER" />
          <el-option label="办公设备" value="PHYSICAL" />
        </el-select>
        <el-select v-model="filters.category" clearable filterable placeholder="资产类别" class="filter-select-wide">
          <el-option-group v-for="group in assetCategoryGroups" :key="group.label" :label="group.label">
            <el-option v-for="item in group.options" :key="item" :label="item" :value="item" />
          </el-option-group>
        </el-select>
        <el-select v-model="filters.departmentId" clearable filterable placeholder="使用部门" class="filter-select-wide">
          <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
        </el-select>
        <el-select v-model="filters.status" clearable placeholder="使用状态" class="filter-select">
          <el-option label="在库" value="IN_STOCK" />
          <el-option label="在用" value="IN_USE" />
          <el-option label="闲置" value="IDLE" />
          <el-option label="维修" value="MAINTENANCE" />
          <el-option label="报废" value="SCRAPPED" />
          <el-option label="处置" value="DISPOSED" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          <span>查询</span>
        </el-button>
        <el-button @click="resetFilters">
          <el-icon><RefreshLeft /></el-icon>
          <span>重置</span>
        </el-button>
      </div>

      <div class="summary-strip">
        <div v-for="card in summaryCards" :key="card.label" class="summary-card" :class="card.className">
          <div class="summary-icon">
            <el-icon><component :is="card.icon" /></el-icon>
          </div>
          <div class="summary-body">
            <div class="summary-label">{{ card.label }}</div>
            <div class="summary-value">{{ card.value }}</div>
          </div>
        </div>
      </div>
    </section>

    <section class="table-panel">
      <div class="table-head">
        <div class="table-title">
          <el-icon><List /></el-icon>
          设备列表
        </div>
        <div class="table-meta">
          当前显示第 <strong>{{ rangeStart }} - {{ rangeEnd }}</strong> 条，共 <strong>{{ pagination.total }}</strong> 条
        </div>
      </div>

      <el-table
        :data="items"
        class="asset-table"
        border
        stripe
        size="default"
        height="calc(100vh - 380px)"
        @row-dblclick="openDetail"
      >
        <el-table-column label="资产信息" min-width="300" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="cell-stack">
              <div class="cell-line cell-line-main">
                <span class="asset-name">{{ safeText(row.name) }}</span>
                <el-tag size="small" effect="light" :type="typeTagType(row.type)">
                  {{ typeLabel(row.type) }}
                </el-tag>
              </div>
              <div class="cell-line cell-line-sub">
                <span class="info-tag">
                  <el-icon><Document /></el-icon>
                  {{ row.assetCode }}
                </span>
                <span v-if="row.deviceCode" class="info-tag">
                  <el-icon><Cpu /></el-icon>
                  {{ row.deviceCode }}
                </span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="类别 / 状态" width="180">
          <template #default="{ row }">
            <div class="cell-stack">
              <div class="cell-line">
                <el-icon class="cell-icon"><Folder /></el-icon>
                {{ safeText(row.category) || "-" }}
              </div>
              <div class="cell-line">
                <el-tag size="small" effect="light" :type="statusTagType(row.status)">
                  <el-icon class="tag-icon"><component :is="statusIcon(row.status)" /></el-icon>
                  {{ statusLabel(row.status || "") }}
                </el-tag>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="使用部门 / 使用人" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="cell-stack">
              <div class="cell-line">
                <el-icon class="cell-icon"><OfficeBuilding /></el-icon>
                {{ departmentLabel(row) || "-" }}
              </div>
              <div class="cell-line cell-line-sub">
                <el-icon class="cell-icon"><User /></el-icon>
                {{ safeText(row.usePersonName) || "-" }}
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="存放地点" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="cell-line">
              <el-icon class="cell-icon"><Location /></el-icon>
              {{ safeText(row.location) || "-" }}
            </div>
          </template>
        </el-table-column>

        <el-table-column label="业务备注" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="muted-text">
              <el-icon class="cell-icon"><InfoFilled /></el-icon>
              {{ row.type === "COMPUTER" ? "电子设备" : "办公设备" }}
              <span v-if="safeText(row.category)"> / {{ safeText(row.category) }}</span>
            </span>
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" width="220">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button link type="primary" @click.stop="openDetail(row)">
                <el-icon><View /></el-icon>
                <span>查看</span>
              </el-button>
              <el-button link type="primary" @click.stop="openEdit(row)">
                <el-icon><Edit /></el-icon>
                <span>编辑</span>
              </el-button>
              <el-button link type="danger" @click.stop="remove(row)">
                <el-icon><Delete /></el-icon>
                <span>删除</span>
              </el-button>
            </div>
          </template>
        </el-table-column>

        <template #empty>
          <div class="table-empty">
            <el-icon class="empty-icon"><Box /></el-icon>
            <div class="table-empty-title">暂无设备数据</div>
            <div class="table-empty-sub">可调整筛选条件，或直接新增一条设备资产。</div>
          </div>
        </template>
      </el-table>

      <div class="table-footer">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :current-page="pagination.page"
          :page-size="pagination.size"
          :page-sizes="[20, 50, 100, 200]"
          :total="pagination.total"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </section>

    <el-drawer v-model="detailVisible" size="680px" title="设备详情" destroy-on-close class="detail-drawer">
      <div v-if="detail" class="detail-layout">
        <div class="detail-section">
          <div class="detail-section-header">
            <div class="detail-section-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="detail-section-title">基础信息</div>
          </div>
          <div class="detail-grid">
            <div class="detail-item"><div class="detail-label">资产编号</div><div class="detail-value highlight">{{ detail.assetCode }}</div></div>
            <div class="detail-item"><div class="detail-label">设备编号</div><div class="detail-value">{{ safeText(detail.deviceCode) || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">名称</div><div class="detail-value">{{ safeText(detail.name) || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">类型</div><div class="detail-value"><el-tag size="small" :type="typeTagType(detail.type)">{{ typeLabel(detail.type) }}</el-tag></div></div>
            <div class="detail-item"><div class="detail-label">类别</div><div class="detail-value">{{ safeText(detail.category) || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">状态</div><div class="detail-value"><el-tag size="small" :type="statusTagType(detail.status)">{{ statusLabel(detail.status || "") }}</el-tag></div></div>
            <div class="detail-item"><div class="detail-label">使用部门</div><div class="detail-value">{{ departmentLabel(detail) || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">使用人</div><div class="detail-value">{{ safeText(detail.usePersonName) || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">存放地点</div><div class="detail-value">{{ safeText(detail.location) || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">采购时间</div><div class="detail-value">{{ detail.purchaseDate || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">开始使用日期</div><div class="detail-value">{{ detail.startUseDate || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">原值</div><div class="detail-value highlight">{{ formatCurrency(detail.originalValue) }}</div></div>
            <div class="detail-item detail-item-full"><div class="detail-label">备注</div><div class="detail-value">{{ safeText(detail.remark) || "-" }}</div></div>
          </div>
        </div>

        <div v-if="detail.type === 'COMPUTER'" class="detail-section">
          <div class="detail-section-header">
            <div class="detail-section-icon is-computer">
              <el-icon><Monitor /></el-icon>
            </div>
            <div class="detail-section-title">电脑信息</div>
          </div>
          <div class="detail-grid">
            <div class="detail-item"><div class="detail-label">处理器</div><div class="detail-value">{{ detail.computerDetail?.cpu || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">内存</div><div class="detail-value">{{ detail.computerDetail?.memory || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">硬盘容量</div><div class="detail-value">{{ detail.computerDetail?.storage || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">硬盘类型</div><div class="detail-value">{{ detail.computerDetail?.diskType || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">硬盘序列号</div><div class="detail-value">{{ detail.computerDetail?.diskSerialNumber || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">显卡类型</div><div class="detail-value">{{ detail.computerDetail?.graphics || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">显示器尺寸</div><div class="detail-value">{{ detail.computerDetail?.monitorSize || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">操作系统</div><div class="detail-value">{{ detail.computerDetail?.os || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">系统安装日期</div><div class="detail-value">{{ detail.computerDetail?.osInstallDate || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">IP 地址</div><div class="detail-value highlight">{{ detail.computerDetail?.ipAddress || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">MAC 地址</div><div class="detail-value">{{ detail.computerDetail?.macAddress || "-" }}</div></div>
            <div class="detail-item"><div class="detail-label">U 口是否封禁</div><div class="detail-value"><el-tag size="small" :type="detail.computerDetail?.usbBlocked ? 'danger' : 'success'">{{ detail.computerDetail?.usbBlocked ? "是" : "否" }}</el-tag></div></div>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="formVisible" width="1000px" :title="formTitle" destroy-on-close class="asset-dialog">
      <el-form :model="form" label-width="130px" class="asset-form">
        <div class="form-section">
          <div class="form-section-header">
            <div class="form-section-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="form-section-title">基础信息</div>
          </div>
          <div class="form-grid">
            <el-form-item label="资产类型">
              <el-select v-model="form.type" style="width: 100%">
                <el-option label="电脑" value="COMPUTER">
                  <el-icon><Monitor /></el-icon> 电脑
                </el-option>
                <el-option label="办公设备" value="PHYSICAL">
                  <el-icon><Box /></el-icon> 办公设备
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="资产编号">
              <el-input v-model="form.assetCode" placeholder="留空自动生成">
                <template #prefix><el-icon><Document /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="设备编号">
              <el-input v-model="form.deviceCode" placeholder="请输入设备编号">
                <template #prefix><el-icon><Cpu /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="名称">
              <el-input v-model="form.name" placeholder="请输入设备名称">
                <template #prefix><el-icon><EditPen /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="类别">
              <el-select v-model="form.category" filterable allow-create default-first-option placeholder="选择或录入类别" style="width: 100%">
                <el-option-group v-for="group in assetCategoryGroups" :key="group.label" :label="group.label">
                  <el-option v-for="item in group.options" :key="item" :label="item" :value="item" />
                </el-option-group>
              </el-select>
            </el-form-item>
            <el-form-item label="使用部门">
              <el-select v-model="form.departmentId" clearable filterable style="width: 100%">
                <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="使用人">
              <el-input v-model="form.usePersonName" placeholder="请输入使用人姓名">
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="存放地点">
              <el-input v-model="form.location" placeholder="请输入存放地点">
                <template #prefix><el-icon><Location /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="在库" value="IN_STOCK" />
                <el-option label="在用" value="IN_USE" />
                <el-option label="闲置" value="IDLE" />
                <el-option label="维修" value="MAINTENANCE" />
                <el-option label="报废" value="SCRAPPED" />
                <el-option label="处置" value="DISPOSED" />
              </el-select>
            </el-form-item>
            <el-form-item label="采购时间">
              <el-date-picker v-model="form.purchaseDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
            <el-form-item label="开始使用日期">
              <el-date-picker v-model="form.startUseDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
            <el-form-item label="原值">
              <el-input v-model="form.originalValue" placeholder="请输入原值金额">
                <template #prefix>¥</template>
              </el-input>
            </el-form-item>
            <el-form-item label="备注" class="form-item-span-2">
              <el-input v-model="form.remark" type="textarea" rows="3" placeholder="请输入备注信息" />
            </el-form-item>
          </div>
        </div>

        <div v-if="form.type === 'COMPUTER'" class="form-section">
          <div class="form-section-header">
            <div class="form-section-icon is-computer">
              <el-icon><Monitor /></el-icon>
            </div>
            <div class="form-section-title">电脑信息</div>
          </div>
          <div class="form-grid">
            <el-form-item label="处理器">
              <el-input v-model="form.computerDetail.cpu" placeholder="如: Intel i7-12700">
                <template #prefix><el-icon><Cpu /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="内存">
              <el-input v-model="form.computerDetail.memory" placeholder="如: 16GB DDR4">
                <template #prefix><el-icon><Collection /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="硬盘容量">
              <el-input v-model="form.computerDetail.storage" placeholder="如: 512GB">
                <template #prefix><el-icon><Folder /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="硬盘类型">
              <el-input v-model="form.computerDetail.diskType" placeholder="如: SSD">
                <template #prefix><el-icon><Folder /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="硬盘序列号">
              <el-input v-model="form.computerDetail.diskSerialNumber" placeholder="请输入硬盘序列号" />
            </el-form-item>
            <el-form-item label="显卡类型">
              <el-input v-model="form.computerDetail.graphics" placeholder="如: NVIDIA RTX 3060">
                <template #prefix><el-icon><PictureFilled /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="显示器尺寸">
              <el-input v-model="form.computerDetail.monitorSize" placeholder="如: 27英寸">
                <template #prefix><el-icon><Monitor /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="操作系统">
              <el-input v-model="form.computerDetail.os" placeholder="如: Windows 11">
                <template #prefix><el-icon><Platform /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="系统安装日期">
              <el-date-picker v-model="form.computerDetail.osInstallDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
            <el-form-item label="IP 地址">
              <el-input v-model="form.computerDetail.ipAddress" placeholder="如: 192.168.1.100">
                <template #prefix><el-icon><Link /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="MAC 地址">
              <el-input v-model="form.computerDetail.macAddress" placeholder="如: 00:1B:44:11:3A:B7">
                <template #prefix><el-icon><Share /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="U 口是否封禁">
              <el-switch v-model="form.computerDetail.usbBlocked" active-text="是" inactive-text="否" />
            </el-form-item>
            <el-form-item label="质保截止日期">
              <el-date-picker v-model="form.computerDetail.warrantyEndDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </div>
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
import { computed, onMounted, reactive, ref, watch } from "vue";
import { storeToRefs } from "pinia";
import { ElMessage } from "element-plus";
import {
  Box,
  Check,
  CircleCheck,
  Close,
  Collection,
  Cpu,
  Delete,
  Document,
  Download,
  Edit,
  EditPen,
  Folder,
  InfoFilled,
  Link,
  List,
  Location,
  Monitor,
  OfficeBuilding,
  PictureFilled,
  Platform,
  Plus,
  Refresh,
  RefreshLeft,
  Search,
  Share,
  UploadFilled,
  User,
  View,
  Warning
} from "@element-plus/icons-vue";
import { assetApi, type AssetDetail, type AssetListItem } from "../api/asset";
import { assetCategoryGroups } from "../constants/assetCategories";
import { useOrgStore } from "../store/org";

const filters = reactive({
  keyword: "",
  type: "",
  category: "",
  departmentId: undefined as number | undefined,
  status: ""
});

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
});

const orgStore = useOrgStore();
const { departments } = storeToRefs(orgStore);
const items = ref<AssetListItem[]>([]);
const detail = ref<AssetDetail | null>(null);
const detailVisible = ref(false);
const formVisible = ref(false);

const formTitle = computed(() => (form.id ? "编辑设备" : "新增设备"));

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

const statusIconMap: Record<string, any> = {
  IN_STOCK: Box,
  IN_USE: CircleCheck,
  IDLE: Warning,
  MAINTENANCE: Collection,
  SCRAPPED: Delete,
  DISPOSED: Delete
};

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

const typeLabel = (value: string) => typeLabelMap[value] ?? value;
const statusLabel = (value: string) => statusLabelMap[value] ?? value;
const statusIcon = (value: string) => statusIconMap[value] ?? Box;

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

const safeText = (value?: string | null) => {
  if (!value) return "";
  if (value.includes("??") || value.includes("\uFFFD")) {
    return "数据异常，请重新录入";
  }
  return value;
};

const typeTagType = (value?: string) => (value === "COMPUTER" ? "primary" : "info");

const statusTagType = (value?: string) => {
  switch (value) {
    case "IN_USE":
      return "success";
    case "IN_STOCK":
      return "primary";
    case "IDLE":
      return "warning";
    case "MAINTENANCE":
      return "danger";
    case "SCRAPPED":
    case "DISPOSED":
      return "info";
    default:
      return "info";
  }
};

const formatCurrency = (value?: number | null) => {
  if (value === null || value === undefined) return "-";
  return "¥" + Number(value).toLocaleString("zh-CN", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  });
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

const rangeStart = computed(() => {
  if (pagination.total === 0) return 0;
  return (pagination.page - 1) * pagination.size + 1;
});

const rangeEnd = computed(() => {
  if (pagination.total === 0) return 0;
  return Math.min(pagination.page * pagination.size, pagination.total);
});

const currentPageStats = computed(() => ({
  inUse: items.value.filter((item) => item.status === "IN_USE").length,
  idle: items.value.filter((item) => item.status === "IDLE").length,
  maintenance: items.value.filter((item) => item.status === "MAINTENANCE").length,
  departments: new Set(items.value.map((item) => departmentLabel(item)).filter(Boolean)).size
}));

const summaryCards = computed(() => [
  { label: "筛选结果", value: pagination.total, icon: Box, className: "is-blue" },
  { label: "当前页在用", value: currentPageStats.value.inUse, icon: CircleCheck, className: "is-green" },
  { label: "当前页闲置", value: currentPageStats.value.idle, icon: Warning, className: "is-amber" },
  { label: "当前页维修", value: currentPageStats.value.maintenance, icon: Collection, className: "is-red" },
  { label: "当前页部门数", value: currentPageStats.value.departments, icon: OfficeBuilding, className: "is-slate" }
]);

const buildListParams = () => ({
  keyword: filters.keyword || undefined,
  type: filters.type || undefined,
  category: filters.category || undefined,
  departmentId: filters.departmentId || undefined,
  status: filters.status || undefined,
  page: pagination.page - 1,
  size: pagination.size
});

const load = async () => {
  try {
    const response = await assetApi.list(buildListParams());
    if (response.success) {
      items.value = response.data.items;
      pagination.total = response.data.total;
      pagination.page = response.data.page + 1;
      pagination.size = response.data.size;
    }
  } catch (err: any) {
    ElMessage.error(errorMessage(err, "设备列表加载失败"));
  }
};

const handleSearch = async () => {
  pagination.page = 1;
  await load();
};

const refreshList = async () => {
  await load();
};

const resetFilters = async () => {
  filters.keyword = "";
  filters.type = "";
  filters.category = "";
  filters.departmentId = undefined;
  filters.status = "";
  pagination.page = 1;
  await load();
};

const handlePageChange = async (page: number) => {
  pagination.page = page;
  await load();
};

const handleSizeChange = async (size: number) => {
  pagination.size = size;
  pagination.page = 1;
  await load();
};

const openDetail = async (row: AssetListItem) => {
  try {
    const response = await assetApi.get(row.id);
    if (response.success) {
      detail.value = response.data;
      detailVisible.value = true;
    }
  } catch (err: any) {
    ElMessage.error(errorMessage(err, "设备详情加载失败"));
  }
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
    ElMessage.error(errorMessage(err, "设备编辑数据加载失败"));
  }
};

const save = async () => {
  if (!normalizeOptionalText(form.name)) {
    ElMessage.error("请填写设备名称");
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
      ElMessage.success("设备已更新");
    } else {
      await assetApi.create(payload);
      ElMessage.success("设备已创建");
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
    ElMessage.success("设备已删除");
    if (items.value.length === 1 && pagination.page > 1) {
      pagination.page -= 1;
    }
    await load();
  } catch (err: any) {
    ElMessage.error(errorMessage(err, "删除失败"));
  }
};

const exportExcel = async () => {
  try {
    const blob = await assetApi.export({
      keyword: filters.keyword || undefined,
      type: filters.type || undefined,
      category: filters.category || undefined,
      departmentId: filters.departmentId || undefined,
      status: filters.status || undefined
    });
    const url = URL.createObjectURL(blob as unknown as Blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "设备台账.xlsx";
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
      if ((response.data as any).errors && (response.data as any).errors.length > 0) {
        ElMessage.error((response.data as any).errors[0]);
        return;
      }
      ElMessage.success(`导入成功：新增 ${(response.data as any).created}，更新 ${(response.data as any).updated}`);
      pagination.page = 1;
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
    link.download = "设备导入模板.xlsx";
    link.click();
    URL.revokeObjectURL(url);
  } catch (err: any) {
    ElMessage.error(errorMessage(err, "模板下载失败"));
  }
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
  gap: 20px;
  min-height: calc(100vh - 160px);
}

.page-head,
.filter-panel,
.table-panel {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 20px 24px;
}

.head-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.filter-panel {
  padding: 20px 24px;
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.keyword-input {
  width: 360px;
}

.filter-select {
  width: 140px;
}

.filter-select-wide {
  width: 180px;
}

.summary-strip {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 16px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e2e8f0;
}

.summary-card {
  display: flex;
  align-items: center;
  gap: 14px;
  min-height: 72px;
  padding: 16px 18px;
  border-radius: 12px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border: 1px solid #e2e8f0;
  transition: all 0.2s ease;
}

.summary-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}

.summary-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 10px;
  font-size: 22px;
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.summary-card.is-blue .summary-icon {
  color: #3b82f6;
  background: #eff6ff;
}

.summary-card.is-green .summary-icon {
  color: #22c55e;
  background: #f0fdf4;
}

.summary-card.is-amber .summary-icon {
  color: #f59e0b;
  background: #fffbeb;
}

.summary-card.is-red .summary-icon {
  color: #ef4444;
  background: #fef2f2;
}

.summary-card.is-slate .summary-icon {
  color: #64748b;
  background: #f8fafc;
}

.summary-body {
  min-width: 0;
}

.summary-label {
  font-size: 13px;
  color: #64748b;
  font-weight: 500;
}

.summary-value {
  margin-top: 4px;
  font-size: 24px;
  font-weight: 800;
  line-height: 1;
  color: #1e293b;
}

.table-panel {
  display: flex;
  flex-direction: column;
  min-height: 0;
  padding: 0;
  overflow: hidden;
}

.table-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
  border-bottom: 1px solid #e2e8f0;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
}

.table-title {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 8px;
}

.table-title .el-icon {
  color: #3b82f6;
  font-size: 20px;
}

.table-meta {
  font-size: 13px;
  color: #64748b;
}

.table-meta strong {
  color: #1e293b;
  font-weight: 700;
}

.asset-table {
  width: 100%;
}

.asset-table :deep(.el-table__header th) {
  background: #f8fafc !important;
  color: #475569;
  font-weight: 700;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding: 14px 0 !important;
}

.asset-table :deep(.el-table__cell) {
  padding: 14px 0;
}

.asset-table :deep(.cell) {
  line-height: 1.4;
}

.cell-stack {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.cell-line {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  min-width: 0;
}

.cell-line-main {
  color: #1e293b;
  font-weight: 600;
  font-size: 14px;
}

.cell-line-sub {
  font-size: 13px;
  color: #64748b;
}

.cell-icon {
  font-size: 14px;
  color: #94a3b8;
}

.asset-name {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.info-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: #f1f5f9;
  border-radius: 6px;
  font-size: 12px;
  color: #475569;
  font-weight: 500;
}

.info-tag .el-icon {
  font-size: 12px;
  color: #94a3b8;
}

.tag-icon {
  margin-right: 4px;
  font-size: 12px;
}

.muted-text {
  color: #64748b;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.row-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.table-empty {
  padding: 60px 0;
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  color: #cbd5e1;
  margin-bottom: 16px;
}

.table-empty-title {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 8px;
}

.table-empty-sub {
  font-size: 14px;
  color: #64748b;
}

.table-footer {
  display: flex;
  justify-content: flex-end;
  padding: 16px 24px;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.detail-layout {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.detail-section {
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  background: #ffffff;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.detail-section-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-bottom: 1px solid #e2e8f0;
}

.detail-section-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border-radius: 10px;
  color: #ffffff;
  font-size: 20px;
}

.detail-section-icon.is-computer {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.detail-section-title {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
}

.detail-grid,
.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px 24px;
  padding: 24px;
}

.detail-item {
  min-width: 0;
}

.detail-item-full,
.form-item-span-2 {
  grid-column: 1 / -1;
}

.detail-label {
  font-size: 12px;
  color: #64748b;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 6px;
}

.detail-value {
  font-size: 14px;
  color: #1e293b;
  word-break: break-all;
  font-weight: 500;
}

.detail-value.highlight {
  color: #3b82f6;
  font-weight: 700;
}

.asset-form :deep(.el-form-item) {
  margin-bottom: 0;
}

.form-section {
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  overflow: hidden;
  margin-bottom: 24px;
}

.form-section:last-child {
  margin-bottom: 0;
}

.form-section-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-bottom: 1px solid #e2e8f0;
}

.form-section-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border-radius: 10px;
  color: #ffffff;
  font-size: 20px;
}

.form-section-icon.is-computer {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.form-section-title {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
}

@media (max-width: 1200px) {
  .summary-strip {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .page-head,
  .table-head {
    flex-direction: column;
    align-items: stretch;
  }

  .keyword-input {
    width: 100%;
  }

  .filter-select,
  .filter-select-wide {
    width: calc(50% - 6px);
  }

  .summary-strip,
  .detail-grid,
  .form-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .filter-select,
  .filter-select-wide {
    width: 100%;
  }

  .summary-strip {
    grid-template-columns: repeat(2, 1fr);
  }

  .summary-card {
    padding: 12px;
  }

  .summary-icon {
    width: 36px;
    height: 36px;
    font-size: 18px;
  }

  .summary-value {
    font-size: 18px;
  }
}
</style>
