<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <div>
        <div class="dashboard-title">资产总览</div>
        <div class="dashboard-sub">实时统计当前部门可见资产数据</div>
      </div>
      <el-button size="small" @click="refresh" :loading="loading">
        <el-icon><Refresh /></el-icon>
        <span>刷新数据</span>
      </el-button>
    </div>

    <div class="kpi-grid">
      <div v-for="card in kpis" :key="card.label" class="kpi-card">
        <div class="kpi-label">{{ card.label }}</div>
        <div class="kpi-value">{{ card.value }}</div>
      </div>
    </div>

    <div class="dashboard-grid">
      <div class="panel">
        <div class="panel-title">设备分组</div>
        <div class="group-grid">
          <div v-for="item in groupStats" :key="item.label" class="group-card">
            <div class="group-label">{{ item.label }}</div>
            <div class="group-value">{{ item.value }}</div>
            <div class="group-track">
              <div class="group-fill" :style="{ width: barWidth(item.value, maxGroup) }"></div>
            </div>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-title">按使用状态</div>
        <div class="bar-list">
          <div v-for="item in statusStats" :key="item.key" class="bar-item">
            <div class="bar-label">{{ item.label }}</div>
            <div class="bar-track">
              <div class="bar-fill status" :style="{ width: barWidth(item.value, maxStatus) }"></div>
            </div>
            <div class="bar-value">{{ item.value }}</div>
          </div>
        </div>
      </div>

      <div class="panel panel-wide">
        <div class="panel-title">每日新增资产</div>
        <div class="timeline-chart">
          <div class="y-axis">
            <span v-for="tick in yAxisTicks" :key="tick">{{ tick }}</span>
          </div>
          <div class="chart-area">
            <div class="chart-canvas">
              <svg class="timeline-svg" viewBox="0 0 100 40" preserveAspectRatio="none">
                <path class="timeline-grid" d="M0 2 H100 M0 20 H100 M0 38 H100" />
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

      <div class="panel panel-wide">
        <div class="panel-title">按资产类别</div>
        <div class="panel-note">展示具体设备品类，建议重点关注数量较高的类别</div>
        <div class="category-grid">
          <div v-if="assetCategories.length === 0" class="category-empty">暂无分类数据</div>
          <div v-for="item in assetCategories" :key="item" class="category-item">
            <div class="category-name">{{ safeText(item) }}</div>
            <div class="category-count">{{ countByCategory(item) }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { dashboardApi, type DashboardSummary } from "../api/dashboard";
import { assetCategoryGroups, assetCategories } from "../constants/assetCategories";
import { Refresh } from "@element-plus/icons-vue";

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
    if (slope1 === 0 && slope2 === 0) {
      continue;
    }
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
  { label: "资产总数", value: summary.total ?? 0 },
  { label: "近30天新增", value: dailyStats.value.reduce((sum, item) => sum + item.count, 0) },
  {
    label: "资产类别数",
    value: summary.byCategory.filter((item) => item.category && item.category.trim()).length
  }
]);

const barWidth = (value: number, max: number) => `${Math.round((value / Math.max(1, max)) * 100)}%`;
const barHeight = (value: number, max: number) => `${Math.round((value / Math.max(1, max)) * 100)}%`;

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
.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 24px;
}

.dashboard-title {
  font-size: 22px;
  font-weight: 700;
}

.dashboard-sub {
  color: #6b7c86;
  margin-top: 6px;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.kpi-card {
  padding: 16px;
  border-radius: 16px;
  background: #ffffff;
  border: 1px solid #dbe7f3;
}

.kpi-label {
  font-size: 13px;
  color: #6b7c86;
}

.kpi-value {
  font-size: 26px;
  font-weight: 700;
  margin-top: 8px;
  color: #0b4f6c;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 18px;
}

.panel {
  border-radius: 16px;
  border: 1px solid #e4edf3;
  background: #ffffff;
  padding: 18px;
}

.panel-wide {
  grid-column: 1 / -1;
}

.panel-title {
  font-weight: 600;
  margin-bottom: 12px;
  color: #0b4f6c;
}

.panel-note {
  margin-top: -2px;
  margin-bottom: 12px;
  font-size: 12px;
  color: #6d8291;
}

.group-grid {
  display: grid;
  gap: 12px;
}

.group-card {
  padding: 12px 14px;
  border-radius: 14px;
  background: #ffffff;
  border: 1px solid #dbe7f3;
}

.group-label {
  font-size: 12px;
  color: #475569;
}

.group-value {
  font-size: 20px;
  font-weight: 700;
  margin-top: 4px;
  color: #0f172a;
}

.group-track {
  margin-top: 10px;
  height: 6px;
  background: #e1ebf4;
  border-radius: 999px;
  overflow: hidden;
}

.group-fill {
  height: 100%;
  background: #2f80ed;
}

.bar-list {
  display: grid;
  gap: 12px;
}

.bar-item {
  display: grid;
  grid-template-columns: 90px 1fr 50px;
  align-items: center;
  gap: 12px;
}

.bar-label {
  font-size: 12px;
  color: #52606d;
}

.bar-track {
  height: 8px;
  background: #e1ebf4;
  border-radius: 999px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: #3b82f6;
}

.bar-fill.status {
  background: #f97316;
}

.bar-value {
  font-size: 13px;
  font-weight: 600;
  color: #0b4f6c;
  text-align: right;
}

.timeline-chart {
  display: grid;
  grid-template-columns: 50px 1fr;
  gap: 12px;
  align-items: center;
}

.y-axis {
  display: grid;
  grid-template-rows: repeat(3, 1fr);
  font-size: 12px;
  color: #64748b;
  text-align: right;
  padding-right: 6px;
}

.chart-area {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.chart-canvas {
  position: relative;
  width: 100%;
  height: 160px;
}

.timeline-svg {
  width: 100%;
  height: 160px;
}

.timeline-grid {
  stroke: #e2e8f0;
  stroke-width: 0.6;
  fill: none;
}

.timeline-line {
  fill: none;
  stroke: #0ea5e9;
  stroke-width: 0.32;
  stroke-linecap: round;
  stroke-linejoin: round;
  vector-effect: non-scaling-stroke;
}


.timeline-dot {
  position: absolute;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #0ea5e9;
  transform: translate(-50%, -50%);
}

.x-axis {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(24px, 1fr));
  gap: 2px;
  font-size: 10px;
  color: #64748b;
  text-align: center;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 12px;
}

.category-item {
  background: #ffffff;
  border-radius: 12px;
  padding: 12px;
  border: 1px solid #dbe7f3;
}

.category-name {
  font-size: 13px;
  color: #4b5d6a;
}

.category-count {
  font-size: 20px;
  font-weight: 700;
  color: #2f3a43;
  margin-top: 6px;
}

.category-empty {
  color: #8a97a3;
  font-size: 13px;
}
</style>
