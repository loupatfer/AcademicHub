<script setup>
import { useAdminService } from "~/services/admin";
import { useToast } from "~/composables/useToast";

definePageMeta({
  layout: "admin",
  middleware: "admin",
});

const adminService = useAdminService();
const toast = useToast();

// State
const stats = ref(null);
const recentLogs = ref([]);
const isLoading = ref(true);

// Fetch dashboard data
const fetchDashboardData = async () => {
  isLoading.value = true;
  try {
    const [statsData, logsData] = await Promise.all([
      adminService.getStats().catch(() => null),
      adminService.getAuditLogs({ size: 5 }).catch(() => ({ data: [] })),
    ]);

    stats.value = statsData;
    recentLogs.value = logsData?.data || [];
  } catch (error) {
    console.error("Failed to fetch dashboard data:", error);
    toast.error("Failed to load dashboard data");
  } finally {
    isLoading.value = false;
  }
};

// Format action for display
const formatAction = (action) => {
  const actions = {
    USER_CREATED: "Created user",
    USER_UPDATED: "Updated user",
    USER_DELETED: "Deleted user",
    USER_ACTIVATED: "Activated user",
    USER_DEACTIVATED: "Deactivated user",
    USER_ROLE_CHANGED: "Changed role",
    TAG_CREATED: "Created tag",
    TAG_DELETED: "Deleted tag",
  };
  return actions[action] || action;
};

// Get action badge class
const getActionBadgeClass = (action) => {
  if (action.includes("DELETE") || action.includes("DEACTIVATE"))
    return "badge-danger";
  if (action.includes("CREATE") || action.includes("ACTIVATE"))
    return "badge-success";
  return "badge-default";
};

// Initialize
onMounted(() => {
  fetchDashboardData();
});
</script>

<template>
  <div>
    <LayoutPageHeader
      title="Admin Dashboard"
      subtitle="System overview and management"
    />

    <!-- Loading -->
    <div v-if="isLoading" class="flex justify-center py-16">
      <UiSpinner size="lg" />
    </div>

    <template v-else>
      <!-- Stats Grid -->
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
        <div class="card">
          <div class="flex items-center gap-4">
            <div
              class="w-12 h-12 bg-concrete-200 flex items-center justify-center"
            >
              <svg
                class="w-6 h-6 text-concrete-600"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"
                />
              </svg>
            </div>
            <div>
              <p class="font-mono text-2xl font-bold">
                {{ stats?.totalUsers || 0 }}
              </p>
              <p class="font-mono text-xs uppercase text-concrete-600">
                Total Users
              </p>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="flex items-center gap-4">
            <div
              class="w-12 h-12 bg-concrete-200 flex items-center justify-center"
            >
              <svg
                class="w-6 h-6 text-concrete-600"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
                />
              </svg>
            </div>
            <div>
              <p class="font-mono text-2xl font-bold">
                {{ stats?.totalPublications || 0 }}
              </p>
              <p class="font-mono text-xs uppercase text-concrete-600">
                Publications
              </p>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="flex items-center gap-4">
            <div
              class="w-12 h-12 bg-concrete-200 flex items-center justify-center"
            >
              <svg
                class="w-6 h-6 text-concrete-600"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A2 2 0 013 12V7a4 4 0 014-4z"
                />
              </svg>
            </div>
            <div>
              <p class="font-mono text-2xl font-bold">
                {{ stats?.totalTags || 0 }}
              </p>
              <p class="font-mono text-xs uppercase text-concrete-600">Tags</p>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="flex items-center gap-4">
            <div
              class="w-12 h-12 bg-concrete-200 flex items-center justify-center"
            >
              <svg
                class="w-6 h-6 text-concrete-600"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"
                />
              </svg>
            </div>
            <div>
              <p class="font-mono text-2xl font-bold">
                {{ stats?.activeUsers || 0 }}
              </p>
              <p class="font-mono text-xs uppercase text-concrete-600">
                Active Users
              </p>
            </div>
          </div>
        </div>
      </div>

      <!-- Quick Actions & Recent Activity -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <!-- Quick Actions -->
        <div class="card">
          <h3 class="font-mono text-lg font-bold uppercase mb-4">
            Quick Actions
          </h3>

          <div class="space-y-3">
            <NuxtLink
              to="/admin/users/create"
              class="flex items-center gap-3 p-3 hover:bg-concrete-100 transition-colors no-underline group"
            >
              <div
                class="w-10 h-10 bg-concrete-200 flex items-center justify-center group-hover:bg-rust-100"
              >
                <svg
                  class="w-5 h-5 text-concrete-600 group-hover:text-rust-600"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z"
                  />
                </svg>
              </div>
              <div>
                <p
                  class="font-mono text-sm font-bold uppercase text-concrete-900"
                >
                  Create User
                </p>
                <p class="text-xs text-concrete-600">
                  Add a new user to the system
                </p>
              </div>
            </NuxtLink>

            <NuxtLink
              to="/admin/users"
              class="flex items-center gap-3 p-3 hover:bg-concrete-100 transition-colors no-underline group"
            >
              <div
                class="w-10 h-10 bg-concrete-200 flex items-center justify-center group-hover:bg-rust-100"
              >
                <svg
                  class="w-5 h-5 text-concrete-600 group-hover:text-rust-600"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"
                  />
                </svg>
              </div>
              <div>
                <p
                  class="font-mono text-sm font-bold uppercase text-concrete-900"
                >
                  Manage Users
                </p>
                <p class="text-xs text-concrete-600">
                  View and edit user accounts
                </p>
              </div>
            </NuxtLink>

            <NuxtLink
              to="/admin/tags"
              class="flex items-center gap-3 p-3 hover:bg-concrete-100 transition-colors no-underline group"
            >
              <div
                class="w-10 h-10 bg-concrete-200 flex items-center justify-center group-hover:bg-rust-100"
              >
                <svg
                  class="w-5 h-5 text-concrete-600 group-hover:text-rust-600"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A2 2 0 013 12V7a4 4 0 014-4z"
                  />
                </svg>
              </div>
              <div>
                <p
                  class="font-mono text-sm font-bold uppercase text-concrete-900"
                >
                  Manage Tags
                </p>
                <p class="text-xs text-concrete-600">Create and delete tags</p>
              </div>
            </NuxtLink>

            <NuxtLink
              to="/admin/audit-logs"
              class="flex items-center gap-3 p-3 hover:bg-concrete-100 transition-colors no-underline group"
            >
              <div
                class="w-10 h-10 bg-concrete-200 flex items-center justify-center group-hover:bg-rust-100"
              >
                <svg
                  class="w-5 h-5 text-concrete-600 group-hover:text-rust-600"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-3 7h3m-3 4h3m-6-4h.01M9 16h.01"
                  />
                </svg>
              </div>
              <div>
                <p
                  class="font-mono text-sm font-bold uppercase text-concrete-900"
                >
                  Audit Logs
                </p>
                <p class="text-xs text-concrete-600">View system activity</p>
              </div>
            </NuxtLink>
          </div>
        </div>

        <!-- Recent Activity -->
        <div class="card">
          <div class="flex items-center justify-between mb-4">
            <h3 class="font-mono text-lg font-bold uppercase">
              Recent Activity
            </h3>
            <NuxtLink to="/admin/audit-logs" class="nav-link text-xs">
              View All
            </NuxtLink>
          </div>

          <div v-if="recentLogs.length" class="space-y-3">
            <div
              v-for="log in recentLogs"
              :key="log.id"
              class="flex items-start gap-3 p-3 bg-concrete-100"
            >
              <div class="flex-1">
                <div class="flex items-center gap-2 mb-1">
                  <span
                    :class="getActionBadgeClass(log.action)"
                    class="text-xs"
                  >
                    {{ formatAction(log.action) }}
                  </span>
                </div>
                <p class="text-sm text-concrete-700">
                  <span class="font-medium">{{ log.adminUsername }}</span>
                  <template v-if="log.targetUsername">
                    <span class="text-concrete-500"> &rarr; </span>
                    <span class="font-medium">{{ log.targetUsername }}</span>
                  </template>
                </p>
                <p class="text-xs text-concrete-500 mt-1">
                  {{ new Date(log.timestamp).toLocaleString() }}
                </p>
              </div>
            </div>
          </div>

          <div v-else class="text-center py-8">
            <svg
              class="w-12 h-12 mx-auto text-concrete-400 mb-2"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"
              />
            </svg>
            <p class="text-sm text-concrete-600">No recent activity</p>
          </div>
        </div>
      </div>

      <!-- User Distribution -->
      <div class="card mt-8" v-if="stats?.usersByRole">
        <h3 class="font-mono text-lg font-bold uppercase mb-4">
          Users by Role
        </h3>

        <div class="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div class="p-4 bg-concrete-100 text-center">
            <p class="font-mono text-2xl font-bold">
              {{ stats.usersByRole?.Administrator || 0 }}
            </p>
            <p class="font-mono text-xs uppercase text-concrete-600 mt-1">
              Administrators
            </p>
          </div>
          <div class="p-4 bg-concrete-100 text-center">
            <p class="font-mono text-2xl font-bold">
              {{ stats.usersByRole?.Responsible || 0 }}
            </p>
            <p class="font-mono text-xs uppercase text-concrete-600 mt-1">
              Responsibles
            </p>
          </div>
          <div class="p-4 bg-concrete-100 text-center">
            <p class="font-mono text-2xl font-bold">
              {{ stats.usersByRole?.Collaborator || 0 }}
            </p>
            <p class="font-mono text-xs uppercase text-concrete-600 mt-1">
              Collaborators
            </p>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
