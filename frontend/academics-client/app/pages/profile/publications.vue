<script setup>
import { useAuthStore } from '~/stores/auth-store'
import { usePublicationsService } from '~/services/publications'
import { usePagination } from '~/composables/usePagination'
import { useToast } from '~/composables/useToast'

definePageMeta({
  middleware: 'auth'
})

const router = useRouter()
const authStore = useAuthStore()
const publicationsService = usePublicationsService()
const toast = useToast()

// Pagination
const pagination = usePagination({ initialPageSize: 10 })

// State
const publications = ref([])
const isLoading = ref(true)

// Stats
const stats = computed(() => {
  const total = pagination.totalItems.value
  const visible = publications.value.filter(p => p.visible !== false).length
  const hidden = publications.value.filter(p => p.visible === false).length
  return { total, visible, hidden }
})

// Fetch user's publications
const fetchPublications = async () => {
  isLoading.value = true
  try {
    const params = {
      ...pagination.getParams(),
      mine: true
    }
    
    const response = await publicationsService.getPublications(params)
    publications.value = response.data || []
    pagination.updateFromResponse(response)
  } catch (error) {
    console.error('Failed to fetch publications:', error)
    toast.error('Failed to load your publications')
  } finally {
    isLoading.value = false
  }
}

// View publication
const viewPublication = (pub) => {
  router.push(`/publications/${pub.id}`)
}

// Download publication
const downloadPublication = async (pub) => {
  try {
    await publicationsService.downloadPublication(pub.id, pub.filename)
    toast.success('Download started')
  } catch (error) {
    console.error('Failed to download:', error)
    toast.error('Failed to download publication')
  }
}

// Toggle visibility
const toggleVisibility = async (pub) => {
  try {
    await publicationsService.setVisibility(pub.id, !pub.visible)
    pub.visible = !pub.visible
    toast.success(`Publication ${pub.visible ? 'visible' : 'hidden'}`)
  } catch (error) {
    console.error('Failed to toggle visibility:', error)
    toast.error('Failed to update visibility')
  }
}

// Watch for page changes
watch(() => pagination.currentPage.value, () => {
  fetchPublications()
})

// Initialize
onMounted(() => {
  fetchPublications()
})
</script>

<template>
  <div class="container-brutal py-8">
    <LayoutPageHeader
      title="My Publications"
      subtitle="Manage your uploaded publications"
    >
      <template #actions>
        <NuxtLink to="/publications/upload" class="btn-primary no-underline">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
          </svg>
          Upload New
        </NuxtLink>
      </template>
    </LayoutPageHeader>

    <!-- Stats -->
    <div class="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-8">
      <div class="card text-center">
        <p class="font-mono text-3xl font-bold text-concrete-900">{{ stats.total }}</p>
        <p class="font-mono text-xs uppercase text-concrete-600 mt-1">Total Publications</p>
      </div>
      <div class="card text-center">
        <p class="font-mono text-3xl font-bold text-success">{{ stats.visible }}</p>
        <p class="font-mono text-xs uppercase text-concrete-600 mt-1">Visible</p>
      </div>
      <div class="card text-center">
        <p class="font-mono text-3xl font-bold text-concrete-500">{{ stats.hidden }}</p>
        <p class="font-mono text-xs uppercase text-concrete-600 mt-1">Hidden</p>
      </div>
    </div>

    <!-- Loading -->
    <div v-if="isLoading" class="flex justify-center py-16">
      <UiSpinner size="lg" />
    </div>

    <!-- Publications List -->
    <template v-else-if="publications.length">
      <div class="space-y-4">
        <div
          v-for="pub in publications"
          :key="pub.id"
          class="card hover:bg-concrete-100 transition-colors"
        >
          <div class="flex items-start gap-4">
            <!-- File Icon -->
            <div class="w-12 h-12 bg-concrete-200 flex items-center justify-center flex-shrink-0">
              <svg class="w-6 h-6 text-concrete-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
              </svg>
            </div>

            <!-- Content -->
            <div class="flex-1 min-w-0">
              <div class="flex items-start justify-between gap-4">
                <div>
                  <h3 
                    class="font-mono text-sm font-bold uppercase cursor-pointer hover:text-rust-600 transition-colors"
                    @click="viewPublication(pub)"
                  >
                    {{ pub.title }}
                  </h3>
                  
                  <div class="flex items-center gap-4 mt-2 text-xs text-concrete-600">
                    <span v-if="pub.createdAt">
                      {{ new Date(pub.createdAt).toLocaleDateString() }}
                    </span>
                    <span v-if="pub.averageRating" class="flex items-center gap-1">
                      <svg class="w-4 h-4 text-rust-500" fill="currentColor" viewBox="0 0 20 20">
                        <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
                      </svg>
                      {{ pub.averageRating.toFixed(1) }}
                    </span>
                    <span v-if="pub.downloadCount !== undefined">
                      {{ pub.downloadCount }} downloads
                    </span>
                  </div>

                  <!-- Tags -->
                  <div v-if="pub.tags?.length" class="flex flex-wrap gap-1 mt-2">
                    <span 
                      v-for="tag in pub.tags.slice(0, 5)" 
                      :key="tag.id || tag.name"
                      class="tag text-xs"
                    >
                      {{ tag.name }}
                    </span>
                    <span v-if="pub.tags.length > 5" class="tag text-xs">
                      +{{ pub.tags.length - 5 }}
                    </span>
                  </div>
                </div>

                <!-- Status Badge -->
                <span :class="pub.visible !== false ? 'badge-success' : 'badge-default'">
                  {{ pub.visible !== false ? 'Visible' : 'Hidden' }}
                </span>
              </div>
            </div>

            <!-- Actions -->
            <div class="flex items-center gap-2 flex-shrink-0">
              <button
                type="button"
                class="btn-ghost btn-sm"
                title="Toggle visibility"
                @click="toggleVisibility(pub)"
              >
                <svg v-if="pub.visible !== false" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                </svg>
                <svg v-else class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21" />
                </svg>
              </button>
              
              <button
                type="button"
                class="btn-ghost btn-sm"
                title="Download"
                @click="downloadPublication(pub)"
              >
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
                </svg>
              </button>

              <button
                type="button"
                class="btn-ghost btn-sm"
                title="View details"
                @click="viewPublication(pub)"
              >
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                </svg>
              </button>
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
    <div v-else class="empty-state py-16">
      <svg class="empty-state-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
      </svg>
      <p class="empty-state-title">No publications yet</p>
      <p class="empty-state-text">Upload your first publication to get started</p>
      <NuxtLink to="/publications/upload" class="btn-primary no-underline mt-4">
        Upload Publication
      </NuxtLink>
    </div>

    <!-- Back link -->
    <div class="mt-8 pt-6 border-t-2 border-concrete-300">
      <NuxtLink to="/profile" class="nav-link">
        <svg class="w-4 h-4 inline-block mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
        </svg>
        Back to Profile
      </NuxtLink>
    </div>
  </div>
</template>
