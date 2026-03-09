<template>
  <div class="admin-page dashboard-page">
    <section class="admin-header">
      <div class="admin-heading">
        <div class="admin-title">资产总览</div>
        <div class="admin-subtitle">汇总当前账号可查看的资产分布、状态与近 30 天新增趋势</div>
      </div>
      <div class="admin-actions">
        <el-button size="small" @click="refresh" :loading="loading">
          <el-icon><Refresh /></el-icon>
          <span>刷新数据</span>
        </el-button>
      </div>
    </section>

    <section class="admin-summary-strip">
      <div v-for="card in kpis" :key="card.label" class="admin-summary-card">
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
            <div class="admin-card-title">设备分组</div>
            <div class="admin-card-subtitle">电子设备与办公设备的当前数量分布</div>
          </div>
        </div>
        <div class="metric-list">
          <div v-for="item in groupStats" :key="item.label" class="metric-item">
            <div class="metric-top">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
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
            <div class="admin-card-title">使用状态</div>
            <div class="admin-card-subtitle">按状态统计在库、在用、闲置、维修与处置情况</div>
          </div>
        </div>
        <div class="status-list">
          <div v-for="item in statusStats" :key="item.key" class="status-item">
            <div class="status-label">{{ item.label }}</div>
            <div class="status-track">
              <div class="status-fill" :style="{ width: barWidth(item.value, maxStatus) }"></div>
            </div>
            <div class="status-value">{{ item.value }}</div>
          </div>
        </div>
      </div>

      <div class="admin-card is-wide">
        <div class="admin-card-head">
          <div>
            <div class="admin-card-title">每日新增资产</div>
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

      <div class="admin-card is-wide">
        <div class="admin-card-head">
          <div>
            <div class="admin-card-title">资产类别分布</div>
            <div class="admin-card-subtitle">按具体设备类别统计，方便快速识别高频资产</div>
          </div>
        </div>
        <div class="category-grid">
          <div v-if="assetCategories.length === 0" class="admin-empty">暂无分类数据</div>
          <div v-for="item in assetCategories" :key="item" class="category-item">
            <div class="category-name">{{ safeText(item) }}</div>
            <div class="category-count">{{ countByCategory(item) }}</div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { Box, Grid, Histogram, Refresh } from "@element-plus/icons-vue";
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
  { label: "资产总数", value: summary.total ?? 0, icon: Box },
  { label: "近 30 天新增", value: dailyStats.value.reduce((sum, item) => sum + item.count, 0), icon: Histogram },
  {
    label: "资产类别数",
    value: summary.byCategory.filter((item) => item.category && item.category.trim()).length,
    icon: Grid
  }
]);

const barWidth = (value: number, max: number) => `${Math.round((value / Math.max(1, max)) * 100)}%`;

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

.metric-list,
.status-list {
  display: grid;
  gap: 10px;
}

.metric-item,
.category-item {
  padding: 10px 12px;
  border: 1px solid #d8e2eb;
  border-radius: 6px;
  background: #f7fafc;
}

.metric-top {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  font-size: 13px;
  color: #314b60;
}

.metric-top strong {
  font-size: 16px;
  color: #1f3447;
}

.metric-track,
.status-track {
  margin-top: 8px;
  height: 6px;
  background: #e3ebf2;
  border-radius: 999px;
  overflow: hidden;
}

.metric-fill,
.status-fill {
  height: 100%;
  background: #3a78b7;
}

.status-item {
  display: grid;
  grid-template-columns: 80px 1fr 42px;
  align-items: center;
  gap: 10px;
}

.status-label,
.status-value {
  font-size: 12px;
  color: #566d80;
}

.status-value {
  text-align: right;
  font-weight: 600;
  color: #1f3447;
}

.timeline-chart {
  display: grid;
  grid-template-columns: 44px 1fr;
  gap: 10px;
  align-items: center;
}

.y-axis {
  display: grid;
  grid-template-rows: repeat(3, 1fr);
  font-size: 11px;
  color: #708494;
  text-align: right;
  padding-right: 4px;
}

.chart-area {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.chart-canvas {
  position: relative;
  width: 100%;
  height: 168px;
}

.timeline-svg {
  width: 100%;
  height: 168px;
}

.timeline-grid {
  stroke: #dde7ef;
  stroke-width: 0.6;
  fill: none;
}

.timeline-line {
  fill: none;
  stroke: #2f76ba;
  stroke-width: 0.26;
  stroke-linecap: round;
  stroke-linejoin: round;
  vector-effect: non-scaling-stroke;
}

.timeline-dot {
  position: absolute;
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: #2f76ba;
  transform: translate(-50%, -50%);
}

.x-axis {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(24px, 1fr));
  gap: 2px;
  font-size: 10px;
  color: #708494;
  text-align: center;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 10px;
}

.category-name {
  font-size: 12px;
  color: #5e7383;
}

.category-count {
  margin-top: 6px;
  font-size: 18px;
  font-weight: 700;
  color: #1f3447;
}

@media (max-width: 1100px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}
</style>
