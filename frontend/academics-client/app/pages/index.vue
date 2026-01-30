<script setup>
import { useAuth } from '~/composables/useAuth'
import { useTagsService } from '~/services/tags'
import { usePublicationsService } from '~/services/publications'

const { isAuthenticated, user } = useAuth()
const tagsService = useTagsService()
const publicationsService = usePublicationsService()

// State
const stats = reactive({
  publications: 0,
  tags: 0,
  loading: true
})

const recentPublications = ref([])
const popularTags = ref([])
const isLoadingRecent = ref(true)

// Fetch stats and recent data
onMounted(async () => {
  try {
    // Fetch tags (public endpoint)
    const tags = await tagsService.getTags()
    stats.tags = tags.length
    popularTags.value = tags.slice(0, 8)

    // Fetch recent publications
    const pubResponse = await publicationsService.getPublications({ 
      size: 4, 
      sort_by: 'createdAt', 
      order: 'desc' 
    })
    recentPublications.value = pubResponse.data || []
    stats.publications = pubResponse.totalOfPublicationsAvailable || 0
  } catch (error) {
    console.error('Failed to fetch homepage data:', error)
  } finally {
    stats.loading = false
    isLoadingRecent.value = false
  }
})

const router = useRouter()
const viewPublication = (pub) => {
  router.push(`/publications/${pub.id}`)
}
</script>

<template>
  <div>
    <!-- Hero Section -->
    <section class="bg-concrete-900 text-concrete-50 py-20 border-b-4 border-rust-500">
      <div class="container-brutal">
        <div class="max-w-3xl">
          <h1 class="text-5xl md:text-6xl lg:text-7xl font-mono font-bold uppercase tracking-tight mb-6 text-concrete-50">
            Scientific<br />Publications<br />Platform
          </h1>
          <p class="text-xl text-concrete-400 mb-8 max-w-xl">
            Share, discover, and collaborate on research. Upload your publications, explore community work, and connect through knowledge.
          </p>
          <div class="flex flex-wrap gap-4">
            <NuxtLink to="/publications" class="btn-primary no-underline">
              Browse Publications
            </NuxtLink>
            <template v-if="isAuthenticated">
              <NuxtLink to="/publications/upload" class="btn-secondary no-underline">
                Upload Publication
              </NuxtLink>
            </template>
            <template v-else>
              <NuxtLink to="/auth/login" class="btn-secondary no-underline">
                Sign In
              </NuxtLink>
            </template>
          </div>
        </div>
      </div>
    </section>

    <!-- Features Section -->
    <section class="py-16 bg-concrete-100">
      <div class="container-brutal">
        <h2 class="text-3xl font-mono font-bold uppercase text-center mb-12">
          Platform Features
        </h2>
        
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <!-- Feature 1 -->
          <div class="card-elevated">
            <div class="w-12 h-12 bg-concrete-900 flex items-center justify-center mb-4">
              <svg class="w-6 h-6 text-concrete-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
              </svg>
            </div>
            <h3 class="text-xl font-mono font-bold uppercase mb-2">Upload & Share</h3>
            <p class="text-concrete-600">
              Upload your research papers, articles, and documents. Share your work with the community.
            </p>
          </div>

          <!-- Feature 2 -->
          <div class="card-elevated">
            <div class="w-12 h-12 bg-concrete-900 flex items-center justify-center mb-4">
              <svg class="w-6 h-6 text-concrete-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z" />
              </svg>
            </div>
            <h3 class="text-xl font-mono font-bold uppercase mb-2">Tag & Organize</h3>
            <p class="text-concrete-600">
              Categorize publications with tags. Subscribe to topics that interest you.
            </p>
          </div>

          <!-- Feature 3 -->
          <div class="card-elevated">
            <div class="w-12 h-12 bg-concrete-900 flex items-center justify-center mb-4">
              <svg class="w-6 h-6 text-concrete-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
              </svg>
            </div>
            <h3 class="text-xl font-mono font-bold uppercase mb-2">Comment & Rate</h3>
            <p class="text-concrete-600">
              Engage with publications through comments. Rate papers to help others discover quality research.
            </p>
          </div>
        </div>
      </div>
    </section>

    <!-- Stats Section -->
    <section class="py-16 bg-concrete-200 border-y-2 border-concrete-300">
      <div class="container-brutal">
        <div class="grid grid-cols-2 md:grid-cols-4 gap-8">
          <div class="text-center">
            <div class="text-4xl md:text-5xl font-mono font-bold text-concrete-900 mb-2">
              <template v-if="stats.loading">
                <span class="inline-block w-16 h-12 skeleton"></span>
              </template>
              <template v-else>{{ stats.publications }}</template>
            </div>
            <div class="font-mono text-sm uppercase tracking-wide text-concrete-600">Publications</div>
          </div>
          <div class="text-center">
            <div class="text-4xl md:text-5xl font-mono font-bold text-concrete-900 mb-2">
              <template v-if="stats.loading">
                <span class="inline-block w-16 h-12 skeleton"></span>
              </template>
              <template v-else>{{ stats.tags }}</template>
            </div>
            <div class="font-mono text-sm uppercase tracking-wide text-concrete-600">Tags</div>
          </div>
          <div class="text-center">
            <div class="text-4xl md:text-5xl font-mono font-bold text-rust-600 mb-2">
              <svg class="w-12 h-12 mx-auto" fill="currentColor" viewBox="0 0 24 24">
                <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z" />
              </svg>
            </div>
            <div class="font-mono text-sm uppercase tracking-wide text-concrete-600">Rating System</div>
          </div>
          <div class="text-center">
            <div class="text-4xl md:text-5xl font-mono font-bold text-concrete-900 mb-2">
              <svg class="w-12 h-12 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
              </svg>
            </div>
            <div class="font-mono text-sm uppercase tracking-wide text-concrete-600">Secure Access</div>
          </div>
        </div>
      </div>
    </section>

    <!-- Recent Publications -->
    <section v-if="recentPublications.length || isLoadingRecent" class="py-16 bg-concrete-100">
      <div class="container-brutal">
        <div class="flex items-center justify-between mb-8">
          <h2 class="text-3xl font-mono font-bold uppercase">
            Recent Publications
          </h2>
          <NuxtLink to="/publications" class="btn-ghost no-underline">
            View All
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
            </svg>
          </NuxtLink>
        </div>

        <!-- Loading -->
        <div v-if="isLoadingRecent" class="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div v-for="i in 4" :key="i" class="card">
            <div class="flex gap-4">
              <div class="w-12 h-12 skeleton"></div>
              <div class="flex-1 space-y-2">
                <div class="h-5 skeleton w-3/4"></div>
                <div class="h-4 skeleton w-1/2"></div>
                <div class="flex gap-2 mt-3">
                  <div class="h-6 w-16 skeleton"></div>
                  <div class="h-6 w-16 skeleton"></div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Publications Grid -->
        <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-6">
          <PublicationsPublicationCard
            v-for="pub in recentPublications"
            :key="pub.id"
            :publication="pub"
            @click="viewPublication"
          />
        </div>
      </div>
    </section>

    <!-- Popular Tags -->
    <section v-if="popularTags.length" class="py-16 bg-concrete-200 border-t-2 border-concrete-300">
      <div class="container-brutal">
        <div class="flex items-center justify-between mb-8">
          <h2 class="text-3xl font-mono font-bold uppercase">
            Popular Tags
          </h2>
          <NuxtLink to="/tags" class="btn-ghost no-underline">
            View All
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
            </svg>
          </NuxtLink>
        </div>

        <div class="flex flex-wrap gap-3">
          <NuxtLink
            v-for="tag in popularTags"
            :key="tag.id"
            :to="`/publications?tag=${tag.name}`"
            class="tag text-base hover:bg-concrete-300 no-underline transition-colors"
          >
            {{ tag.name }}
          </NuxtLink>
        </div>
      </div>
    </section>

    <!-- CTA Section -->
    <section class="py-16 bg-concrete-100">
      <div class="container-brutal text-center">
        <h2 class="text-3xl font-mono font-bold uppercase mb-4">
          Ready to Get Started?
        </h2>
        <p class="text-concrete-600 mb-8 max-w-xl mx-auto">
          Join our community of researchers and start sharing your publications today.
        </p>
        <template v-if="isAuthenticated">
          <NuxtLink to="/publications/upload" class="btn-primary no-underline">
            Upload Your First Publication
          </NuxtLink>
        </template>
        <template v-else>
          <NuxtLink to="/auth/login" class="btn-primary no-underline">
            Sign In to Continue
          </NuxtLink>
        </template>
      </div>
    </section>
  </div>
</template>
