<script setup>
import { useAuthStore } from "~/stores/auth-store";
import { useUsersService } from "~/services/users";
import { usePagination } from "~/composables/usePagination";
import { useToast } from "~/composables/useToast";

definePageMeta({
  middleware: "auth",
});

const router = useRouter();
const authStore = useAuthStore();
const usersService = useUsersService();
const toast = useToast();

// Pagination
const pagination = usePagination({ initialPageSize: 20 });

// State
const activities = ref([]);
const stats = ref(null);
const isLoading = ref(true);
const isLoadingStats = ref(true);
const selectedType = ref("");

// Activity type options for filter
const activityTypes = [
  { value: "", label: "ALL" },
  { value: "UPLOAD", label: "UPLOADS" },
  { value: "COMMENT", label: "COMMENTS" },
  { value: "RATING", label: "RATINGS" },
  { value: "ACTION", label: "ACTIONS" },
];

// Get activity type styling (brutalist - monochrome with subtle differentiation)
const getActivityStyle = (type) => {
  const styles = {
    UPLOAD: { border: "border-l-concrete-900", label: "UPLOADED" },
    COMMENT: { border: "border-l-concrete-600", label: "COMMENTED" },
    RATING: { border: "border-l-rust-500", label: "RATED" },
    ACTION: { border: "border-l-concrete-400", label: "ACTION" },
  };
  return styles[type] || styles.ACTION;
};

// Format timestamp
const formatDate = (timestamp) => {
  if (!timestamp) return "";
  const date = new Date(timestamp);
  const now = new Date();
  const diff = now - date;

  // Less than 1 minute
  if (diff < 60000) return "JUST NOW";

  // Less than 1 hour
  if (diff < 3600000) {
    const minutes = Math.floor(diff / 60000);
    return `${minutes}M AGO`;
  }

  // Less than 24 hours
  if (diff < 86400000) {
    const hours = Math.floor(diff / 3600000);
    return `${hours}H AGO`;
  }

  // Less than 7 days
  if (diff < 604800000) {
    const days = Math.floor(diff / 86400000);
    return `${days}D AGO`;
  }

  // Otherwise, show compact date
  return date
    .toLocaleDateString("en-US", {
      year: "2-digit",
      month: "short",
      day: "numeric",
    })
    .toUpperCase();
};

// Fetch activity stats
const fetchStats = async () => {
  isLoadingStats.value = true;
  try {
    stats.value = await usersService.getUserActivityStats(authStore.username);
  } catch (error) {
    console.error("Failed to fetch activity stats:", error);
  } finally {
    isLoadingStats.value = false;
  }
};

// Fetch activities
const fetchActivities = async () => {
  isLoading.value = true;
  try {
    const params = {
      ...pagination.getParams(),
      type: selectedType.value || undefined,
    };

    const response = await usersService.getUserActivity(
      authStore.username,
      params,
    );
    activities.value = response.data || [];
    pagination.updateFromResponse(response);
  } catch (error) {
    console.error("Failed to fetch activities:", error);
    toast.error("Failed to load activity history");
  } finally {
    isLoading.value = false;
  }
};

// Handle type filter change
const handleTypeChange = () => {
  pagination.reset();
  fetchActivities();
};

// Navigate to publication
const goToPublication = (publicationId) => {
  if (publicationId) {
    router.push(`/publications/${publicationId}`);
  }
};

// Watch for page changes
watch(
  () => pagination.currentPage.value,
  () => {
    fetchActivities();
  },
);

// Initialize
onMounted(() => {
  fetchStats();
  fetchActivities();
});
</script>

<template>
  <div class="container-brutal py-8">
    <LayoutPageHeader
      title="Activity Log"
      subtitle="Your actions on the platform"
    >
      <template #actions>
        <NuxtLink to="/profile" class="btn-secondary no-underline">
          ← BACK
        </NuxtLink>
      </template>
    </LayoutPageHeader>

    <!-- Stats Row -->
    <div class="border-2 border-concrete-300 bg-concrete-50 mb-8">
      <div class="grid grid-cols-5 divide-x-2 divide-concrete-300">
        <div class="p-4 text-center">
          <p class="font-mono text-3xl font-bold text-concrete-900">
            {{ isLoadingStats ? "—" : stats?.TOTAL || 0 }}
          </p>
          <p class="font-mono text-xs uppercase text-concrete-500 mt-1">
            TOTAL
          </p>
        </div>
        <div class="p-4 text-center">
          <p class="font-mono text-3xl font-bold text-concrete-900">
            {{ isLoadingStats ? "—" : stats?.UPLOAD || 0 }}
          </p>
          <p class="font-mono text-xs uppercase text-concrete-500 mt-1">
            UPLOADS
          </p>
        </div>
        <div class="p-4 text-center">
          <p class="font-mono text-3xl font-bold text-concrete-600">
            {{ isLoadingStats ? "—" : stats?.COMMENT || 0 }}
          </p>
          <p class="font-mono text-xs uppercase text-concrete-500 mt-1">
            COMMENTS
          </p>
        </div>
        <div class="p-4 text-center">
          <p class="font-mono text-3xl font-bold text-rust-500">
            {{ isLoadingStats ? "—" : stats?.RATING || 0 }}
          </p>
          <p class="font-mono text-xs uppercase text-concrete-500 mt-1">
            RATINGS
          </p>
        </div>
        <div class="p-4 text-center">
          <p class="font-mono text-3xl font-bold text-concrete-400">
            {{ isLoadingStats ? "—" : stats?.ACTION || 0 }}
          </p>
          <p class="font-mono text-xs uppercase text-concrete-500 mt-1">
            ACTIONS
          </p>
        </div>
      </div>
    </div>

    <!-- Filter Bar -->
    <div
      class="flex items-center justify-between mb-6 pb-4 border-b-2 border-concrete-300"
    >
      <div class="flex items-center gap-2">
        <span class="font-mono text-xs uppercase text-concrete-500"
          >FILTER:</span
        >
        <div class="flex gap-1">
          <button
            v-for="type in activityTypes"
            :key="type.value"
            class="px-3 py-1 font-mono text-xs uppercase border-2 transition-colors"
            :class="
              selectedType === type.value
                ? 'bg-concrete-900 text-concrete-50 border-concrete-900'
                : 'bg-concrete-50 text-concrete-700 border-concrete-300 hover:border-concrete-900'
            "
            @click="
              selectedType = type.value;
              handleTypeChange();
            "
          >
            {{ type.label }}
          </button>
        </div>
      </div>

      <p class="font-mono text-xs text-concrete-500">
        {{ pagination.pageInfo.value.start }}–{{
          pagination.pageInfo.value.end
        }}
        OF {{ pagination.totalItems.value }}
      </p>
    </div>

    <!-- Loading -->
    <div v-if="isLoading" class="flex justify-center py-16">
      <UiSpinner size="lg" />
    </div>

    <!-- Activity List -->
    <template v-else-if="activities.length">
      <div class="space-y-0">
        <div
          v-for="(activity, index) in activities"
          :key="index"
          class="border-2 border-t-0 first:border-t-2 border-concrete-300 bg-concrete-50 border-l-4 hover:bg-concrete-100 transition-colors cursor-pointer"
          :class="getActivityStyle(activity.type).border"
          @click="goToPublication(activity.publicationId)"
        >
          <div class="p-4 flex items-start justify-between gap-4">
            <!-- Main Content -->
            <div class="flex-1 min-w-0">
              <!-- Type Label & Time -->
              <div class="flex items-center gap-3 mb-2">
                <span
                  class="font-mono text-xs font-bold uppercase text-concrete-500"
                >
                  {{ getActivityStyle(activity.type).label }}
                </span>
                <span class="font-mono text-xs text-concrete-400">
                  {{ formatDate(activity.timestamp) }}
                </span>
              </div>

              <!-- Description -->
              <p class="font-mono text-sm font-medium text-concrete-900">
                {{ activity.description }}
              </p>

              <!-- Publication Title -->
              <p
                v-if="activity.publicationTitle"
                class="text-sm text-concrete-600 mt-1 truncate"
              >
                → {{ activity.publicationTitle }}
              </p>

              <!-- Extra Details -->
              <div class="mt-2">
                <!-- Comment text preview -->
                <p
                  v-if="activity.type === 'COMMENT' && activity.commentText"
                  class="text-sm text-concrete-500 italic line-clamp-1"
                >
                  "{{ activity.commentText }}"
                </p>

                <!-- Rating value - brutalist stars -->
                <div
                  v-if="activity.type === 'RATING' && activity.ratingValue"
                  class="flex items-center gap-1"
                >
                  <template v-for="i in 5" :key="i">
                    <span
                      class="font-mono text-sm"
                      :class="
                        i <= activity.ratingValue
                          ? 'text-rust-500'
                          : 'text-concrete-300'
                      "
                    >
                      ★
                    </span>
                  </template>
                  <span class="font-mono text-xs text-concrete-500 ml-2"
                    >{{ activity.ratingValue }}/5</span
                  >
                </div>

                <!-- Action details -->
                <p
                  v-if="activity.type === 'ACTION' && activity.actionDetails"
                  class="font-mono text-xs text-concrete-400 mt-1"
                >
                  {{ activity.actionDetails }}
                </p>
              </div>
            </div>

            <!-- Arrow indicator -->
            <div v-if="activity.publicationId" class="text-concrete-400 pt-1">
              →
            </div>
          </div>
        </div>
      </div>

      <!-- Pagination -->
      <div class="mt-8 flex justify-center">
        <UiPagination
          :current-page="pagination.currentPage.value"
          :total-pages="pagination.totalPages.value"
          @update:current-page="pagination.setPage"
        />
      </div>
    </template>

    <!-- Empty State -->
    <div
      v-else
      class="border-2 border-concrete-300 bg-concrete-50 py-16 text-center"
    >
      <p class="font-mono text-lg font-bold uppercase text-concrete-600 mb-2">
        NO ACTIVITY
      </p>
      <p class="text-concrete-500 mb-6">
        {{
          selectedType
            ? `No ${selectedType.toLowerCase()} activity found`
            : "Start exploring to see your activity here"
        }}
      </p>
      <NuxtLink to="/publications" class="btn-primary no-underline">
        BROWSE PUBLICATIONS
      </NuxtLink>
    </div>
  </div>
</template>

<style scoped>
.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
