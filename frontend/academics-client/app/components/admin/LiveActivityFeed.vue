<script setup>
const props = defineProps({
  activities: {
    type: Array,
    default: () => [],
  },
  loading: {
    type: Boolean,
    default: false,
  },
  maxItems: {
    type: Number,
    default: 10,
  },
})

const emit = defineEmits(['refresh'])

// Format timestamp to relative time
function formatRelativeTime(timestamp) {
  if (!timestamp) return ''
  
  const date = new Date(timestamp)
  const now = new Date()
  const diffMs = now - date
  const diffSec = Math.floor(diffMs / 1000)
  const diffMin = Math.floor(diffSec / 60)
  const diffHour = Math.floor(diffMin / 60)
  const diffDay = Math.floor(diffHour / 24)
  
  if (diffSec < 60) return 'just now'
  if (diffMin < 60) return `${diffMin}m ago`
  if (diffHour < 24) return `${diffHour}h ago`
  if (diffDay < 7) return `${diffDay}d ago`
  
  return date.toLocaleDateString()
}

// Get icon for activity type
function getActivityIcon(activity) {
  const action = activity.action?.toUpperCase() || ''
  
  // Publication actions
  if (action.includes('UPLOAD')) return 'M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12'
  if (action.includes('DOWNLOAD')) return 'M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4'
  if (action.includes('RATING') || action.includes('RATE')) return 'M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z'
  if (action.includes('COMMENT')) return 'M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z'
  if (action.includes('TAG')) return 'M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z'
  if (action.includes('VISIBILITY')) return 'M15 12a3 3 0 11-6 0 3 3 0 016 0z M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z'
  if (action.includes('AUTHOR')) return 'M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z'
  if (action.includes('AI') || action.includes('SUMMARY')) return 'M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17h14a2 2 0 002-2V5a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z'
  if (action.includes('TITLE')) return 'M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z'
  
  // Admin actions
  if (action.includes('USER_CREATED')) return 'M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z'
  if (action.includes('USER_ACTIVATED')) return 'M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z'
  if (action.includes('USER_DEACTIVATED')) return 'M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636'
  if (action.includes('USER_DELETED')) return 'M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16'
  if (action.includes('ROLE')) return 'M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z M15 12a3 3 0 11-6 0 3 3 0 016 0z'
  
  // Default icon
  return 'M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z'
}

// Get color for activity source
function getActivityColor(activity) {
  if (activity.source === 'ADMIN') return 'text-purple-600 bg-purple-50'
  return 'text-rust-600 bg-rust-50'
}

// Format activity description
function formatActivityDescription(activity) {
  const action = activity.action?.toUpperCase() || ''
  const username = activity.username || 'Unknown'
  const target = activity.targetUsername || activity.publicationTitle || ''
  
  // Publication actions
  if (action.includes('UPLOAD')) return `${username} uploaded "${target || 'a publication'}"`
  if (action.includes('DOWNLOAD')) return `${username} downloaded "${target || 'a publication'}"`
  if (action.includes('ADD_RATING') || action === 'RATING') return `${username} rated "${target || 'a publication'}"`
  if (action.includes('COMMENT')) return `${username} commented on "${target || 'a publication'}"`
  if (action.includes('ADD_TAG')) return `${username} added a tag`
  if (action.includes('REMOVE_TAG')) return `${username} removed a tag`
  if (action.includes('ADD_AUTHOR')) return `${username} added an author`
  if (action.includes('REMOVE_AUTHOR')) return `${username} removed an author`
  if (action.includes('VISIBILITY')) return `${username} changed visibility`
  if (action.includes('AI_SUMMARY')) return `${username} generated AI summary`
  if (action.includes('TITLE')) return `${username} changed title`
  
  // Admin actions
  if (action.includes('USER_CREATED')) return `${username} created user "${target}"`
  if (action.includes('USER_ACTIVATED')) return `${username} activated "${target}"`
  if (action.includes('USER_DEACTIVATED')) return `${username} deactivated "${target}"`
  if (action.includes('USER_DELETED')) return `${username} deleted "${target}"`
  if (action.includes('ROLE')) return `${username} changed role for "${target}"`
  
  // Fallback
  return `${username}: ${action.replace(/_/g, ' ').toLowerCase()}`
}

const displayedActivities = computed(() => {
  return props.activities.slice(0, props.maxItems)
})
</script>

<template>
  <div class="card border-2 border-concrete-300">
    <!-- Header -->
    <div class="flex items-center justify-between p-4 border-b-2 border-concrete-200 bg-concrete-100">
      <div class="flex items-center gap-2">
        <svg class="w-5 h-5 text-rust-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                d="M13 10V3L4 14h7v7l9-11h-7z" />
        </svg>
        <h3 class="font-mono font-bold text-sm uppercase tracking-wide text-concrete-700">
          Live Activity
        </h3>
      </div>
      
      <button
        type="button"
        class="p-1.5 text-concrete-500 hover:text-rust-600 hover:bg-concrete-200 transition-colors"
        :disabled="loading"
        @click="emit('refresh')"
      >
        <svg 
          class="w-4 h-4" 
          :class="{ 'animate-spin': loading }"
          fill="none" 
          stroke="currentColor" 
          viewBox="0 0 24 24"
        >
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
        </svg>
      </button>
    </div>

    <!-- Activity list -->
    <div class="divide-y divide-concrete-200 max-h-96 overflow-y-auto">
      <!-- Loading state -->
      <div v-if="loading && activities.length === 0" class="p-4 space-y-3">
        <div v-for="i in 5" :key="i" class="animate-pulse flex items-start gap-3">
          <div class="w-8 h-8 rounded bg-concrete-200"></div>
          <div class="flex-1">
            <div class="h-4 bg-concrete-200 rounded w-3/4 mb-2"></div>
            <div class="h-3 bg-concrete-200 rounded w-1/4"></div>
          </div>
        </div>
      </div>

      <!-- Empty state -->
      <div v-else-if="activities.length === 0" class="p-8 text-center">
        <svg class="w-12 h-12 text-concrete-300 mx-auto mb-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4" />
        </svg>
        <p class="text-concrete-500 font-mono text-sm">No recent activity</p>
      </div>

      <!-- Activity items -->
      <div
        v-for="activity in displayedActivities"
        :key="activity.id"
        class="p-3 hover:bg-concrete-50 transition-colors"
      >
        <div class="flex items-start gap-3">
          <!-- Icon -->
          <div 
            class="w-8 h-8 flex items-center justify-center rounded flex-shrink-0"
            :class="getActivityColor(activity)"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="getActivityIcon(activity)" />
            </svg>
          </div>

          <!-- Content -->
          <div class="flex-1 min-w-0">
            <p class="text-sm text-concrete-700 truncate">
              {{ formatActivityDescription(activity) }}
            </p>
            <p class="text-xs text-concrete-400 font-mono mt-0.5">
              {{ formatRelativeTime(activity.timestamp) }}
            </p>
          </div>
        </div>
      </div>
    </div>

    <!-- Footer -->
    <div v-if="activities.length > maxItems" class="p-3 border-t-2 border-concrete-200 bg-concrete-50">
      <p class="text-xs text-concrete-500 font-mono text-center">
        Showing {{ maxItems }} of {{ activities.length }} activities
      </p>
    </div>
  </div>
</template>
