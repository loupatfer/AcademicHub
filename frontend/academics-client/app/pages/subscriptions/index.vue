<script setup>
import { useSubscriptionsService } from '~/services/subscriptions'
import { useToast } from '~/composables/useToast'

definePageMeta({
  middleware: 'auth'
})

const subscriptionsService = useSubscriptionsService()
const toast = useToast()

// State
const subscriptions = ref([])
const isLoading = ref(true)
const unsubscribingId = ref(null)

// Fetch subscriptions
const fetchSubscriptions = async () => {
  isLoading.value = true
  try {
    subscriptions.value = await subscriptionsService.getSubscriptions()
  } catch (error) {
    console.error('Failed to fetch subscriptions:', error)
    toast.error('Failed to load subscriptions')
  } finally {
    isLoading.value = false
  }
}

// Unsubscribe from tag
const unsubscribe = async (tag) => {
  unsubscribingId.value = tag.id
  try {
    await subscriptionsService.unsubscribe(tag.id)
    subscriptions.value = subscriptions.value.filter(s => s.id !== tag.id)
    toast.success(`Unsubscribed from "${tag.name}"`)
  } catch (error) {
    console.error('Failed to unsubscribe:', error)
    toast.error('Failed to unsubscribe')
  } finally {
    unsubscribingId.value = null
  }
}

// Initial fetch
onMounted(() => {
  fetchSubscriptions()
})
</script>

<template>
  <div class="container-brutal py-8">
    <LayoutPageHeader
      title="My Subscriptions"
      subtitle="Tags you're following for updates"
    >
      <template #actions>
        <NuxtLink to="/tags" class="btn-secondary no-underline">
          Browse Tags
        </NuxtLink>
      </template>
    </LayoutPageHeader>

    <!-- Loading -->
    <div v-if="isLoading" class="flex justify-center py-16">
      <UiSpinner size="lg" />
    </div>

    <!-- Subscriptions List -->
    <div v-else-if="subscriptions.length" class="max-w-2xl">
      <div class="space-y-4">
        <div
          v-for="tag in subscriptions"
          :key="tag.id"
          class="card flex items-center justify-between gap-4"
        >
          <div class="flex items-center gap-4">
            <div class="w-10 h-10 bg-rust-500 flex items-center justify-center">
              <svg class="w-5 h-5 text-concrete-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z" />
              </svg>
            </div>
            <div>
              <NuxtLink 
                :to="`/publications?tag=${tag.name}`"
                class="font-mono font-bold text-lg uppercase text-concrete-900 hover:text-rust-600 no-underline transition-colors"
              >
                {{ tag.name }}
              </NuxtLink>
            </div>
          </div>

          <div class="flex items-center gap-2">
            <NuxtLink
              :to="`/publications?tag=${tag.name}`"
              class="btn-ghost no-underline"
              title="View publications"
            >
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
              </svg>
            </NuxtLink>
            <button
              type="button"
              class="btn-danger"
              :disabled="unsubscribingId === tag.id"
              @click="unsubscribe(tag)"
            >
              <UiSpinner v-if="unsubscribingId === tag.id" size="sm" />
              <template v-else>Unsubscribe</template>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Empty State -->
    <div v-else class="empty-state py-16">
      <svg class="empty-state-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
      </svg>
      <p class="empty-state-title">No subscriptions yet</p>
      <p class="empty-state-text">Subscribe to tags to stay updated on new publications</p>
      <NuxtLink to="/tags" class="btn-primary no-underline mt-4">
        Browse Tags
      </NuxtLink>
    </div>
  </div>
</template>
