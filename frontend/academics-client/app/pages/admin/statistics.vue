<script setup>
import { useAdminService } from "~/services/admin";

definePageMeta({
  layout: "admin",
  middleware: "admin",
});

const adminService = useAdminService();
const toast = useToast();
const { exportCSV, exportJSON, exportPDF, statsToCSV } = useExport();

// State
const loading = ref(true);
const stats = ref(null);
const distributions = ref(null);
const leaderboards = ref(null);
const timeline = ref([]);
const liveActivity = ref([]);
const aiInsights = ref(null);
const aiGeneratedAt = ref(null);
const aiLoading = ref(false);
const aiError = ref(null);

// Timeline controls
const timelinePeriod = ref("7d");
const customDateRange = ref({ start: null, end: null });

// Computed: Chart data
const timelineChartData = computed(() => {
  if (!timeline.value.length) return { series: [], categories: [] };

  return {
    series: [
      { name: "Uploads", data: timeline.value.map((d) => d.uploads) },
      { name: "Ratings", data: timeline.value.map((d) => d.ratings) },
      { name: "Comments", data: timeline.value.map((d) => d.comments) },
    ],
    categories: timeline.value.map((d) => d.label),
  };
});

const usersByRoleData = computed(() => {
  if (!distributions.value?.usersByRole) return { series: [], labels: [] };

  const data = distributions.value.usersByRole;
  return {
    series: Object.values(data),
    labels: Object.keys(data),
  };
});

const publicationsByAreaData = computed(() => {
  if (!distributions.value?.publicationsByArea)
    return { series: [], labels: [] };

  const data = distributions.value.publicationsByArea;
  // Filter out zero values
  const filtered = Object.entries(data).filter(([_, v]) => v > 0);
  return {
    series: filtered.map(([_, v]) => v),
    labels: filtered.map(([k]) => k),
  };
});

const ratingDistributionData = computed(() => {
  if (!distributions.value?.ratingDistribution)
    return { series: [], categories: [] };

  const data = distributions.value.ratingDistribution;
  return {
    series: [{ name: "Ratings", data: Object.values(data) }],
    categories: Object.keys(data).map((k) => `${k} Stars`),
  };
});

// Weekly trends for stat cards
const weeklyTrends = computed(() => {
  if (!stats.value) return {};

  const uploadsThisWeek = stats.value.uploadsThisWeek || 0;
  const ratingsThisWeek = stats.value.ratingsThisWeek || 0;
  const commentsThisWeek = stats.value.commentsThisWeek || 0;

  return {
    uploads:
      uploadsThisWeek > 0
        ? { value: uploadsThisWeek, direction: "up", label: "this week" }
        : null,
    ratings:
      ratingsThisWeek > 0
        ? { value: ratingsThisWeek, direction: "up", label: "this week" }
        : null,
    comments:
      commentsThisWeek > 0
        ? { value: commentsThisWeek, direction: "up", label: "this week" }
        : null,
  };
});

// Fetch data
async function fetchAllData() {
  loading.value = true;
  try {
    const [
      statsData,
      distributionsData,
      leaderboardsData,
      timelineData,
      activityData,
    ] = await Promise.all([
      adminService.getExtendedStats(),
      adminService.getDistributions(),
      adminService.getLeaderboards(10),
      adminService.getActivityTimeline({ period: timelinePeriod.value }),
      adminService.getLiveActivity(20),
    ]);

    stats.value = statsData;
    distributions.value = distributionsData;
    leaderboards.value = leaderboardsData;
    timeline.value = timelineData;
    liveActivity.value = activityData;
  } catch (error) {
    console.error("Failed to fetch statistics:", error);
    toast.error("Failed to load statistics");
  } finally {
    loading.value = false;
  }
}

// Fetch timeline data only
async function fetchTimeline() {
  try {
    const params = { period: timelinePeriod.value };
    if (
      timelinePeriod.value === "custom" &&
      customDateRange.value.start &&
      customDateRange.value.end
    ) {
      params.startDate = customDateRange.value.start;
      params.endDate = customDateRange.value.end;
    }
    timeline.value = await adminService.getActivityTimeline(params);
  } catch (error) {
    console.error("Failed to fetch timeline:", error);
  }
}

// Fetch live activity
async function fetchActivity() {
  try {
    liveActivity.value = await adminService.getLiveActivity(20);
  } catch (error) {
    console.error("Failed to fetch activity:", error);
  }
}

// Generate AI insights
async function generateInsights() {
  aiLoading.value = true;
  aiError.value = null;

  try {
    const result = await adminService.generateAIInsights();
    aiInsights.value = result.insights;
    aiGeneratedAt.value = result.generatedAt;
  } catch (error) {
    console.error("Failed to generate AI insights:", error);
    aiError.value =
      error.message || "Failed to generate insights. Please try again.";
  } finally {
    aiLoading.value = false;
  }
}

// Export functions
function handleExport(format) {
  const exportData = {
    overview: stats.value,
    distributions: distributions.value,
    leaderboards: leaderboards.value,
  };

  const filename = `platform-statistics-${new Date().toISOString().split("T")[0]}`;

  switch (format) {
    case "csv":
      exportCSV(filename, statsToCSV(exportData));
      toast.success("Statistics exported as CSV");
      break;
    case "json":
      exportJSON(filename, exportData);
      toast.success("Statistics exported as JSON");
      break;
    case "pdf":
      exportPDF(filename, exportData);
      toast.success("Statistics exported as PDF");
      break;
  }
}

// Watch for timeline period changes
watch(timelinePeriod, () => {
  if (timelinePeriod.value !== "custom") {
    fetchTimeline();
  }
});

// Watch for custom date range changes
watch(
  customDateRange,
  () => {
    if (
      timelinePeriod.value === "custom" &&
      customDateRange.value.start &&
      customDateRange.value.end
    ) {
      fetchTimeline();
    }
  },
  { deep: true },
);

// Initial fetch
onMounted(() => {
  fetchAllData();
});
</script>

<template>
  <div>
    <!-- Header -->
    <div
      class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mb-6"
    >
      <LayoutPageHeader
        title="Statistics"
        subtitle="Platform analytics and insights"
      />

      <!-- Export buttons -->
      <div class="flex items-center gap-2">
        <div class="relative group">
          <button
            class="btn-secondary flex items-center gap-2"
            :disabled="loading"
          >
            <svg
              class="w-4 h-4"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"
              />
            </svg>
            Export
          </button>

          <!-- Dropdown -->
          <div
            class="absolute right-0 mt-2 w-40 bg-white border-2 border-concrete-300 shadow-lg opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all z-10"
          >
            <button
              class="w-full px-4 py-2 text-left text-sm font-mono hover:bg-concrete-100 flex items-center gap-2"
              @click="handleExport('csv')"
            >
              <svg
                class="w-4 h-4"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M9 17v-2m3 2v-4m3 4v-6m2 10H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
                />
              </svg>
              Export CSV
            </button>
            <button
              class="w-full px-4 py-2 text-left text-sm font-mono hover:bg-concrete-100 flex items-center gap-2"
              @click="handleExport('json')"
            >
              <svg
                class="w-4 h-4"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4"
                />
              </svg>
              Export JSON
            </button>
            <button
              class="w-full px-4 py-2 text-left text-sm font-mono hover:bg-concrete-100 flex items-center gap-2"
              @click="handleExport('pdf')"
            >
              <svg
                class="w-4 h-4"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M7 21h10a2 2 0 002-2V9.414a1 1 0 00-.293-.707l-5.414-5.414A1 1 0 0012.586 3H7a2 2 0 00-2 2v14a2 2 0 002 2z"
                />
              </svg>
              Export PDF
            </button>
          </div>
        </div>

        <button
          class="btn-primary flex items-center gap-2"
          :disabled="loading"
          @click="fetchAllData"
        >
          <svg
            class="w-4 h-4"
            :class="{ 'animate-spin': loading }"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"
            />
          </svg>
          Refresh
        </button>
      </div>
    </div>

    <!-- Loading state -->
    <div
      v-if="loading && !stats"
      class="flex items-center justify-center py-20"
    >
      <UiSpinner size="lg" />
    </div>

    <template v-else>
      <!-- KPI Cards -->
      <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-4 mb-8">
        <AdminStatCard
          title="Users"
          :value="stats?.totalUsers || 0"
          icon="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"
          :loading="loading"
        />
        <AdminStatCard
          title="Publications"
          :value="stats?.totalPublications || 0"
          icon="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
          :trend="weeklyTrends.uploads"
          :loading="loading"
        />
        <AdminStatCard
          title="Comments"
          :value="stats?.totalComments || 0"
          icon="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"
          :trend="weeklyTrends.comments"
          :loading="loading"
        />
        <AdminStatCard
          title="Ratings"
          :value="stats?.totalRatings || 0"
          icon="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z"
          :trend="weeklyTrends.ratings"
          :loading="loading"
        />
        <AdminStatCard
          title="Tags"
          :value="stats?.totalTags || 0"
          icon="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z"
          :loading="loading"
        />
      </div>

      <!-- Activity Timeline Chart -->
      <div class="card border-2 border-concrete-300 p-4 mb-8">
        <div
          class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mb-4"
        >
          <h2
            class="font-mono font-bold text-lg uppercase tracking-wide text-concrete-700"
          >
            Activity Over Time
          </h2>

          <!-- Period selector -->
          <div class="flex items-center gap-2">
            <select
              v-model="timelinePeriod"
              class="px-3 py-1.5 text-sm font-mono border-2 border-concrete-300 focus:border-rust-500 focus:outline-none"
            >
              <option value="7d">Last 7 Days</option>
              <option value="30d">Last 30 Days</option>
              <option value="12m">Last 12 Months</option>
              <option value="custom">Custom Range</option>
            </select>

            <AdminDateRangePicker
              v-if="timelinePeriod === 'custom'"
              v-model="customDateRange"
            />
          </div>
        </div>

        <AdminChartsLineChart
          v-if="timelineChartData.categories.length"
          :series="timelineChartData.series"
          :categories="timelineChartData.categories"
          :height="350"
        />
        <div
          v-else
          class="flex items-center justify-center py-20 text-concrete-400 font-mono"
        >
          No activity data available
        </div>
      </div>

      <!-- Distribution Charts & Leaderboards Row -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
        <!-- Users by Role -->
        <div class="card border-2 border-concrete-300 p-4">
          <h3
            class="font-mono font-bold text-sm uppercase tracking-wide text-concrete-700 mb-4"
          >
            Users by Role
          </h3>
          <AdminChartsPieChart
            v-if="usersByRoleData.series.length"
            :series="usersByRoleData.series"
            :labels="usersByRoleData.labels"
            :height="280"
            :donut="true"
          />
          <div
            v-else
            class="flex items-center justify-center py-16 text-concrete-400 font-mono text-sm"
          >
            No data available
          </div>
        </div>

        <!-- Publications by Area -->
        <div class="card border-2 border-concrete-300 p-4">
          <h3
            class="font-mono font-bold text-sm uppercase tracking-wide text-concrete-700 mb-4"
          >
            Publications by Scientific Area
          </h3>
          <AdminChartsPieChart
            v-if="publicationsByAreaData.series.length"
            :series="publicationsByAreaData.series"
            :labels="publicationsByAreaData.labels"
            :height="280"
            :donut="true"
          />
          <div
            v-else
            class="flex items-center justify-center py-16 text-concrete-400 font-mono text-sm"
          >
            No data available
          </div>
        </div>
      </div>

      <!-- Rating Distribution -->
      <div class="card border-2 border-concrete-300 p-4 mb-8">
        <h3
          class="font-mono font-bold text-sm uppercase tracking-wide text-concrete-700 mb-4"
        >
          Rating Distribution
        </h3>
        <AdminChartsBarChart
          v-if="ratingDistributionData.categories.length"
          :series="ratingDistributionData.series"
          :categories="ratingDistributionData.categories"
          :height="250"
          :show-data-labels="true"
        />
        <div
          v-else
          class="flex items-center justify-center py-16 text-concrete-400 font-mono text-sm"
        >
          No ratings data available
        </div>
      </div>

      <!-- Leaderboards & AI Insights Row -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
        <!-- Leaderboards -->
        <div class="lg:col-span-2 space-y-6">
          <!-- Top Publications -->
          <div class="card border-2 border-concrete-300">
            <div class="p-4 border-b-2 border-concrete-200 bg-concrete-100">
              <h3
                class="font-mono font-bold text-sm uppercase tracking-wide text-concrete-700"
              >
                Top Rated Publications
              </h3>
            </div>
            <div class="divide-y divide-concrete-200">
              <div
                v-for="(pub, index) in leaderboards?.topPublications || []"
                :key="pub.id"
                class="p-3 flex items-center gap-3 hover:bg-concrete-50"
              >
                <span
                  class="w-6 h-6 flex items-center justify-center bg-rust-100 text-rust-700 font-mono font-bold text-sm"
                >
                  {{ index + 1 }}
                </span>
                <div class="flex-1 min-w-0">
                  <p class="text-sm font-medium text-concrete-800 truncate">
                    {{ pub.title }}
                  </p>
                  <p class="text-xs text-concrete-500 font-mono">
                    {{ pub.ratingCount }} ratings
                  </p>
                </div>
                <div class="flex items-center gap-1 text-yellow-600">
                  <svg class="w-4 h-4 fill-current" viewBox="0 0 20 20">
                    <path
                      d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z"
                    />
                  </svg>
                  <span class="font-mono text-sm font-bold">{{
                    pub.averageRating?.toFixed(1)
                  }}</span>
                </div>
              </div>
              <div
                v-if="!leaderboards?.topPublications?.length"
                class="p-8 text-center text-concrete-400 font-mono text-sm"
              >
                No rated publications yet
              </div>
            </div>
          </div>

          <!-- Most Active Users -->
          <div class="card border-2 border-concrete-300">
            <div class="p-4 border-b-2 border-concrete-200 bg-concrete-100">
              <h3
                class="font-mono font-bold text-sm uppercase tracking-wide text-concrete-700"
              >
                Most Active Users
              </h3>
            </div>
            <div class="divide-y divide-concrete-200">
              <div
                v-for="(user, index) in leaderboards?.mostActiveUsers || []"
                :key="user.username"
                class="p-3 flex items-center gap-3 hover:bg-concrete-50"
              >
                <span
                  class="w-6 h-6 flex items-center justify-center bg-rust-100 text-rust-700 font-mono font-bold text-sm"
                >
                  {{ index + 1 }}
                </span>
                <UiAvatar :name="user.name" size="sm" />
                <div class="flex-1 min-w-0">
                  <p class="text-sm font-medium text-concrete-800">
                    {{ user.name }}
                  </p>
                  <p class="text-xs text-concrete-500 font-mono">
                    @{{ user.username }}
                  </p>
                </div>
                <div class="text-right">
                  <p class="text-sm font-bold font-mono text-concrete-700">
                    {{ user.totalActions }}
                  </p>
                  <p class="text-xs text-concrete-400">actions</p>
                </div>
              </div>
              <div
                v-if="!leaderboards?.mostActiveUsers?.length"
                class="p-8 text-center text-concrete-400 font-mono text-sm"
              >
                No user activity yet
              </div>
            </div>
          </div>

          <!-- Popular Tags -->
          <div class="card border-2 border-concrete-300">
            <div class="p-4 border-b-2 border-concrete-200 bg-concrete-100">
              <h3
                class="font-mono font-bold text-sm uppercase tracking-wide text-concrete-700"
              >
                Popular Tags
              </h3>
            </div>
            <div class="p-4 flex flex-wrap gap-2">
              <div
                v-for="tag in leaderboards?.popularTags || []"
                :key="tag.id"
                class="px-3 py-1.5 border-2 border-concrete-300 bg-concrete-50 hover:border-rust-500 transition-colors"
              >
                <span class="font-mono text-sm text-concrete-700"
                  >#{{ tag.name }}</span
                >
                <span class="ml-2 text-xs text-concrete-500"
                  >{{ tag.publicationCount }} pubs</span
                >
              </div>
              <div
                v-if="!leaderboards?.popularTags?.length"
                class="w-full text-center py-4 text-concrete-400 font-mono text-sm"
              >
                No tags yet
              </div>
            </div>
          </div>
        </div>

        <!-- AI Insights & Live Activity -->
        <div class="space-y-6">
          <AdminAIInsightsPanel
            :insights="aiInsights"
            :generated-at="aiGeneratedAt"
            :loading="aiLoading"
            :error="aiError"
            @generate="generateInsights"
          />

          <AdminLiveActivityFeed
            :activities="liveActivity"
            :loading="loading"
            :max-items="10"
            @refresh="fetchActivity"
          />
        </div>
      </div>

      <!-- Additional Stats -->
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
        <AdminStatCard
          title="Active Users"
          :value="stats?.activeUsers || 0"
          icon="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"
          color="success"
          :loading="loading"
        />
        <AdminStatCard
          title="Hidden Publications"
          :value="stats?.hiddenPublications || 0"
          icon="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21"
          :loading="loading"
        />
        <AdminStatCard
          title="Avg Rating"
          :value="stats?.averageRating?.toFixed(2) || '0.00'"
          icon="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z"
          color="rust"
          :loading="loading"
        />
        <AdminStatCard
          title="AI Summaries"
          :value="stats?.publicationsWithAISummary || 0"
          icon="M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17h14a2 2 0 002-2V5a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"
          :loading="loading"
        />
      </div>
    </template>
  </div>
</template>
