<template>
  <div class="approval-page">
    <div class="page-header">
      <div>
        <div class="page-title">审批中心</div>
        <div class="page-sub">{{ pageSubTitle }}</div>
      </div>
      <div class="page-actions">
        <el-button v-if="!isTemplateRoute && canSubmitApproval" @click="openCreate">
          <el-icon><Plus /></el-icon>
          <span>新建审批</span>
        </el-button>
        <el-button v-if="isTemplateRoute && canTemplateManage" @click="openTemplateForm()">
          <el-icon><Plus /></el-icon>
          <span>新增模板</span>
        </el-button>
        <el-button @click="load">
          <el-icon><Refresh /></el-icon>
          <span>刷新</span>
        </el-button>
      </div>
    </div>

    <div v-if="!isTemplateRoute" class="page-grid" :class="{ 'single-col': !canProcessApproval }">
      <div class="panel">
        <div class="panel-title">审批实例</div>
        <el-table :data="items" size="small" height="320">
          <el-table-column prop="id" label="编号" width="80" />
          <el-table-column prop="businessType" label="类型" width="140">
            <template #default="scope">{{ businessTypeLabel(scope.row.businessType) }}</template>
          </el-table-column>
          <el-table-column prop="title" label="标题" min-width="220" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="scope">{{ statusLabel(scope.row.status) }}</template>
          </el-table-column>
        </el-table>
      </div>
      <div v-if="canProcessApproval" class="panel">
        <div class="panel-title">我的任务</div>
        <el-table :data="tasks" size="small" height="320">
          <el-table-column prop="id" label="任务编号" width="80" />
          <el-table-column prop="approvalInstanceId" label="实例" width="120" />
          <el-table-column prop="nodeOrder" label="节点" width="80" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="scope">{{ statusLabel(scope.row.status) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button size="small" type="success" @click="approve(scope.row, true)">
                <el-icon><CircleCheck /></el-icon>
                <span>同意</span>
              </el-button>
              <el-button size="small" type="danger" @click="approve(scope.row, false)">
                <el-icon><CircleClose /></el-icon>
                <span>拒绝</span>
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="formVisible" width="min(760px, 92vw)" title="新建审批">
      <el-form :model="form" label-width="120px">
        <el-form-item label="审批类型">
          <el-select v-model="form.eventType" style="width: 260px" :disabled="eventTypeLocked">
            <el-option v-for="item in scopedApprovalTypes" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="资产">
          <div class="asset-picker">
            <el-input v-model="assetPickerLabel" readonly placeholder="请选择资产" />
            <el-button @click="openAssetSearch">
              <el-icon><Search /></el-icon>
              <span>查询</span>
            </el-button>
          </div>
        </el-form-item>
        <el-form-item v-if="showFromDepartment" :label="fromDepartmentLabel">
          <el-select v-model="form.fromDepartmentId" filterable style="width: 280px" placeholder="选择部门">
            <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="showToDepartment" :label="toDepartmentLabel">
          <el-select v-model="form.toDepartmentId" filterable style="width: 280px" placeholder="选择部门">
            <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="showFromUser" :label="fromUserLabel">
          <el-select v-model="form.fromUserId" filterable style="width: 280px" placeholder="选择人员">
            <el-option v-for="user in users" :key="user.id" :label="userLabel(user)" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="showToUser" :label="toUserLabel">
          <el-select v-model="form.toUserId" filterable style="width: 280px" placeholder="选择人员">
            <el-option v-for="user in users" :key="user.id" :label="userLabel(user)" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="发生时间">
          <el-date-picker
            v-model="form.eventTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item :label="reasonLabel">
          <el-input v-model="form.reason" type="textarea" rows="2" placeholder="请填写原因或说明" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.note" type="textarea" rows="2" placeholder="补充说明（可选）" />
        </el-form-item>
      </el-form>

      <div v-if="selectedAssetDetail" class="asset-preview">
        <div class="preview-title">资产信息</div>
        <div class="detail-grid">
          <div>
            <div class="detail-label">资产编号</div>
            <div class="detail-value">{{ selectedAssetDetail.assetCode }}</div>
          </div>
          <div>
            <div class="detail-label">设备编号</div>
            <div class="detail-value">{{ safeText(selectedAssetDetail.deviceCode) }}</div>
          </div>
          <div>
            <div class="detail-label">名称</div>
            <div class="detail-value">{{ safeText(selectedAssetDetail.name) }}</div>
          </div>
          <div>
            <div class="detail-label">类型</div>
            <div class="detail-value">{{ assetTypeLabel(selectedAssetDetail.type) }}</div>
          </div>
          <div>
            <div class="detail-label">状态</div>
            <div class="detail-value">{{ assetStatusLabel(selectedAssetDetail.status) }}</div>
          </div>
          <div>
            <div class="detail-label">使用部门</div>
            <div class="detail-value">{{ assetUseDepartment(selectedAssetDetail) }}</div>
          </div>
          <div>
            <div class="detail-label">使用人</div>
            <div class="detail-value">{{ assetUsePerson(selectedAssetDetail) }}</div>
          </div>
          <div>
            <div class="detail-label">存放地点</div>
            <div class="detail-value">{{ safeText(selectedAssetDetail.location) }}</div>
          </div>
          <div>
            <div class="detail-label">类别</div>
            <div class="detail-value">{{ safeText(selectedAssetDetail.category) }}</div>
          </div>
          <div>
            <div class="detail-label">采购时间</div>
            <div class="detail-value">{{ selectedAssetDetail.purchaseDate }}</div>
          </div>
          <div>
            <div class="detail-label">开始使用日期</div>
            <div class="detail-value">{{ selectedAssetDetail.startUseDate }}</div>
          </div>
          <div>
            <div class="detail-label">原值</div>
            <div class="detail-value">{{ selectedAssetDetail.originalValue }}</div>
          </div>
          <div>
            <div class="detail-label">备注</div>
            <div class="detail-value">{{ safeText(selectedAssetDetail.remark) }}</div>
          </div>
        </div>

        <div v-if="selectedAssetDetail.type === 'COMPUTER'" class="detail-section">
          <div class="section-title">电脑信息</div>
          <div class="detail-grid">
            <div>
              <div class="detail-label">处理器</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.cpu }}</div>
            </div>
            <div>
              <div class="detail-label">内存</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.memory }}</div>
            </div>
            <div>
              <div class="detail-label">硬盘容量</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.storage }}</div>
            </div>
            <div>
              <div class="detail-label">硬盘类型</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.diskType }}</div>
            </div>
            <div>
              <div class="detail-label">硬盘序列号</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.diskSerialNumber }}</div>
            </div>
            <div>
              <div class="detail-label">显卡类型</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.graphics }}</div>
            </div>
            <div>
              <div class="detail-label">显示器尺寸</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.monitorSize }}</div>
            </div>
            <div>
              <div class="detail-label">操作系统</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.os }}</div>
            </div>
            <div>
              <div class="detail-label">系统安装日期</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.osInstallDate }}</div>
            </div>
            <div>
              <div class="detail-label">IP地址</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.ipAddress }}</div>
            </div>
            <div>
              <div class="detail-label">MAC地址</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.macAddress }}</div>
            </div>
            <div>
              <div class="detail-label">U口是否封禁</div>
              <div class="detail-value">
                {{ selectedAssetDetail.computerDetail?.usbBlocked ? "是" : "否" }}
              </div>
            </div>
            <div>
              <div class="detail-label">质保截止日期</div>
              <div class="detail-value">{{ selectedAssetDetail.computerDetail?.warrantyEndDate }}</div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="formVisible = false">
          <el-icon><Close /></el-icon>
          <span>取消</span>
        </el-button>
        <el-button type="primary" :loading="submitting" @click="submit">
          <el-icon><Check /></el-icon>
          <span>提交审批</span>
        </el-button>
      </template>
    </el-dialog>

    <div v-if="isTemplateRoute && canTemplateManage" class="panel">
      <div class="template-layout">
        <div class="template-panel">
          <div class="panel-title">模板列表</div>
          <div class="panel-actions">
            <el-button size="small" @click="openTemplateForm()">
              <el-icon><Plus /></el-icon>
              <span>新增模板</span>
            </el-button>
          </div>
          <el-table :data="templates" size="small" height="380" @row-click="selectTemplate">
            <el-table-column prop="id" label="编号" width="60" />
            <el-table-column prop="businessType" label="业务类型" width="120">
              <template #default="scope">{{ businessTypeLabel(scope.row.businessType) }}</template>
            </el-table-column>
            <el-table-column prop="name" label="模板名称" />
            <el-table-column prop="active" label="启用" width="70">
              <template #default="scope">{{ scope.row.active ? "是" : "否" }}</template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template #default="scope">
                <el-button size="small" @click.stop="openTemplateForm(scope.row)">
                  <el-icon><Edit /></el-icon>
                  <span>编辑</span>
                </el-button>
                <el-button size="small" type="success" @click.stop="activateTemplate(scope.row)">
                  <el-icon><Check /></el-icon>
                  <span>启用</span>
                </el-button>
                <el-button size="small" type="danger" @click.stop="removeTemplate(scope.row)">
                  <el-icon><Delete /></el-icon>
                  <span>删除</span>
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <div class="template-panel">
          <div class="panel-title">审批节点</div>
          <div class="panel-actions">
            <el-button size="small" type="primary" :disabled="!selectedTemplate" @click="openNodeForm()">
              <el-icon><Plus /></el-icon>
              <span>新增节点</span>
            </el-button>
          </div>
          <el-table :data="nodes" size="small" height="380">
            <el-table-column prop="nodeOrder" label="顺序" width="60" />
            <el-table-column prop="name" label="节点名称" />
            <el-table-column prop="approverType" label="审批人类型" width="100">
              <template #default="scope">{{ approverTypeLabel(scope.row.approverType) }}</template>
            </el-table-column>
            <el-table-column prop="roleCode" label="角色/人员" width="140">
              <template #default="scope">{{ nodeApproverLabel(scope.row) }}</template>
            </el-table-column>
            <el-table-column prop="autoAssign" label="自动指派" width="80">
              <template #default="scope">{{ scope.row.autoAssign ? "是" : "否" }}</template>
            </el-table-column>
            <el-table-column label="操作" width="160">
              <template #default="scope">
                <el-button size="small" @click="openNodeForm(scope.row)">
                  <el-icon><Edit /></el-icon>
                  <span>编辑</span>
                </el-button>
                <el-button size="small" type="danger" @click="removeNode(scope.row)">
                  <el-icon><Delete /></el-icon>
                  <span>删除</span>
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
    <div v-if="isTemplateRoute && !canTemplateManage" class="panel">
      <el-empty description="仅系统管理员可配置审批模板" />
    </div>

    <el-dialog v-model="assetSearchVisible" width="min(880px, 94vw)" title="资产查询">
      <div class="search-bar">
        <el-input
          v-model="assetKeyword"
          placeholder="输入资产编号或设备编号进行查询"
          style="width: 320px"
          @keyup.enter="searchAssets"
        />
        <el-button type="primary" @click="searchAssets" :loading="assetSearching">
          <el-icon><Search /></el-icon>
          <span>查询</span>
        </el-button>
      </div>
      <el-table :data="assetResults" size="small" height="360">
        <el-table-column prop="assetCode" label="资产编号" width="140" />
        <el-table-column prop="deviceCode" label="设备编号" width="140">
          <template #default="scope">{{ safeText(scope.row.deviceCode) }}</template>
        </el-table-column>
        <el-table-column prop="name" label="名称" min-width="160">
          <template #default="scope">{{ safeText(scope.row.name) }}</template>
        </el-table-column>
        <el-table-column prop="category" label="类别" width="120">
          <template #default="scope">{{ safeText(scope.row.category) }}</template>
        </el-table-column>
        <el-table-column prop="useDepartmentName" label="使用部门" width="140">
          <template #default="scope">{{ assetUseDepartment(scope.row) }}</template>
        </el-table-column>
        <el-table-column prop="usePersonName" label="使用人" width="120">
          <template #default="scope">{{ assetUsePerson(scope.row) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button size="small" type="primary" @click="selectAsset(scope.row)">
              <el-icon><Check /></el-icon>
              <span>选择</span>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="templateFormVisible" width="min(720px, 92vw)" title="模板设置">
      <el-form :model="templateForm" label-width="100px">
        <el-form-item label="业务类型">
          <el-select v-model="templateForm.businessType" style="width: 240px">
            <el-option label="资产审批" value="ASSET_EVENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="模板名称">
          <el-input v-model="templateForm.name" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="templateForm.active" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="templateFormVisible = false">
          <el-icon><Close /></el-icon>
          <span>取消</span>
        </el-button>
        <el-button type="primary" @click="saveTemplate">
          <el-icon><Check /></el-icon>
          <span>保存</span>
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="nodeFormVisible" width="min(720px, 92vw)" title="节点设置">
      <el-form :model="nodeForm" label-width="100px">
        <el-form-item label="顺序">
          <el-input-number v-model="nodeForm.nodeOrder" :min="1" :max="20" />
        </el-form-item>
        <el-form-item label="节点名称">
          <el-input v-model="nodeForm.name" />
        </el-form-item>
        <el-form-item label="审批人类型">
          <el-select v-model="nodeForm.approverType" style="width: 220px">
            <el-option label="角色" value="ROLE" />
            <el-option label="指定人员" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="nodeForm.approverType === 'ROLE'" label="角色">
          <el-select v-model="nodeForm.roleCode" style="width: 220px">
            <el-option v-for="role in roles" :key="role.code" :label="role.name" :value="role.code" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="nodeForm.approverType === 'USER'" label="审批人">
          <el-select v-model="nodeForm.userId" filterable style="width: 240px">
            <el-option v-for="user in users" :key="user.id" :label="userLabel(user)" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="自动指派">
          <el-switch v-model="nodeForm.autoAssign" :disabled="nodeForm.approverType === 'USER'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="nodeFormVisible = false">
          <el-icon><Close /></el-icon>
          <span>取消</span>
        </el-button>
        <el-button type="primary" @click="saveNode">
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
import { useRoute } from "vue-router";
import { Check, CircleCheck, CircleClose, Close, Delete, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import {
  approvalApi,
  type ApprovalInstance,
  type ApprovalTask,
  type ApprovalTemplate,
  type ApprovalTemplateRequest,
  type ApprovalNode,
  type ApprovalNodeRequest,
  type AssetApprovalRequest
} from "../api/approval";
import { assetApi, type AssetListItem, type AssetDetail } from "../api/asset";
import type { Department, Role, UserAccount } from "../api/org";
import { useOrgStore } from "../store/org";
import { useAuthStore } from "../store/auth";

const route = useRoute();
const auth = useAuthStore();
const canSubmitApproval = computed(() => auth.hasAny(["approval:submit", "approval:write"]));
const canProcessApproval = computed(() => auth.hasAny(["approval:write", "admin:all"]));
const canTemplateManage = computed(() => auth.hasPermission("admin:all"));
const defaultEventType = ref("CHANGE");
const items = ref<ApprovalInstance[]>([]);
const tasks = ref<ApprovalTask[]>([]);
const selectedAssetDetail = ref<AssetDetail | null>(null);
const orgStore = useOrgStore();
const { departments, users, roles } = storeToRefs(orgStore);
const assetPickerLabel = ref("");
const assetSearchVisible = ref(false);
const assetKeyword = ref("");
const assetResults = ref<AssetListItem[]>([]);
const assetSearching = ref(false);
const formVisible = ref(false);
const submitting = ref(false);

const form = reactive({
  eventType: "CHANGE",
  assetId: null as number | null,
  fromDepartmentId: null as number | null,
  toDepartmentId: null as number | null,
  fromUserId: null as number | null,
  toUserId: null as number | null,
  eventTime: "",
  reason: "",
  note: ""
});

const approvalTypes = [
  { value: "INBOUND", label: "资产验收" },
  { value: "ASSIGN", label: "资产领用" },
  { value: "RETURN", label: "资产归还" },
  { value: "CHANGE", label: "资产变更" },
  { value: "TRANSFER", label: "资产调拨" },
  { value: "REPAIR", label: "资产维修" },
  { value: "SCRAP", label: "资产报废" },
  { value: "DISPOSE", label: "资产停用" },
  { value: "INVENTORY", label: "资产盘点" }
];

const routeEventTypeMap: Record<string, string> = {
  "/approvals/acceptance": "INBOUND",
  "/approvals/assign": "ASSIGN",
  "/approvals/return": "RETURN",
  "/approvals/change": "CHANGE",
  "/approvals/transfer": "TRANSFER",
  "/approvals/deactivate": "DISPOSE",
  "/approvals/repair": "REPAIR",
  "/approvals/scrap": "SCRAP",
  "/approvals/inventory": "INVENTORY"
};

const routeMenuLabelMap: Record<string, string> = {
  "/approvals/acceptance": "资产验收审批",
  "/approvals/assign": "资产领用审批",
  "/approvals/return": "资产归还审批",
  "/approvals/change": "资产变更审批",
  "/approvals/transfer": "资产调拨审批",
  "/approvals/deactivate": "资产停用审批",
  "/approvals/repair": "资产维修审批",
  "/approvals/scrap": "资产报废审批",
  "/approvals/inventory": "资产盘点审批"
};
const templateFormVisible = ref(false);
const nodeFormVisible = ref(false);
const templates = ref<ApprovalTemplate[]>([]);
const nodes = ref<ApprovalNode[]>([]);
const selectedTemplate = ref<ApprovalTemplate | null>(null);
const templateForm = reactive<ApprovalTemplateRequest>({
  businessType: "ASSET_EVENT",
  name: "",
  active: false
});
const nodeForm = reactive<ApprovalNodeRequest>({
  nodeOrder: 1,
  name: "",
  approverType: "ROLE",
  roleCode: "",
  userId: undefined,
  autoAssign: true
});
const editingTemplateId = ref<number | null>(null);
const editingNodeId = ref<number | null>(null);

const statusLabelMap: Record<string, string> = {
  PENDING: "待处理",
  APPROVED: "已同意",
  REJECTED: "已拒绝",
  CANCELED: "已取消"
};
const statusLabel = (value: string) => statusLabelMap[value] ?? value;
const assetTypeLabelMap: Record<string, string> = {
  COMPUTER: "电脑",
  PHYSICAL: "办公设备"
};
const assetStatusLabelMap: Record<string, string> = {
  IN_STOCK: "在库",
  IN_USE: "在用",
  IDLE: "闲置",
  MAINTENANCE: "维修",
  SCRAPPED: "报废",
  DISPOSED: "处置"
};
const assetTypeLabel = (value?: string | null) =>
  value ? assetTypeLabelMap[value] ?? value : "";
const assetStatusLabel = (value?: string | null) =>
  value ? assetStatusLabelMap[value] ?? value : "";
const businessTypeLabel = (value: string) => {
  if (value === "ASSET_EVENT") return "资产审批";
  return value || "-";
};
const approverTypeLabel = (value: string) => (value === "USER" ? "指定人员" : "角色");
const roleName = (code?: string) => roles.value.find((role) => role.code === code)?.name ?? code ?? "-";
const nodeApproverLabel = (node: ApprovalNode) => {
  if (node.approverType === "USER") {
    return userName(node.userId);
  }
  return roleName(node.roleCode);
};

const load = async () => {
  if (isTemplateRoute.value) {
    if (canTemplateManage.value) {
      await loadTemplates();
    }
    return;
  }
  const response = await approvalApi.list({
    page: 0,
    size: 20,
    requesterId: auth.hasPermission("admin:all") ? undefined : auth.userId || undefined
  });
  if (response.success) {
    const eventType = activeRouteEventType.value;
    items.value = eventType
      ? response.data.items.filter((item: any) => {
          try {
            const payload = item.payload ? JSON.parse(item.payload) : null;
            return payload?.eventType === eventType;
          } catch {
            return false;
          }
        })
      : response.data.items;
  }
  if (canProcessApproval.value) {
    const taskResp = await approvalApi.listTasks({ status: "PENDING", page: 0, size: 20 });
    if (taskResp.success) {
      tasks.value = taskResp.data.items;
    }
  } else {
    tasks.value = [];
  }
};

const loadOptions = async () => {
  await orgStore.loadDepartments();
  await orgStore.loadUsers();
  await orgStore.loadRoles();
};

const activeRouteEventType = computed(() => routeEventTypeMap[route.path] || null);
const isTemplateRoute = computed(() => route.path === "/approvals/templates");
const eventTypeLocked = computed(() => Boolean(activeRouteEventType.value));
const pageSubTitle = computed(() => {
  if (isTemplateRoute.value) {
    return "审批模板与流程节点配置";
  }
  const routeLabel = routeMenuLabelMap[route.path];
  if (routeLabel) {
    return `${routeLabel}与任务处理`;
  }
  return "审批提交与流程状态查看";
});
const scopedApprovalTypes = computed(() => {
  if (isTemplateRoute.value) {
    return approvalTypes;
  }
  if (!activeRouteEventType.value) {
    return approvalTypes;
  }
  return approvalTypes.filter((item) => item.value === activeRouteEventType.value);
});

const resolveEventTypeFromRoute = () => {
  if (isTemplateRoute.value) {
    return "CHANGE";
  }
  return routeEventTypeMap[route.path] || "CHANGE";
};

watch(
  () => route.path,
  async () => {
    const nextType = resolveEventTypeFromRoute();
    defaultEventType.value = nextType;
    if (!formVisible.value) {
      form.eventType = nextType;
    }
    await load();
  },
  { immediate: true }
);

const resetForm = () => {
  Object.assign(form, {
    eventType: defaultEventType.value,
    assetId: null,
    fromDepartmentId: null,
    toDepartmentId: null,
    fromUserId: null,
    toUserId: null,
    eventTime: "",
    reason: "",
    note: ""
  });
  selectedAssetDetail.value = null;
  assetPickerLabel.value = "";
};

const openCreate = () => {
  if (!canSubmitApproval.value) {
    ElMessage.error("当前账号没有审批提交权限");
    return;
  }
  resetForm();
  formVisible.value = true;
};

const openAssetSearch = () => {
  assetSearchVisible.value = true;
  if (!assetResults.value.length) {
    searchAssets();
  }
};

const searchAssets = async () => {
  assetSearching.value = true;
  try {
    const resp = await assetApi.list({
      keyword: assetKeyword.value || undefined,
      page: 0,
      size: 20
    });
    if (resp.success) {
      assetResults.value = resp.data.items;
    }
  } finally {
    assetSearching.value = false;
  }
};

const selectAsset = async (asset: AssetListItem) => {
  form.assetId = asset.id;
  assetPickerLabel.value = formatAssetLabel(asset);
  const resp = await assetApi.get(asset.id);
  if (resp.success) {
    selectedAssetDetail.value = resp.data;
    if (form.fromDepartmentId == null) {
      form.fromDepartmentId = resp.data.departmentId ?? null;
    }
    if (form.fromUserId == null) {
      form.fromUserId = resp.data.assignedUserId ?? null;
    }
  }
  assetSearchVisible.value = false;
};

const showFromDepartment = computed(() => ["CHANGE", "TRANSFER", "RETURN", "INVENTORY"].includes(form.eventType));
const showToDepartment = computed(() => ["INBOUND", "TRANSFER", "ASSIGN", "REPAIR"].includes(form.eventType));
const showFromUser = computed(() =>
  ["INBOUND", "CHANGE", "TRANSFER", "RETURN", "REPAIR", "INVENTORY"].includes(form.eventType)
);
const showToUser = computed(() => ["TRANSFER", "ASSIGN"].includes(form.eventType));
const fromDepartmentLabel = computed(() => {
  if (form.eventType === "TRANSFER") return "调拨原部门";
  if (form.eventType === "RETURN") return "归还部门";
  if (form.eventType === "INVENTORY") return "盘点部门";
  return "变更部门";
});
const toDepartmentLabel = computed(() => {
  if (form.eventType === "INBOUND") return "验收归属部门";
  if (form.eventType === "ASSIGN") return "领用部门";
  if (form.eventType === "REPAIR") return "维修部门";
  return "调拨目标部门";
});
const fromUserLabel = computed(() => {
  if (form.eventType === "INBOUND") return "验收人";
  if (form.eventType === "TRANSFER") return "调拨人";
  if (form.eventType === "RETURN") return "归还人";
  if (form.eventType === "REPAIR") return "送修人";
  if (form.eventType === "INVENTORY") return "盘点人";
  return "变更人";
});
const toUserLabel = computed(() => {
  if (form.eventType === "ASSIGN") return "领用人";
  return "使用人";
});

const reasonLabel = computed(() => {
  switch (form.eventType) {
    case "INBOUND":
      return "验收说明";
    case "ASSIGN":
      return "领用原因";
    case "RETURN":
      return "归还说明";
    case "TRANSFER":
      return "调拨原因";
    case "REPAIR":
      return "维修原因";
    case "SCRAP":
      return "报废原因";
    case "DISPOSE":
      return "停用原因";
    case "INVENTORY":
      return "盘点结果";
    default:
      return "变更内容";
  }
});

const userLabel = (user: UserAccount) => `${user.displayName} (${user.username})`;
const departmentName = (id?: number | null) =>
  departments.value.find((dept) => dept.id === id)?.name ?? "";
const userName = (id?: number | null) =>
  users.value.find((user) => user.id === id)?.displayName ?? "";
const assetUseDepartment = (asset?: { useDepartmentName?: string; departmentId?: number | null }) => {
  if (!asset) return "";
  return asset.useDepartmentName || departmentName(asset.departmentId) || "";
};
const assetUsePerson = (asset?: { usePersonName?: string; assignedUserId?: number | null }) => {
  if (!asset) return "";
  return asset.usePersonName || userName(asset.assignedUserId) || "";
};
const formatAssetLabel = (asset: AssetListItem) => {
  const dept = assetUseDepartment(asset);
  const user = assetUsePerson(asset);
  const suffix = [dept, user].filter(Boolean).join(" / ");
  const codePart = asset.deviceCode ? `${asset.assetCode} / ${asset.deviceCode}` : asset.assetCode;
  const name = safeText(asset.name);
  return suffix ? `${codePart} ${name}（${suffix}）` : `${codePart} ${name}`;
};

const safeText = (value?: string | null) => {
  if (!value) return "";
  if (value.includes("??") || value.includes("\uFFFD")) {
    return "数据异常，请重新录入";
  }
  return value;
};

const approve = async (task: ApprovalTask, approved: boolean) => {
  if (!canProcessApproval.value) {
    ElMessage.error("当前账号没有审批处理权限");
    return;
  }
  await approvalApi.action(task.id, approved, approved ? "同意" : "拒绝");
  await load();
};

const submit = async () => {
  if (!canSubmitApproval.value) {
    ElMessage.error("当前账号没有审批提交权限");
    return;
  }
  if (!form.assetId) {
    ElMessage.error("请选择资产");
    return;
  }
  submitting.value = true;
  try {
    const payload: AssetApprovalRequest = {
      assetId: form.assetId,
      eventType: form.eventType,
      fromDepartmentId: form.fromDepartmentId ?? undefined,
      toDepartmentId: form.toDepartmentId ?? undefined,
      fromUserId: form.fromUserId ?? undefined,
      toUserId: form.toUserId ?? undefined,
      eventTime: form.eventTime || undefined,
      reason: form.reason || undefined,
      note: form.note || undefined,
      extra: {
        fromDepartmentName: departmentName(form.fromDepartmentId),
        toDepartmentName: departmentName(form.toDepartmentId),
        fromUserName: userName(form.fromUserId),
        toUserName: userName(form.toUserId)
      }
    };
    const resp = await approvalApi.startAssetEvent(payload);
    if (resp.success) {
      ElMessage.success("审批已提交");
      formVisible.value = false;
      await load();
    }
  } catch (err: any) {
    const message = err?.response?.data?.message || "提交失败，请检查表单信息";
    ElMessage.error(message);
  } finally {
    submitting.value = false;
  }
};

const loadTemplates = async () => {
  const resp = await approvalApi.listTemplates({ page: 0, size: 50 });
  if (resp.success) {
    templates.value = resp.data.items;
  }
  if (templates.value.length && !selectedTemplate.value) {
    await selectTemplate(templates.value[0]);
  }
};

const selectTemplate = async (template: ApprovalTemplate) => {
  selectedTemplate.value = template;
  const resp = await approvalApi.listNodes(template.id);
  if (resp.success) {
    nodes.value = resp.data;
  }
};

const openTemplateForm = (template?: ApprovalTemplate) => {
  if (!canTemplateManage.value) {
    ElMessage.error("仅系统管理员可配置模板");
    return;
  }
  if (template) {
    editingTemplateId.value = template.id;
    templateForm.businessType = template.businessType;
    templateForm.name = template.name;
    templateForm.active = template.active;
  } else {
    editingTemplateId.value = null;
    templateForm.businessType = "ASSET_EVENT";
    templateForm.name = "";
    templateForm.active = false;
  }
  templateFormVisible.value = true;
};

const saveTemplate = async () => {
  if (!canTemplateManage.value) {
    ElMessage.error("仅系统管理员可配置模板");
    return;
  }
  if (!templateForm.name) {
    ElMessage.error("请输入模板名称");
    return;
  }
  if (editingTemplateId.value) {
    const resp = await approvalApi.updateTemplate(editingTemplateId.value, templateForm);
    if (resp.success) {
      ElMessage.success("模板已更新");
    }
  } else {
    const resp = await approvalApi.createTemplate(templateForm);
    if (resp.success) {
      ElMessage.success("模板已创建");
    }
  }
  templateFormVisible.value = false;
  await loadTemplates();
};

const activateTemplate = async (template: ApprovalTemplate) => {
  if (!canTemplateManage.value) {
    ElMessage.error("仅系统管理员可配置模板");
    return;
  }
  const resp = await approvalApi.activateTemplate(template.id);
  if (resp.success) {
    ElMessage.success("模板已启用");
    await loadTemplates();
  }
};

const removeTemplate = async (template: ApprovalTemplate) => {
  if (!canTemplateManage.value) {
    ElMessage.error("仅系统管理员可配置模板");
    return;
  }
  await approvalApi.deleteTemplate(template.id);
  ElMessage.success("模板已删除");
  selectedTemplate.value = null;
  nodes.value = [];
  await loadTemplates();
};

const openNodeForm = (node?: ApprovalNode) => {
  if (!canTemplateManage.value) {
    ElMessage.error("仅系统管理员可配置模板");
    return;
  }
  if (!selectedTemplate.value) {
    ElMessage.error("请先选择模板");
    return;
  }
  if (node) {
    editingNodeId.value = node.id;
    nodeForm.nodeOrder = node.nodeOrder;
    nodeForm.name = node.name;
    nodeForm.approverType = node.approverType;
    nodeForm.roleCode = node.roleCode || "";
    nodeForm.userId = node.userId;
    nodeForm.autoAssign = node.autoAssign;
  } else {
    editingNodeId.value = null;
    nodeForm.nodeOrder = nodes.value.length ? nodes.value[nodes.value.length - 1].nodeOrder + 1 : 1;
    nodeForm.name = "";
    nodeForm.approverType = "ROLE";
    nodeForm.roleCode = roles.value[0]?.code || "";
    nodeForm.userId = undefined;
    nodeForm.autoAssign = true;
  }
  nodeFormVisible.value = true;
};

const saveNode = async () => {
  if (!canTemplateManage.value) {
    ElMessage.error("仅系统管理员可配置模板");
    return;
  }
  if (!selectedTemplate.value) return;
  if (!nodeForm.name) {
    ElMessage.error("请输入节点名称");
    return;
  }
  if (nodeForm.approverType === "ROLE" && !nodeForm.roleCode) {
    ElMessage.error("请选择角色");
    return;
  }
  if (nodeForm.approverType === "USER" && !nodeForm.userId) {
    ElMessage.error("请选择审批人");
    return;
  }
  if (editingNodeId.value) {
    await approvalApi.updateNode(selectedTemplate.value.id, editingNodeId.value, nodeForm);
    ElMessage.success("节点已更新");
  } else {
    await approvalApi.createNode(selectedTemplate.value.id, nodeForm);
    ElMessage.success("节点已创建");
  }
  nodeFormVisible.value = false;
  await selectTemplate(selectedTemplate.value);
};

const removeNode = async (node: ApprovalNode) => {
  if (!canTemplateManage.value) {
    ElMessage.error("仅系统管理员可配置模板");
    return;
  }
  if (!selectedTemplate.value) return;
  await approvalApi.deleteNode(selectedTemplate.value.id, node.id);
  ElMessage.success("节点已删除");
  await selectTemplate(selectedTemplate.value);
};

onMounted(load);
onMounted(loadOptions);
</script>

<style scoped>
.approval-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.page-grid.single-col {
  grid-template-columns: 1fr;
}

.asset-picker {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 8px;
  width: 100%;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.panel {
  background: #f9fafb;
  border: 1px solid #e3e8ec;
  border-radius: 14px;
  padding: 18px;
}

.panel-title {
  font-weight: 700;
  margin-bottom: 8px;
}

.panel-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 8px;
}

.template-layout {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(420px, 1fr));
  gap: 16px;
  max-height: 82vh;
  overflow-y: auto;
  padding-right: 4px;
}

.template-panel {
  background: #f9fafb;
  border: 1px solid #e3e8ec;
  border-radius: 14px;
  padding: 16px;
  min-width: 0;
}

.template-panel .el-table {
  width: 100%;
}

.asset-preview {
  margin-top: 16px;
  padding: 16px;
  border-radius: 12px;
  background: #f6f8fb;
  border: 1px solid #e3e8ec;
}

.preview-title {
  font-weight: 700;
  margin-bottom: 12px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px 20px;
}

.detail-section {
  margin-top: 18px;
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
  font-size: 14px;
  font-weight: 600;
  color: #0b1f29;
}
</style>
