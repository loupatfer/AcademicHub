<script setup>
import { useAdminService } from "~/services/admin";
import { usePagination } from "~/composables/usePagination";
import { useToast } from "~/composables/useToast";

definePageMeta({
  layout: "admin",
  middleware: "admin",
});

const adminService = useAdminService();
const toast = useToast();

// Pagination
const pagination = usePagination({ initialPageSize: 20 });

// State
const logs = ref([]);
const isLoading = ref(true);

// Filters
const filters = reactive({
  admin: "",
  target: "",
  action: "",
});

// Action options - must match backend action names
const actionOptions = [
  { value: "", label: "All Actions" },
  { value: "USER_CREATED", label: "User Created" },
  { value: "USER_UPDATED", label: "User Updated" },
  { value: "USER_DELETED", label: "User Deleted" },
  { value: "USER_ACTIVATED", label: "User Activated" },
  { value: "USER_DEACTIVATED", label: "User Deactivated" },
  { value: "USER_ROLE_CHANGED", label: "User Role Changed" },
  { value: "TAG_CREATED", label: "Tag Created" },
  { value: "TAG_DELETED", label: "Tag Deleted" },
];

// Fetch logs
const fetchLogs = async () => {
  isLoading.value = true;
  try {
    const params = {
      ...pagination.getParams(),
    };

    if (filters.admin) params.admin = filters.admin;
    if (filters.target) params.target = filters.target;
    if (filters.action) params.action = filters.action;

    const response = await adminService.getAuditLogs(params);
    logs.value = response.data || response || [];

    if (response.totalPages !== undefined) {
      pagination.updateFromResponse(response);
    }
  } catch (error) {
    console.error("Failed to fetch audit logs:", error);
    toast.error("Failed to load audit logs");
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
  if (action.includes("UPDATE")) return "badge-warning";
  return "badge-default";
};

// Get action icon
const getActionIcon = (action) => {
  if (action.includes("CREATE")) return "M12 4v16m8-8H4";
  if (action.includes("UPDATE"))
    return "M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z";
  if (action.includes("DELETE"))
    return "M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16";
  if (action.includes("ACTIVATE"))
    return "M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z";
  if (action.includes("DEACTIVATE"))
    return "M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636";
  return "M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z";
};

// Clear filters
const clearFilters = () => {
  filters.admin = "";
  filters.target = "";
  filters.action = "";
};

// Check if filters are active
const hasActiveFilters = computed(() => {
  return filters.admin || filters.target || filters.action;
});

// Watch for filter changes
watch(
  [() => filters.admin, () => filters.target, () => filters.action],
  () => {
    pagination.reset();
    fetchLogs();
  },
  { deep: true },
);

// Watch for page changes
watch(
  () => pagination.currentPage.value,
  () => {
    fetchLogs();
  },
);

// Initialize
onMounted(() => {
  fetchLogs();
});
</script>

<template>
  <div>
    <LayoutPageHeader
      title="Audit Logs"
      subtitle="View system activity and administrative actions"
    />

    <!-- Filters -->
    <div class="card mb-6">
      <div
        class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 items-end"
      >
        <div class="form-group mb-0">
          <label class="form-label">Admin</label>
          <UiInput
            v-model="filters.admin"
            type="text"
            placeholder="Filter by admin..."
          />
        </div>

        <div class="form-group mb-0">
          <label class="form-label">Target User</label>
          <UiInput
            v-model="filters.target"
            type="text"
            placeholder="Filter by target..."
          />
        </div>

        <div class="form-group mb-0">
          <label class="form-label">Action</label>
          <UiSelect
            v-model="filters.action"
            :options="actionOptions"
            placeholder="Filter by action"
          />
        </div>

        <div class="form-group mb-0">
          <UiButton
            v-if="hasActiveFilters"
            variant="secondary"
            size="sm"
            class="w-full"
            @click="clearFilters"
          >
            Clear Filters
          </UiButton>
        </div>
      </div>
    </div>

    <!-- Loading -->
    <div v-if="isLoading" class="flex justify-center py-16">
      <UiSpinner size="lg" />
    </div>

    <!-- Logs List -->
    <template v-else-if="logs.length">
      <div class="space-y-3">
        <div
          v-for="log in logs"
          :key="log.id"
          class="card hover:bg-concrete-100 transition-colors"
        >
          <div class="flex items-start gap-4">
            <!-- Icon -->
            <div
              class="w-10 h-10 bg-concrete-200 flex items-center justify-center flex-shrink-0"
            >
              <svg
                class="w-5 h-5 text-concrete-600"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  :d="getActionIcon(log.action)"
                />
              </svg>
            </div>

            <!-- Content -->
            <div class="flex-1 min-w-0">
              <div class="flex flex-wrap items-center gap-2 mb-1">
                <span :class="getActionBadgeClass(log.action)">
                  {{ formatAction(log.action) }}
                </span>
              </div>

              <p class="text-sm text-concrete-700">
                <span class="font-medium">{{ log.adminUsername }}</span>
                <template v-if="log.targetUsername">
                  <span class="text-concrete-500"> performed action on </span>
                  <span class="font-medium">{{ log.targetUsername }}</span>
                </template>
              </p>

              <p v-if="log.details" class="text-xs text-concrete-600 mt-1">
                {{ log.details }}
              </p>

              <p class="text-xs text-concrete-500 mt-2">
                {{ new Date(log.timestamp).toLocaleString() }}
              </p>
            </div>

            <!-- Timestamp badge -->
            <div class="flex-shrink-0 text-right hidden sm:block">
              <p class="font-mono text-xs text-concrete-500">
                {{ new Date(log.timestamp).toLocaleDateString() }}
              </p>
              <p class="font-mono text-xs text-concrete-400">
                {{ new Date(log.timestamp).toLocaleTimeString() }}
              </p>
            </div>
          </div>
        </div>
      </div>

      <!-- Pagination -->
      <div
        v-if="pagination.totalPages.value > 1"
        class="mt-8 flex justify-center"
      >
        <UiPagination
          :current-page="pagination.currentPage.value"
          :total-pages="pagination.totalPages.value"
          @update:current-page="pagination.setPage"
        />
      </div>
    </template>

    <!-- Empty State -->
    <div v-else class="empty-state py-16">
      <svg
        class="empty-state-icon"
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
      <p class="empty-state-title">No audit logs found</p>
      <p class="empty-state-text">
        <template v-if="hasActiveFilters">
          Try adjusting your filters
        </template>
        <template v-else>
          No administrative actions have been recorded yet
        </template>
      </p>
    </div>
  </div>
</template>
