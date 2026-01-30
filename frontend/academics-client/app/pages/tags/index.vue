<script setup>
import { useTagsService } from '~/services/tags'
import { useSubscriptionsService } from '~/services/subscriptions'
import { useAuth } from '~/composables/useAuth'
import { useToast } from '~/composables/useToast'

const tagsService = useTagsService()
const subscriptionsService = useSubscriptionsService()
const toast = useToast()
const { isAuthenticated } = useAuth()

// State
const tags = ref([])
const subscriptions = ref([])
const searchQuery = ref('')
const isLoading = ref(true)
const subscribingId = ref(null)

// Filtered tags
const filteredTags = computed(() => {
  if (!searchQuery.value) return tags.value
  const query = searchQuery.value.toLowerCase()
  return tags.value.filter(tag => tag.name.toLowerCase().includes(query))
})

// Check if subscribed to a tag
const isSubscribed = (tagId) => {
  return subscriptions.value.some(s => s.id === tagId)
}

// Fetch tags
const fetchTags = async () => {
  isLoading.value = true
  try {
    tags.value = await tagsService.getTags()
  } catch (error) {
    console.error('Failed to fetch tags:', error)
    toast.error('Failed to load tags')
  } finally {
    isLoading.value = false
  }
}

// Fetch subscriptions
const fetchSubscriptions = async () => {
  if (!isAuthenticated.value) return
  try {
    subscriptions.value = await subscriptionsService.getSubscriptions()
  } catch (error) {
    console.error('Failed to fetch subscriptions:', error)
  }
}

// Toggle subscription
const toggleSubscription = async (tag) => {
  if (!isAuthenticated.value) {
    toast.warning('Please sign in to subscribe to tags')
    return
  }

  subscribingId.value = tag.id
  try {
    if (isSubscribed(tag.id)) {
      await subscriptionsService.unsubscribe(tag.id)
      subscriptions.value = subscriptions.value.filter(s => s.id !== tag.id)
      toast.success(`Unsubscribed from "${tag.name}"`)
    } else {
      await subscriptionsService.subscribe(tag.id)
      subscriptions.value.push(tag)
      toast.success(`Subscribed to "${tag.name}"`)
    }
  } catch (error) {
    console.error('Failed to toggle subscription:', error)
    toast.error('Failed to update subscription')
  } finally {
    subscribingId.value = null
  }
}

// Initial fetch
onMounted(() => {
  fetchTags()
  fetchSubscriptions()
})
</script>

<template>
  <div class="container-brutal py-8">
    <LayoutPageHeader
      title="Tags"
      subtitle="Browse and subscribe to topics that interest you"
    />

    <!-- Search -->
    <div class="max-w-md mb-8">
      <UiInput
        v-model="searchQuery"
        type="text"
        placeholder="Search tags..."
      />
    </div>

    <!-- Loading -->
    <div v-if="isLoading" class="flex justify-center py-16">
      <UiSpinner size="lg" />
    </div>

    <!-- Tags Grid -->
    <div v-else-if="filteredTags.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
      <div
        v-for="tag in filteredTags"
        :key="tag.id"
        class="card flex items-center justify-between gap-4 hover:shadow-brutal transition-shadow"
      >
        <div class="flex-1 min-w-0">
          <NuxtLink 
            :to="`/publications?tag=${tag.name}`"
            class="font-mono font-bold text-lg uppercase text-concrete-900 hover:text-rust-600 no-underline transition-colors"
          >
            {{ tag.name }}
          </NuxtLink>
        </div>

        <!-- Subscribe Button -->
        <button
          v-if="isAuthenticated"
          type="button"
          :disabled="subscribingId === tag.id"
          :class="[
            'flex-shrink-0 p-2 border-2 transition-colors',
            isSubscribed(tag.id)
              ? 'bg-rust-500 border-rust-500 text-concrete-50 hover:bg-rust-600'
              : 'border-concrete-400 text-concrete-600 hover:border-concrete-600 hover:text-concrete-900'
          ]"
          :title="isSubscribed(tag.id) ? 'Unsubscribe' : 'Subscribe'"
          @click="toggleSubscription(tag)"
        >
          <UiSpinner v-if="subscribingId === tag.id" size="sm" />
          <svg v-else-if="isSubscribed(tag.id)" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
          </svg>
          <svg v-else class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
          </svg>
        </button>

        <!-- View Link for non-authenticated -->
        <NuxtLink
          v-else
          :to="`/publications?tag=${tag.name}`"
          class="flex-shrink-0 p-2 border-2 border-concrete-400 text-concrete-600 hover:border-concrete-600 hover:text-concrete-900 transition-colors no-underline"
          title="View publications"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
          </svg>
        </NuxtLink>
      </div>
    </div>

    <!-- Empty State -->
    <div v-else class="empty-state py-16">
      <svg class="empty-state-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z" />
      </svg>
      <p class="empty-state-title">
        <template v-if="searchQuery">No tags found</template>
        <template v-else>No tags yet</template>
      </p>
      <p class="empty-state-text">
        <template v-if="searchQuery">Try a different search term</template>
        <template v-else>Tags will appear here once created by administrators</template>
      </p>
    </div>

    <!-- Login Prompt -->
    <div v-if="!isAuthenticated && tags.length" class="mt-8 p-6 bg-concrete-200 border-2 border-concrete-300 text-center">
      <p class="text-concrete-600 mb-4">Sign in to subscribe to tags and get notified about new publications</p>
      <NuxtLink to="/auth/login" class="btn-primary no-underline">
        Sign In
      </NuxtLink>
    </div>
  </div>
</template>
