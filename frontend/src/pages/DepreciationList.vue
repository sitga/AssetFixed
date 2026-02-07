<template>
  <div class="depreciation-page">
    <div class="page-header">
      <div>
        <div class="page-title">折旧管理</div>
        <div class="page-sub">统一管理资产折旧政策与折旧记录</div>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="openPolicyForm()">
          <el-icon><Plus /></el-icon>
          <span>新建政策</span>
        </el-button>
      </div>
    </div>

    <div class="page-grid">
      <div class="panel">
        <div class="panel-title">折旧政策</div>
        <el-table :data="policies" size="small" height="360">
          <el-table-column prop="name" label="名称" min-width="160" />
          <el-table-column prop="method" label="方法" width="160">
            <template #default="scope">{{ methodLabel(scope.row.method) }}</template>
          </el-table-column>
          <el-table-column prop="usefulLifeMonths" label="年限（月）" width="120" />
          <el-table-column prop="residualRate" label="残值率" width="100" />
          <el-table-column prop="active" label="启用" width="80">
            <template #default="scope">{{ scope.row.active ? "是" : "否" }}</template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button size="small" @click="openPolicyForm(scope.row)">
                <el-icon><Edit /></el-icon>
                <span>编辑</span>
              </el-button>
              <el-button size="small" type="danger" @click="removePolicy(scope.row)">
                <el-icon><Delete /></el-icon>
                <span>删除</span>
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="panel">
        <div class="panel-title">折旧计算</div>
        <div class="asset-select">
          <el-input v-model="assetLabel" readonly placeholder="请选择资产" />
          <el-button @click="openAssetSearch">
            <el-icon><Search /></el-icon>
            <span>查询资产</span>
          </el-button>
        </div>

        <div v-if="selectedAsset" class="asset-summary">
          <div class="summary-item">
            <div class="summary-label">资产编号</div>
            <div class="summary-value">{{ selectedAsset.assetCode }}</div>
          </div>
          <div class="summary-item">
            <div class="summary-label">设备编号</div>
            <div class="summary-value">{{ selectedAsset.deviceCode || "-" }}</div>
          </div>
          <div class="summary-item">
            <div class="summary-label">名称</div>
            <div class="summary-value">{{ selectedAsset.name }}</div>
          </div>
          <div class="summary-item">
            <div class="summary-label">折旧方法</div>
            <div class="summary-value">{{ methodLabel(selectedAsset.depreciationMethod) }}</div>
          </div>
          <div class="summary-item">
            <div class="summary-label">使用年限（月）</div>
            <div class="summary-value">{{ selectedAsset.usefulLifeMonths ?? "-" }}</div>
          </div>
          <div class="summary-item">
            <div class="summary-label">残值率</div>
            <div class="summary-value">{{ selectedAsset.residualRate ?? "-" }}</div>
          </div>
        </div>

        <div class="calc-form">
          <el-form :model="calcForm" label-width="120px">
            <el-form-item label="折旧计算截止日期">
              <el-date-picker v-model="calcForm.asOfDate" type="date" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-form>
          <el-button type="primary" :disabled="!selectedAsset" @click="calculate">
            <el-icon><TrendCharts /></el-icon>
            <span>生成折旧记录</span>
          </el-button>
        </div>

        <div class="record-block">
          <div class="panel-title">折旧记录</div>
          <el-table :data="records" size="small" height="260">
            <el-table-column prop="periodDate" label="期间" width="120" />
            <el-table-column prop="amount" label="本期折旧" width="140" />
            <el-table-column prop="accumulated" label="累计折旧" width="140" />
            <el-table-column prop="netValue" label="期末净值" width="140" />
          </el-table>
        </div>
      </div>
    </div>

    <el-dialog v-model="policyFormVisible" width="min(520px, 92vw)" :title="policyFormTitle">
      <el-form :model="policyForm" label-width="140px">
        <el-form-item label="名称">
          <el-input v-model="policyForm.name" />
        </el-form-item>
        <el-form-item label="方法">
          <el-select v-model="policyForm.method" style="width: 220px">
            <el-option label="直线法" value="STRAIGHT_LINE" />
            <el-option label="双倍余额递减法" value="DOUBLE_DECLINING" />
            <el-option label="年数总和法" value="SUM_OF_YEARS" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用年限（月）">
          <el-input v-model="policyForm.usefulLifeMonths" />
        </el-form-item>
        <el-form-item label="残值率">
          <el-input v-model="policyForm.residualRate" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="policyForm.active" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="policyFormVisible = false">
          <el-icon><Close /></el-icon>
          <span>取消</span>
        </el-button>
        <el-button type="primary" @click="savePolicy">
          <el-icon><Check /></el-icon>
          <span>保存</span>
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="assetSearchVisible" width="min(880px, 94vw)" title="资产查询">
      <div class="search-bar">
        <el-input v-model="assetKeyword" placeholder="输入资产编号或设备编号进行查询" @keyup.enter="searchAssets" />
        <el-button type="primary" @click="searchAssets">
          <el-icon><Search /></el-icon>
          <span>查询</span>
        </el-button>
      </div>
      <el-table :data="assetResults" size="small" height="360">
        <el-table-column prop="assetCode" label="资产编号" width="140" />
        <el-table-column prop="deviceCode" label="设备编号" width="140" />
        <el-table-column prop="name" label="名称" min-width="160" />
        <el-table-column prop="category" label="类别" width="120" />
        <el-table-column prop="useDepartmentName" label="使用部门" width="140" />
        <el-table-column prop="usePersonName" label="使用人" width="120" />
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
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { depreciationApi, type DepreciationPolicy, type DepreciationRecord } from "../api/depreciation";
import { assetApi, type AssetDetail, type AssetListItem } from "../api/asset";
import { Check, Close, Delete, Edit, Plus, Search, TrendCharts } from "@element-plus/icons-vue";

const policies = ref<DepreciationPolicy[]>([]);
const records = ref<DepreciationRecord[]>([]);
const selectedAsset = ref<AssetDetail | null>(null);

const policyFormVisible = ref(false);
const policyForm = reactive({
  id: 0,
  name: "",
  method: "STRAIGHT_LINE",
  usefulLifeMonths: 36,
  residualRate: 0.05,
  active: true
});

const assetSearchVisible = ref(false);
const assetKeyword = ref("");
const assetResults = ref<AssetListItem[]>([]);

const calcForm = reactive({
  asOfDate: new Date().toISOString().slice(0, 10)
});

const policyFormTitle = computed(() => (policyForm.id ? "编辑折旧政策" : "新建折旧政策"));

const methodLabelMap: Record<string, string> = {
  STRAIGHT_LINE: "直线法",
  DOUBLE_DECLINING: "双倍余额递减法",
  SUM_OF_YEARS: "年数总和法"
};

const methodLabel = (value?: string) => (value ? methodLabelMap[value] ?? value : "-");

const assetLabel = computed(() => {
  if (!selectedAsset.value) return "";
  return selectedAsset.value.deviceCode
    ? `${selectedAsset.value.assetCode} / ${selectedAsset.value.deviceCode} ${selectedAsset.value.name}`
    : `${selectedAsset.value.assetCode} ${selectedAsset.value.name}`;
});

const loadPolicies = async () => {
  try {
    const resp = await depreciationApi.listPolicies({ page: 0, size: 200 });
    if (resp.success) {
      policies.value = resp.data.items;
    }
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "折旧政策加载失败");
  }
};

const openPolicyForm = (policy?: DepreciationPolicy) => {
  if (policy) {
    Object.assign(policyForm, {
      id: policy.id,
      name: policy.name,
      method: policy.method,
      usefulLifeMonths: policy.usefulLifeMonths,
      residualRate: policy.residualRate,
      active: policy.active
    });
  } else {
    Object.assign(policyForm, {
      id: 0,
      name: "",
      method: "STRAIGHT_LINE",
      usefulLifeMonths: 36,
      residualRate: 0.05,
      active: true
    });
  }
  policyFormVisible.value = true;
};

const savePolicy = async () => {
  if (!policyForm.name) {
    ElMessage.error("请输入折旧政策名称");
    return;
  }
  const payload = {
    name: policyForm.name,
    method: policyForm.method,
    usefulLifeMonths: Number(policyForm.usefulLifeMonths),
    residualRate: Number(policyForm.residualRate),
    active: policyForm.active
  };
  try {
    if (policyForm.id) {
      await depreciationApi.updatePolicy(policyForm.id, payload);
      ElMessage.success("政策已更新");
    } else {
      await depreciationApi.createPolicy(payload);
      ElMessage.success("政策已创建");
    }
    policyFormVisible.value = false;
    await loadPolicies();
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "折旧政策保存失败");
  }
};

const removePolicy = async (policy: DepreciationPolicy) => {
  try {
    await depreciationApi.deletePolicy(policy.id);
    ElMessage.success("政策已删除");
    await loadPolicies();
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "折旧政策删除失败");
  }
};

const openAssetSearch = () => {
  assetSearchVisible.value = true;
  assetResults.value = [];
};

const searchAssets = async () => {
  try {
    const resp = await assetApi.list({ page: 0, size: 200, keyword: assetKeyword.value || undefined });
    if (resp.success) {
      assetResults.value = resp.data.items;
    }
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "资产查询失败");
  }
};

const selectAsset = async (asset: AssetListItem) => {
  try {
    const resp = await assetApi.get(asset.id);
    if (resp.success) {
      selectedAsset.value = resp.data;
      await loadRecords(asset.id);
      assetSearchVisible.value = false;
    }
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "资产详情加载失败");
  }
};

const loadRecords = async (assetId: number) => {
  try {
    const resp = await depreciationApi.listRecords(assetId);
    if (resp.success) {
      records.value = resp.data;
    }
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "折旧记录加载失败");
  }
};

const calculate = async () => {
  if (!selectedAsset.value) {
    ElMessage.error("请先选择资产");
    return;
  }
  if (!calcForm.asOfDate) {
    ElMessage.error("请选择截止日期");
    return;
  }
  const payload = {
    assetId: selectedAsset.value.id,
    asOfDate: calcForm.asOfDate
  };
  try {
    const resp = await depreciationApi.calculate(payload);
    if (resp.success) {
      records.value = resp.data;
      ElMessage.success("折旧记录已生成");
    }
  } catch (err: any) {
    ElMessage.error(err?.response?.data?.message || "折旧计算失败");
  }
};

onMounted(loadPolicies);
</script>

<style scoped>
.depreciation-page {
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

.asset-select {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 12px;
  margin-bottom: 12px;
}

.asset-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 12px;
  padding: 12px;
  background: #f6f8fb;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  margin-bottom: 12px;
}

.summary-label {
  font-size: 12px;
  color: #6b7c86;
}

.summary-value {
  font-size: 14px;
  font-weight: 600;
  color: #0b1f29;
}

.calc-form {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.record-block {
  margin-top: 12px;
}

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}
</style>
