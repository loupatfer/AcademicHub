<script setup>
import { usePublicationsService } from "~/services/publications";
import { useTagsService } from "~/services/tags";
import { usePagination } from "~/composables/usePagination";
import { useAuth } from "~/composables/useAuth";
import { useToast } from "~/composables/useToast";

const router = useRouter();
const route = useRoute();
const publicationsService = usePublicationsService();
const tagsService = useTagsService();
const toast = useToast();
const { isAuthenticated } = useAuth();

// Pagination
const pagination = usePagination({ initialPageSize: 12 });

// State
const publications = ref([]);
const availableTags = ref([]);
const isLoading = ref(true);
const isLoadingTags = ref(true);

// No client-side filtering needed - backend handles scientificArea filter
const filteredPublications = computed(() => publications.value);

// Pagination display info - no local filtering needed
const displayInfo = computed(() => pagination.pageInfo.value);

// Filters
const filters = reactive({
  tags: [],
  author: "",
  authorInput: "",
  title: "",
  titleInput: "", // Separate input for debouncing
  scientificArea: "",
  mine: false,
  sortBy: "createdAt",
  order: "desc",
});

// Debounce timer for author search
let authorDebounceTimer = null;

//Debounce timer for title search
let titleDebounceTimer = null;

// Sort options
const sortOptions = [
  { value: "createdAt", label: "Date" },
  { value: "filename", label: "Name" },
  { value: "averageRating", label: "Rating" },
  { value: "ratingCount", label: "Number of Ratings" },
  { value: "commentCount", label: "Number of Comments" },
];

const orderOptions = [
  { value: "desc", label: "Descending" },
  { value: "asc", label: "Ascending" },
];

const scientificAreaOptions = [
  { value: "", label: "All Areas" },
  { value: "Computação", label: "Computação" },
  { value: "Matemática", label: "Matemática" },
  { value: "Física", label: "Física" },
  { value: "Biologia", label: "Biologia" },
  { value: "Engenharia", label: "Engenharia" },
  { value: "Outro", label: "Outro" },
];

// Initialize filters from URL
onMounted(() => {
  if (route.query.tag) {
    const tagNames = Array.isArray(route.query.tag)
      ? route.query.tag
      : [route.query.tag];
    // Will be populated after tags are loaded
    filters.tags = tagNames;
  }
  if (route.query.author) {
    filters.author = route.query.author;
  }
  if (route.query.title) {
    filters.title = route.query.title;
  }
  if (route.query.mine === "true") {
    filters.mine = true;
  }
  if (route.query.sort_by) {
    filters.sortBy = route.query.sort_by;
  }
  if (route.query.scientificArea) {
    filters.scientificArea = route.query.scientificArea;
  }
  if (route.query.order) {
    filters.order = route.query.order;
  }

  if (route.query.page) {
    pagination.setPage(parseInt(route.query.page));
  }
});

// Fetch tags
const fetchTags = async () => {
  isLoadingTags.value = true;
  try {
    availableTags.value = await tagsService.getTags();
  } catch (error) {
    console.error("Failed to fetch tags:", error);
  } finally {
    isLoadingTags.value = false;
  }
};

// Fetch publications
const fetchPublications = async () => {
  isLoading.value = true;
  try {
    const params = {
      ...pagination.getParams(),
      sort_by: filters.sortBy,
      order: filters.order,
    };

    if (filters.tags.length) {
      params.tag = filters.tags;
    }
    if (filters.author) {
      params.author = filters.author;
    }
    if (filters.title) {
      params.title = filters.title;
    }
    if (filters.scientificArea) {
      params.scientificArea = filters.scientificArea;
    }

    if (filters.mine) {
      params.mine = true;
    }

    const response = await publicationsService.getPublications(params);
    publications.value = response.data || [];
    pagination.updateFromResponse(response);

    // Update URL
    updateUrl();
  } catch (error) {
    console.error("Failed to fetch publications:", error);
    toast.error("Failed to load publications");
  } finally {
    isLoading.value = false;
  }
};

// Update URL with current filters
const updateUrl = () => {
  const query = {};

  if (filters.tags.length) {
    query.tag = filters.tags;
  }
  if (filters.author) {
    query.author = filters.author;
  }
  if (filters.title) {
    query.title = filters.title;
  }
  if (filters.mine) {
    query.mine = "true";
  }
  if (filters.sortBy !== "createdAt") {
    query.sort_by = filters.sortBy;
  }
  if (filters.order !== "desc") {
    query.order = filters.order;
  }
  if (pagination.currentPage.value > 1) {
    query.page = pagination.currentPage.value;
  }

  router.replace({ query });
};

// Watch for filter changes (excluding author which uses debounce)
watch(
  [
    () => filters.tags,
    () => filters.author,
    () => filters.mine,
    () => filters.sortBy,
    () => filters.order,
    () => filters.title,
    () => filters.scientificArea,
  ],
  () => {
    pagination.reset();
    fetchPublications();
  },
  { deep: true },
);

// Debounced watch for author input
watch(
  () => filters.authorInput,
  (newValue) => {
    if (authorDebounceTimer) {
      clearTimeout(authorDebounceTimer);
    }
    authorDebounceTimer = setTimeout(() => {
      filters.author = newValue;
    }, 300);
  },
);

watch(
  () => filters.titleInput,
  (newValue) => {
    if (titleDebounceTimer) {
      clearTimeout(titleDebounceTimer);
    }
    titleDebounceTimer = setTimeout(() => {
      filters.title = newValue;
    }, 300);
  },
);

// Watch for page changes
watch(
  () => pagination.currentPage.value,
  () => {
    fetchPublications();
  },
);

// Navigate to publication detail
const viewPublication = (pub) => {
  router.push(`/publications/${pub.id}`);
};

// Download publication
const downloadPublication = async (pub) => {
  try {
    await publicationsService.downloadPublication(pub.id, pub.filename);
    toast.success("Download started");
  } catch (error) {
    console.error("Failed to download:", error);
    toast.error("Failed to download publication");
  }
};

// Toggle tag filter
const toggleTag = (tagName) => {
  const index = filters.tags.indexOf(tagName);
  if (index > -1) {
    filters.tags.splice(index, 1);
  } else {
    filters.tags.push(tagName);
  }
};

// Clear all filters
const clearFilters = () => {
  filters.tags = [];
  filters.author = "";
  filters.title = "";
  filters.scientificArea = "";
  filters.mine = false;
  filters.sortBy = "createdAt";
  filters.order = "desc";
};

// Check if any filters are active
const hasActiveFilters = computed(() => {
  return (
    filters.tags.length > 0 ||
    filters.author ||
    filters.mine ||
    filters.title ||
    filters.scientificArea
  );
});

// Initial fetch
onMounted(() => {
  fetchTags();
  fetchPublications();
});
</script>

<template>
  <div class="container-brutal py-8">
    <LayoutPageHeader
      title="Publications"
      subtitle="Browse and discover scientific publications"
    >
      <template #actions>
        <NuxtLink
          v-if="isAuthenticated"
          to="/publications/upload"
          class="btn-primary no-underline"
        >
          <svg
            class="w-5 h-5"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M12 4v16m8-8H4"
            />
          </svg>
          Upload
        </NuxtLink>
      </template>
    </LayoutPageHeader>

    <div class="grid grid-cols-1 lg:grid-cols-4 gap-8">
      <!-- Sidebar Filters -->
      <aside class="lg:col-span-1">
        <div class="card sticky top-4">
          <h3 class="font-mono text-sm font-bold uppercase mb-4">Filters</h3>

          <!-- My Publications -->
          <div v-if="isAuthenticated" class="mb-6">
            <label class="flex items-center gap-2 cursor-pointer">
              <input
                v-model="filters.mine"
                type="checkbox"
                class="w-5 h-5 border-2 border-concrete-400 accent-rust-500"
              />
              <span class="font-mono text-sm uppercase">My Publications</span>
            </label>
          </div>

          <!-- Author Search -->
          <div v-if="!filters.mine" class="mb-6">
            <label class="form-label">Author</label>
            <UiInput
              v-model="filters.authorInput"
              type="text"
              placeholder="Search by author..."
            />
          </div>

          <!-- Title Search -->
          <div class="mb-6">
            <label class="form-label">Title</label>
            <UiInput
              v-model="filters.titleInput"
              type="text"
              placeholder="Search by title..."
            />
          </div>

          <!-- Sort -->
          <div class="mb-6">
            <label class="form-label">Sort By</label>
            <UiSelect
              v-model="filters.sortBy"
              :options="sortOptions"
              placeholder="Select..."
            />
          </div>

          <!-- Order -->
          <div class="mb-6">
            <label class="form-label">Order</label>
            <UiSelect
              v-model="filters.order"
              :options="orderOptions"
              placeholder="Select..."
            />
          </div>

          <!-- Scientific Area -->
          <div class="mb-6">
            <label class="form-label">Scientific Area</label>
            <UiSelect
              v-model="filters.scientificArea"
              :options="scientificAreaOptions"
              placeholder="All Areas"
            />
          </div>

          <!-- Tags -->
          <div class="mb-6">
            <label class="form-label">Tags</label>
            <div v-if="isLoadingTags" class="py-4 text-center">
              <UiSpinner size="sm" />
            </div>
            <div v-else class="flex flex-wrap gap-2 max-h-60 overflow-auto">
              <button
                v-for="tag in availableTags"
                :key="tag.id"
                type="button"
                :class="[
                  'tag cursor-pointer transition-colors',
                  filters.tags.includes(tag.name)
                    ? 'bg-concrete-900 text-concrete-50 border-concrete-900'
                    : 'hover:bg-concrete-300',
                ]"
                @click="toggleTag(tag.name)"
              >
                {{ tag.name }}
              </button>
            </div>
          </div>

          <!-- Clear Filters -->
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
      </aside>

      <!-- Publications List -->
      <main class="lg:col-span-3">
        <!-- Active Filters -->
        <div
          v-if="hasActiveFilters"
          class="mb-6 flex flex-wrap items-center gap-2"
        >
          <span class="text-sm text-concrete-600">Active filters:</span>
          <span v-for="tag in filters.tags" :key="tag" class="tag-removable">
            {{ tag }}
            <button
              type="button"
              class="ml-1 text-concrete-500 hover:text-concrete-700"
              @click="toggleTag(tag)"
            >
              <svg
                class="w-3 h-3"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M6 18L18 6M6 6l12 12"
                />
              </svg>
            </button>
          </span>
          <span v-if="filters.author" class="tag-removable">
            Author: {{ filters.author }}
            <button
              type="button"
              class="ml-1 text-concrete-500 hover:text-concrete-700"
              @click="filters.author = ''"
            >
              <svg
                class="w-3 h-3"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M6 18L18 6M6 6l12 12"
                />
              </svg>
            </button>
          </span>
          <span v-if="filters.title" class="tag-removable">
            Title: {{ filters.title }}
            <button
              type="button"
              class="ml-1 text-concrete-500 hover:text-concrete-700"
              @click="filters.title = ''"
            >
              <svg
                class="w-3 h-3"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M6 18L18 6M6 6l12 12"
                />
              </svg>
            </button>
          </span>
          <span v-if="filters.mine" class="tag-removable">
            My Publications
            <button
              type="button"
              class="ml-1 text-concrete-500 hover:text-concrete-700"
              @click="filters.mine = false"
            >
              <svg
                class="w-3 h-3"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M6 18L18 6M6 6l12 12"
                />
              </svg>
            </button>
          </span>
          <span v-if="filters.scientificArea" class="tag-removable">
            Scientific Area: {{ filters.scientificArea }}
            <button
              type="button"
              class="ml-1 text-concrete-500 hover:text-concrete-700"
              @click="filters.scientificArea = ''"
            >
              <svg
                class="w-3 h-3"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M6 18L18 6M6 6l12 12"
                />
              </svg>
            </button>
          </span>
        </div>

        <!-- Results Info -->
        <div class="mb-4 flex items-center justify-between">
          <p class="text-sm text-concrete-600">
            <template v-if="!isLoading && displayInfo.total > 0">
              Showing {{ displayInfo.start }}-{{ displayInfo.end }} of
              {{ displayInfo.total }} publications
            </template>
            <template v-else-if="!isLoading && displayInfo.total === 0">
              No publications found
            </template>
          </p>
        </div>

        <!-- Loading -->
        <div v-if="isLoading" class="flex justify-center py-16">
          <UiSpinner size="lg" />
        </div>

        <!-- Publications Grid -->
        <template v-else-if="filteredPublications.length">
          <div class="space-y-4">
            <PublicationsPublicationCard
              v-for="pub in filteredPublications"
              :key="pub.id"
              :publication="pub"
              show-actions
              @click="viewPublication"
              @download="downloadPublication"
            />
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
              d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
            />
          </svg>
          <p class="empty-state-title">No publications found</p>
          <p class="empty-state-text">
            <template v-if="hasActiveFilters">
              Try adjusting your filters
            </template>
            <template v-else> Be the first to upload a publication </template>
          </p>
          <NuxtLink
            v-if="isAuthenticated && !hasActiveFilters"
            to="/publications/upload"
            class="btn-primary no-underline mt-4"
          >
            Upload Publication
          </NuxtLink>
        </div>
      </main>
    </div>
  </div>
</template>
