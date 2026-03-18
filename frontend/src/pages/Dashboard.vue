<template>
  <div class="admin-page dashboard-page">
    <section class="admin-header">
      <div class="admin-heading">
        <div class="admin-title">资产总览</div>
        <div class="admin-subtitle">汇总当前账号可查看的资产分布、状态与近 30 天新增趋势</div>
      </div>
      <div class="admin-actions">
        <el-button size="default" @click="refresh" :loading="loading">
          <el-icon><Refresh /></el-icon>
          <span>刷新数据</span>
        </el-button>
      </div>
    </section>

    <section class="admin-summary-strip">
      <div v-for="card in kpis" :key="card.label" class="admin-summary-card" :class="card.className">
        <div class="admin-summary-icon">
          <el-icon><component :is="card.icon" /></el-icon>
        </div>
        <div>
          <div class="admin-summary-label">{{ card.label }}</div>
          <div class="admin-summary-value">{{ card.value }}</div>
        </div>
      </div>
    </section>

    <section class="admin-grid dashboard-grid">
      <div class="admin-card">
        <div class="admin-card-head">
          <div>
            <div class="admin-card-title">
              <el-icon class="card-icon"><Monitor /></el-icon>
              设备分组
            </div>
            <div class="admin-card-subtitle">电子设备与办公设备的当前数量分布</div>
          </div>
        </div>
        <div class="metric-list">
          <div v-for="item in groupStats" :key="item.label" class="metric-item">
            <div class="metric-top">
              <span class="metric-label">{{ item.label }}</span>
              <strong class="metric-number">{{ item.value }}</strong>
            </div>
            <div class="metric-track">
              <div class="metric-fill" :style="{ width: barWidth(item.value, maxGroup) }"></div>
            </div>
          </div>
        </div>
      </div>

      <div class="admin-card">
        <div class="admin-card-head">
          <div>
            <div class="admin-card-title">
              <el-icon class="card-icon"><Collection /></el-icon>
              使用状态
            </div>
            <div class="admin-card-subtitle">按状态统计在库、在用、闲置、维修与处置情况</div>
          </div>
        </div>
        <div class="status-list">
          <div v-for="item in statusStats" :key="item.key" class="status-item">
            <div class="status-label">
              <el-tag size="small" :type="statusTagType(item.key)" effect="light">
                {{ item.label }}
              </el-tag>
            </div>
            <div class="status-track">
              <div class="status-fill" :class="statusFillClass(item.key)" :style="{ width: barWidth(item.value, maxStatus) }"></div>
            </div>
            <div class="status-value">{{ item.value }}</div>
          </div>
        </div>
      </div>

      <div class="admin-card is-wide">
        <div class="admin-card-head">
          <div>
            <div class="admin-card-title">
              <el-icon class="card-icon"><TrendCharts /></el-icon>
              每日新增资产
            </div>
            <div class="admin-card-subtitle">近 30 天新增资产走势，无新增时保持水平线，有变化时在拐点标记圆点</div>
          </div>
        </div>
        <div class="timeline-chart">
          <div class="y-axis">
            <span v-for="tick in yAxisTicks" :key="tick">{{ tick }}</span>
          </div>
          <div class="chart-area">
            <div class="chart-canvas">
              <svg class="timeline-svg" viewBox="0 0 100 40" preserveAspectRatio="none">
                <defs>
                  <linearGradient id="lineGradient" x1="0%" y1="0%" x2="100%" y2="0%">
                    <stop offset="0%" style="stop-color:#3b82f6;stop-opacity:1" />
                    <stop offset="100%" style="stop-color:#8b5cf6;stop-opacity:1" />
                  </linearGradient>
                  <linearGradient id="areaGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                    <stop offset="0%" style="stop-color:#3b82f6;stop-opacity:0.2" />
                    <stop offset="100%" style="stop-color:#3b82f6;stop-opacity:0" />
                  </linearGradient>
                </defs>
                <path class="timeline-grid" d="M0 2 H100 M0 20 H100 M0 38 H100" />
                <polygon class="timeline-area" :points="dailyAreaPoints" />
                <polyline class="timeline-line" :points="dailyLinePoints" />
              </svg>
              <span
                v-for="(point, index) in dailyDotPoints"
                :key="index"
                class="timeline-dot"
                :style="{ left: point.left, top: point.top }"
              ></span>
            </div>
            <div class="x-axis">
              <span v-for="(item, index) in dailyStats" :key="item.date">{{ formatAxisLabel(item.date, index) }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="admin-card is-wide">
        <div class="admin-card-head">
          <div>
            <div class="admin-card-title">
              <el-icon class="card-icon"><Grid /></el-icon>
              资产类别分布
            </div>
            <div class="admin-card-subtitle">按具体设备类别统计，方便快速识别高频资产</div>
          </div>
        </div>
        <div class="category-grid">
          <div v-if="assetCategories.length === 0" class="admin-empty">
            <el-icon class="empty-icon"><Box /></el-icon>
            <div>暂无分类数据</div>
          </div>
          <div v-for="item in assetCategories" :key="item" class="category-item" :class="{ 'is-high': countByCategory(item) > 10 }">
            <div class="category-icon">
              <el-icon><component :is="getCategoryIcon(item)" /></el-icon>
            </div>
            <div class="category-info">
              <div class="category-name">{{ safeText(item) }}</div>
              <div class="category-count">{{ countByCategory(item) }}</div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import {
  Box,
  Grid,
  Histogram,
  Refresh,
  Monitor,
  Collection,
  TrendCharts,
  Printer,
  Phone,
  Cellphone,
  VideoCamera,
  Headset,
  OfficeBuilding,
  FirstAidKit,
  Tools,
  Folder,
  DocumentCopy
} from "@element-plus/icons-vue";
import { dashboardApi, type DashboardSummary } from "../api/dashboard";
import { assetCategoryGroups, assetCategories } from "../constants/assetCategories";

const DAILY_WINDOW_DAYS = 30;
const loading = ref(false);
const summary = reactive<DashboardSummary>({
  total: 0,
  byType: {},
  byStatus: {},
  byCategory: [],
  dailyNew: []
});

const statusLabels = [
  { key: "IN_STOCK", label: "在库" },
  { key: "IN_USE", label: "在用" },
  { key: "IDLE", label: "闲置" },
  { key: "MAINTENANCE", label: "维修" },
  { key: "SCRAPPED", label: "报废" },
  { key: "DISPOSED", label: "处置" }
];

const categoryIconMap: Record<string, any> = {
  "台式机": Monitor,
  "笔记本": Monitor,
  "打印机": Printer,
  "扫描仪": Printer,
  "投影仪": VideoCamera,
  "电话": Phone,
  "手机": Cellphone,
  "耳机": Headset,
  "会议室设备": VideoCamera,
  "办公桌椅": OfficeBuilding,
  "文件柜": Folder,
  "医疗急救": FirstAidKit,
  "工具": Tools
};

const getCategoryIcon = (category: string) => {
  for (const [key, icon] of Object.entries(categoryIconMap)) {
    if (category.includes(key)) return icon;
  }
  return Box;
};

const countByStatus = (key: string) => summary.byStatus?.[key] ?? 0;
const categoryCountMap = computed(() =>
  summary.byCategory.reduce<Record<string, number>>((acc, item) => {
    acc[item.category] = item.count;
    return acc;
  }, {})
);
const countByCategory = (name: string) => categoryCountMap.value[name] ?? 0;

const safeText = (value?: string | null) => {
  if (!value) return "";
  if (value.includes("??") || value.includes("\uFFFD")) {
    return "数据异常";
  }
  return value;
};

const groupStats = computed(() =>
  assetCategoryGroups.map((group) => ({
    label: group.label,
    value: group.options.reduce((sum, item) => sum + countByCategory(item), 0)
  }))
);
const maxGroup = computed(() => Math.max(1, ...groupStats.value.map((item) => item.value)));

const statusStats = computed(() =>
  statusLabels.map((item) => ({
    ...item,
    value: countByStatus(item.key)
  }))
);
const maxStatus = computed(() => Math.max(1, ...statusStats.value.map((item) => item.value)));

const dailyStats = computed(() => {
  if (summary.dailyNew?.length) {
    return summary.dailyNew;
  }
  const today = new Date();
  const fallback = [] as { date: string; count: number }[];
  for (let i = DAILY_WINDOW_DAYS - 1; i >= 0; i -= 1) {
    const date = new Date(today);
    date.setDate(today.getDate() - i);
    fallback.push({ date: date.toISOString().slice(0, 10), count: 0 });
  }
  return fallback;
});
const maxDaily = computed(() => Math.max(1, ...dailyStats.value.map((item) => item.count)));
const chartHeight = 40;
const chartPaddingTop = 2;
const chartPaddingBottom = 4;
const chartUsableHeight = chartHeight - chartPaddingTop - chartPaddingBottom;

const dailyPointCoords = computed(() => {
  const points = dailyStats.value;
  if (points.length === 0) return [];
  const max = maxDaily.value;
  return points.map((item, index) => {
    const x = points.length === 1 ? 50 : (index / (points.length - 1)) * 100;
    const ratio = max === 0 ? 0 : item.count / max;
    const y = chartHeight - chartPaddingBottom - ratio * chartUsableHeight;
    return { x, y };
  });
});

const dailyLinePoints = computed(() =>
  dailyPointCoords.value.map((point) => `${point.x},${point.y}`).join(" ")
);

const dailyAreaPoints = computed(() => {
  const points = dailyPointCoords.value;
  if (points.length === 0) return "";
  const first = points[0];
  const last = points[points.length - 1];
  const bottomY = chartHeight - chartPaddingBottom;
  return `${first.x},${bottomY} ${dailyLinePoints.value} ${last.x},${bottomY}`;
});

const dailyTurningPoints = computed(() => {
  const points = dailyPointCoords.value;
  const counts = dailyStats.value.map((item) => item.count);
  if (points.length < 2) return [];
  if (!counts.some((count) => count > 0)) return [];
  const result: Array<{ x: number; y: number }> = [];
  for (let i = 0; i < points.length; i += 1) {
    if (i === 0) {
      if (counts[i] !== counts[i + 1]) {
        result.push(points[i]);
      }
      continue;
    }
    if (i === points.length - 1) {
      if (counts[i] !== counts[i - 1]) {
        result.push(points[i]);
      }
      continue;
    }
    const prev = counts[i - 1];
    const curr = counts[i];
    const next = counts[i + 1];
    const slope1 = curr - prev;
    const slope2 = next - curr;
    if (slope1 === 0 && slope2 === 0) continue;
    if ((slope1 === 0 && slope2 !== 0)
      || (slope1 !== 0 && slope2 === 0)
      || (slope1 > 0 && slope2 < 0)
      || (slope1 < 0 && slope2 > 0)) {
      result.push(points[i]);
    }
  }
  return result;
});

const dailyDotPoints = computed(() =>
  dailyTurningPoints.value.map((point) => ({
    left: `${point.x}%`,
    top: `${(point.y / chartHeight) * 100}%`
  }))
);

const formatAxisLabel = (date: string, index: number) => {
  const span = dailyStats.value.length;
  if (span > 20) {
    return index % 3 === 0 || index === span - 1 ? date.slice(5) : "";
  }
  return date.slice(5);
};

const yAxisTicks = computed(() => {
  const max = maxDaily.value;
  const mid = Math.round(max / 2);
  return [max, mid, 0];
});

const kpis = computed(() => [
  { label: "资产总数", value: summary.total ?? 0, icon: Box, className: "is-total" },
  { label: "近 30 天新增", value: dailyStats.value.reduce((sum, item) => sum + item.count, 0), icon: Histogram, className: "is-new" },
  {
    label: "资产类别数",
    value: summary.byCategory.filter((item) => item.category && item.category.trim()).length,
    icon: Grid,
    className: "is-category"
  }
]);

const barWidth = (value: number, max: number) => `${Math.round((value / Math.max(1, max)) * 100)}%`;

const statusTagType = (key: string) => {
  switch (key) {
    case "IN_USE": return "success";
    case "IN_STOCK": return "primary";
    case "IDLE": return "warning";
    case "MAINTENANCE": return "danger";
    case "SCRAPPED":
    case "DISPOSED":
      return "info";
    default: return "info";
  }
};

const statusFillClass = (key: string) => {
  switch (key) {
    case "IN_USE": return "is-success";
    case "IN_STOCK": return "is-primary";
    case "IDLE": return "is-warning";
    case "MAINTENANCE": return "is-danger";
    default: return "";
  }
};

const refresh = async () => {
  loading.value = true;
  try {
    const response = await dashboardApi.summary();
    if (response.success) {
      summary.total = response.data.total ?? 0;
      summary.byType = response.data.byType ?? {};
      summary.byStatus = response.data.byStatus ?? {};
      summary.byCategory = response.data.byCategory ?? [];
      summary.dailyNew = response.data.dailyNew ?? [];
    }
  } finally {
    loading.value = false;
  }
};

onMounted(refresh);
</script>

<style scoped>
.dashboard-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.is-wide {
  grid-column: 1 / -1;
}

.card-icon {
  margin-right: 8px;
  color: #3b82f6;
  font-size: 18px;
  vertical-align: middle;
}

.metric-list,
.status-list {
  display: grid;
  gap: 14px;
}

.metric-item {
  padding: 14px 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  transition: all 0.2s ease;
}

.metric-item:hover {
  border-color: #3b82f6;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.1);
}

.metric-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.metric-label {
  font-size: 14px;
  color: #475569;
  font-weight: 500;
}

.metric-number {
  font-size: 20px;
  color: #1e293b;
  font-weight: 700;
}

.metric-track {
  height: 8px;
  background: #e2e8f0;
  border-radius: 999px;
  overflow: hidden;
}

.metric-fill {
  height: 100%;
  background: linear-gradient(90deg, #3b82f6 0%, #8b5cf6 100%);
  border-radius: 999px;
  transition: width 0.6s ease;
}

.status-item {
  display: grid;
  grid-template-columns: 80px 1fr 50px;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid #f1f5f9;
}

.status-item:last-child {
  border-bottom: none;
}

.status-label {
  font-size: 13px;
}

.status-track {
  height: 8px;
  background: #e2e8f0;
  border-radius: 999px;
  overflow: hidden;
}

.status-fill {
  height: 100%;
  background: linear-gradient(90deg, #64748b 0%, #94a3b8 100%);
  border-radius: 999px;
  transition: width 0.6s ease;
}

.status-fill.is-success {
  background: linear-gradient(90deg, #22c55e 0%, #16a34a 100%);
}

.status-fill.is-primary {
  background: linear-gradient(90deg, #3b82f6 0%, #2563eb 100%);
}

.status-fill.is-warning {
  background: linear-gradient(90deg, #f59e0b 0%, #d97706 100%);
}

.status-fill.is-danger {
  background: linear-gradient(90deg, #ef4444 0%, #dc2626 100%);
}

.status-value {
  font-size: 14px;
  color: #1e293b;
  text-align: right;
  font-weight: 700;
}

.timeline-chart {
  display: grid;
  grid-template-columns: 50px 1fr;
  gap: 16px;
  align-items: center;
}

.y-axis {
  display: grid;
  grid-template-rows: repeat(3, 1fr);
  font-size: 12px;
  color: #64748b;
  text-align: right;
  padding-right: 8px;
  font-weight: 600;
}

.chart-area {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.chart-canvas {
  position: relative;
  width: 100%;
  height: 180px;
  background: linear-gradient(180deg, #f8fafc 0%, #ffffff 100%);
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  overflow: hidden;
}

.timeline-svg {
  width: 100%;
  height: 100%;
}

.timeline-grid {
  stroke: #e2e8f0;
  stroke-width: 1;
  fill: none;
  stroke-dasharray: 4 4;
}

.timeline-area {
  fill: url(#areaGradient);
}

.timeline-line {
  fill: none;
  stroke: url(#lineGradient);
  stroke-width: 3;
  stroke-linecap: round;
  stroke-linejoin: round;
  vector-effect: non-scaling-stroke;
}

.timeline-dot {
  position: absolute;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #ffffff;
  border: 3px solid #3b82f6;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.4);
  transform: translate(-50%, -50%);
}

.x-axis {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(28px, 1fr));
  gap: 4px;
  font-size: 11px;
  color: #64748b;
  text-align: center;
  font-weight: 500;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 12px;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  transition: all 0.2s ease;
}

.category-item:hover {
  border-color: #3b82f6;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.1);
  transform: translateY(-2px);
}

.category-item.is-high {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border-color: #3b82f6;
}

.category-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border-radius: 10px;
  color: #ffffff;
  font-size: 20px;
  flex-shrink: 0;
}

.category-info {
  flex: 1;
  min-width: 0;
}

.category-name {
  font-size: 13px;
  color: #475569;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.category-count {
  margin-top: 4px;
  font-size: 20px;
  font-weight: 800;
  color: #1e293b;
  line-height: 1;
}

.empty-icon {
  font-size: 48px;
  color: #cbd5e1;
  margin-bottom: 12px;
}

.admin-summary-card.is-total .admin-summary-icon {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: #ffffff;
}

.admin-summary-card.is-new .admin-summary-icon {
  background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
  color: #ffffff;
}

.admin-summary-card.is-category .admin-summary-icon {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: #ffffff;
}

@media (max-width: 1100px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .category-grid {
    grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  }
}

@media (max-width: 640px) {
  .timeline-chart {
    grid-template-columns: 40px 1fr;
  }

  .chart-canvas {
    height: 140px;
  }

  .category-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .status-item {
    grid-template-columns: 70px 1fr 40px;
  }
}
</style>
