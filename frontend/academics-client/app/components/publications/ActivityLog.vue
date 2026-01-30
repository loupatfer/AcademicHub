<script setup>
import { usePublicationsService } from "~/services/publications";

const props = defineProps({
  publicationId: {
    type: [String, Number],
    required: true,
  },
});

const publicationsService = usePublicationsService();

// State
const logs = ref([]);
const isLoading = ref(true);
const isLoadingMore = ref(false);
const currentPage = ref(0);
const totalPages = ref(0);
const pageSize = 10;

// Action type to human-readable label and icon mapping
const actionConfig = {
  UPLOAD_PUBLICATION: {
    label: "Publication uploaded",
    icon: "upload",
    color: "text-amber-600",
  },
  DOWNLOAD_PUBLICATION: {
    label: "Downloaded",
    icon: "download",
    color: "text-concrete-600",
  },
  ALTER_TITLE: {
    label: "Title changed",
    icon: "edit",
    color: "text-concrete-700",
  },
  ALTER_VISIBILITY: {
    label: "Visibility changed",
    icon: "eye",
    color: "text-amber-600",
  },
  ALTER_CONFIDENTIAL: {
    label: "Confidentiality changed",
    icon: "lock",
    color: "text-concrete-800",
  },
  ALTER_COMMENT_ENABLE_STATUS: {
    label: "Comments toggled",
    icon: "comment",
    color: "text-concrete-600",
  },
  ADD_TAG: {
    label: "Tag added",
    icon: "tag",
    color: "text-amber-600",
  },
  REMOVE_TAG: {
    label: "Tag removed",
    icon: "tag",
    color: "text-concrete-500",
  },
  ADD_AUTHOR: {
    label: "Author added",
    icon: "user-plus",
    color: "text-amber-600",
  },
  REMOVE_AUTHOR: {
    label: "Author removed",
    icon: "user-minus",
    color: "text-concrete-500",
  },
  ADD_RATING: {
    label: "Rating added",
    icon: "star",
    color: "text-amber-500",
  },
  DELETE_RATING: {
    label: "Rating removed",
    icon: "star",
    color: "text-concrete-500",
  },
  ADD_COMMENT: {
    label: "Comment added",
    icon: "comment",
    color: "text-amber-600",
  },
  REMOVE_COMMENT: {
    label: "Comment deleted",
    icon: "comment",
    color: "text-concrete-500",
  },
  ALTER_COMMENT_VISIBILITY: {
    label: "Comment visibility changed",
    icon: "comment",
    color: "text-amber-600",
  },
  AI_SUMMARY_GENERATED: {
    label: "AI summary generated",
    icon: "sparkles",
    color: "text-amber-600",
  },
  AI_SUMMARY_EDITED: {
    label: "AI summary edited",
    icon: "sparkles",
    color: "text-amber-600",
  },
};

// Get config for action type
const getActionConfig = (action) => {
  return (
    actionConfig[action] || {
      label: action.replace(/_/g, " ").toLowerCase(),
      icon: "activity",
      color: "text-concrete-600",
    }
  );
};

// Format relative time
const formatRelativeTime = (timestamp) => {
  if (!timestamp) return "";

  const date = new Date(timestamp);
  const now = new Date();
  const diffMs = now - date;
  const diffSecs = Math.floor(diffMs / 1000);
  const diffMins = Math.floor(diffSecs / 60);
  const diffHours = Math.floor(diffMins / 60);
  const diffDays = Math.floor(diffHours / 24);

  if (diffSecs < 60) return "just now";
  if (diffMins < 60) return `${diffMins}m ago`;
  if (diffHours < 24) return `${diffHours}h ago`;
  if (diffDays < 7) return `${diffDays}d ago`;

  return date.toLocaleDateString("en-US", {
    month: "short",
    day: "numeric",
    year: date.getFullYear() !== now.getFullYear() ? "numeric" : undefined,
  });
};

// Fetch logs
const fetchLogs = async (page = 0, append = false) => {
  if (append) {
    isLoadingMore.value = true;
  } else {
    isLoading.value = true;
  }

  try {
    const response = await publicationsService.getPublicationHistory(
      props.publicationId,
      {
        page,
        size: pageSize,
      },
    );

    if (append) {
      logs.value = [...logs.value, ...response.data];
    } else {
      logs.value = response.data;
    }

    currentPage.value = response.page;
    totalPages.value = response.totalPages;
  } catch (error) {
    console.error("Failed to fetch activity logs:", error);
  } finally {
    isLoading.value = false;
    isLoadingMore.value = false;
  }
};

// Load more
const loadMore = () => {
  if (currentPage.value < totalPages.value - 1) {
    fetchLogs(currentPage.value + 1, true);
  }
};

// Check if there are more pages
const hasMore = computed(
  () => currentPage.value < totalPages.value - 1 && logs.value.length > 0,
);

// Refresh function exposed to parent
const refresh = () => {
  currentPage.value = 0;
  fetchLogs(0, false);
};

defineExpose({ refresh });

// Initial fetch
onMounted(() => {
  fetchLogs();
});
</script>

<template>
  <div class="activity-log">
    <!-- Loading state -->
    <div v-if="isLoading" class="flex justify-center py-4">
      <UiSpinner size="sm" />
    </div>

    <!-- Empty state -->
    <div
      v-else-if="logs.length === 0"
      class="text-center py-4 text-concrete-500 text-sm"
    >
      No activity recorded yet.
    </div>

    <!-- Activity list -->
    <div v-else class="space-y-3 max-h-80 overflow-y-auto pr-1">
      <div
        v-for="log in logs"
        :key="log.id"
        class="flex gap-3 p-2 bg-concrete-50 border border-concrete-200 text-sm"
      >
        <!-- Icon -->
        <div
          class="flex-shrink-0 w-8 h-8 flex items-center justify-center rounded-full bg-white border border-concrete-200"
          :class="getActionConfig(log.action).color"
        >
          <!-- Upload icon -->
          <svg
            v-if="getActionConfig(log.action).icon === 'upload'"
            class="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12"
            />
          </svg>
          <!-- Download icon -->
          <svg
            v-else-if="getActionConfig(log.action).icon === 'download'"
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
          <!-- Edit icon -->
          <svg
            v-else-if="getActionConfig(log.action).icon === 'edit'"
            class="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"
            />
          </svg>
          <!-- Eye icon -->
          <svg
            v-else-if="getActionConfig(log.action).icon === 'eye'"
            class="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
            />
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"
            />
          </svg>
          <!-- Lock icon -->
          <svg
            v-else-if="getActionConfig(log.action).icon === 'lock'"
            class="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"
            />
          </svg>
          <!-- Comment icon -->
          <svg
            v-else-if="getActionConfig(log.action).icon === 'comment'"
            class="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"
            />
          </svg>
          <!-- Tag icon -->
          <svg
            v-else-if="getActionConfig(log.action).icon === 'tag'"
            class="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z"
            />
          </svg>
          <!-- User plus icon -->
          <svg
            v-else-if="getActionConfig(log.action).icon === 'user-plus'"
            class="w-4 h-4"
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
          <!-- User minus icon -->
          <svg
            v-else-if="getActionConfig(log.action).icon === 'user-minus'"
            class="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M13 7a4 4 0 11-8 0 4 4 0 018 0zM9 14a6 6 0 00-6 6v1h12v-1a6 6 0 00-6-6zM21 12h-6"
            />
          </svg>
          <!-- Star icon -->
          <svg
            v-else-if="getActionConfig(log.action).icon === 'star'"
            class="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z"
            />
          </svg>
          <!-- Sparkles icon (AI) -->
          <svg
            v-else-if="getActionConfig(log.action).icon === 'sparkles'"
            class="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M5 3v4M3 5h4M6 17v4m-2-2h4m5-16l2.286 6.857L21 12l-5.714 2.143L13 21l-2.286-6.857L5 12l5.714-2.143L13 3z"
            />
          </svg>
          <!-- Default activity icon -->
          <svg
            v-else
            class="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M13 10V3L4 14h7v7l9-11h-7z"
            />
          </svg>
        </div>

        <!-- Content -->
        <div class="flex-1 min-w-0">
          <div class="flex items-start justify-between gap-2">
            <span class="font-medium text-concrete-900">
              {{ getActionConfig(log.action).label }}
            </span>
            <span class="text-xs text-concrete-500 whitespace-nowrap">
              {{ formatRelativeTime(log.timestamp) }}
            </span>
          </div>
          <div class="text-xs text-concrete-600 mt-0.5">
            by <span class="font-mono">{{ log.username }}</span>
          </div>
          <div
            v-if="log.details"
            class="text-xs text-concrete-500 mt-1 line-clamp-2"
            :title="log.details"
          >
            {{ log.details }}
          </div>
        </div>
      </div>

      <!-- Load more button -->
      <button
        v-if="hasMore"
        type="button"
        class="w-full py-2 text-sm font-mono uppercase text-concrete-600 hover:text-concrete-900 hover:bg-concrete-100 border border-dashed border-concrete-300 transition-colors"
        :disabled="isLoadingMore"
        @click="loadMore"
      >
        <span v-if="isLoadingMore">Loading...</span>
        <span v-else>Load more</span>
      </button>
    </div>
  </div>
</template>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
