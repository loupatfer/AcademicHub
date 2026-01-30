<script setup>
import { useTagsService } from "~/services/tags";
import { useToast } from "~/composables/useToast";

definePageMeta({
  layout: "admin",
  middleware: "admin",
});

const tagsService = useTagsService();
const toast = useToast();

// State
const tags = ref([]);
const scientificAreas = ref([]);
const isLoading = ref(true);
const isCreating = ref(false);
const tagToDelete = ref(null);
const isDeleting = ref(false);

// New tag form
const newTagName = ref("");
const newTagArea = ref("");
const newTagError = ref("");
const newTagAreaError = ref("");

// Search
const searchQuery = ref("");

// Filtered tags
const filteredTags = computed(() => {
  if (!searchQuery.value) return tags.value;

  const query = searchQuery.value.toLowerCase();
  return tags.value.filter((tag) => tag.name.toLowerCase().includes(query));
});

// Fetch scientific areas
const fetchScientificAreas = async () => {
  try {
    scientificAreas.value = await tagsService.getScientificAreas();
  } catch (error) {
    console.error("Failed to fetch scientific areas:", error);
    toast.error("Failed to load scientific areas");
  }
};

// Fetch tags
const fetchTags = async () => {
  isLoading.value = true;
  try {
    tags.value = await tagsService.getTags();
  } catch (error) {
    console.error("Failed to fetch tags:", error);
    toast.error("Failed to load tags");
  } finally {
    isLoading.value = false;
  }
};

// Create tag
const createTag = async () => {
  newTagError.value = "";
  newTagAreaError.value = "";

  if (!newTagName.value.trim()) {
    newTagError.value = "Tag name is required";
    return;
  }

  if (newTagName.value.length < 2) {
    newTagError.value = "Tag name must be at least 2 characters";
    return;
  }

  if (!newTagArea.value) {
    newTagAreaError.value = "Scientific area is required";
    return;
  }

  // Check for duplicate
  if (
    tags.value.some(
      (t) => t.name.toLowerCase() === newTagName.value.toLowerCase(),
    )
  ) {
    newTagError.value = "Tag already exists";
    return;
  }

  isCreating.value = true;
  try {
    const newTag = await tagsService.createTag(newTagName.value.trim(), newTagArea.value);
    tags.value.unshift(newTag);
    newTagName.value = "";
    newTagArea.value = "";
    toast.success("Tag created successfully");
  } catch (error) {
    console.error("Failed to create tag:", error);
    newTagError.value = error.message || "Failed to create tag";
  } finally {
    isCreating.value = false;
  }
};

// Delete tag
const deleteTag = async () => {
  if (!tagToDelete.value) return;

  isDeleting.value = true;
  try {
    await tagsService.deleteTag(tagToDelete.value.id);
    tags.value = tags.value.filter((t) => t.id !== tagToDelete.value.id);
    toast.success("Tag deleted successfully");
    tagToDelete.value = null;
  } catch (error) {
    console.error("Failed to delete tag:", error);
    toast.error(error.message || "Failed to delete tag");
  } finally {
    isDeleting.value = false;
  }
};

// Initialize
onMounted(() => {
  fetchScientificAreas();
  fetchTags();
});
</script>

<template>
  <div>
    <LayoutPageHeader
      title="Tag Management"
      subtitle="Create and manage publication tags"
    />

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      <!-- Create Tag Form -->
      <div class="lg:col-span-1">
        <div class="card sticky top-4">
          <h3 class="font-mono text-lg font-bold uppercase mb-4">Create Tag</h3>

          <form @submit.prevent="createTag" class="space-y-4">
            <div class="form-group">
              <label class="form-label">Tag Name *</label>
              <UiInput
                v-model="newTagName"
                type="text"
                placeholder="Enter tag name"
                :error="newTagError"
                :disabled="isCreating"
              />
              <p v-if="newTagError" class="form-error">{{ newTagError }}</p>
              <p v-else class="form-hint">Use lowercase, descriptive names</p>
            </div>

            <div class="form-group">
              <label class="form-label">Scientific Area *</label>
              <select
                v-model="newTagArea"
                class="w-full px-3 py-2 bg-concrete-50 border border-concrete-300 focus:border-concrete-900 focus:ring-1 focus:ring-concrete-900 outline-none transition-colors"
                :disabled="isCreating"
                :class="{ 'border-danger': newTagAreaError }"
              >
                <option value="" disabled>Select a scientific area</option>
                <option
                  v-for="area in scientificAreas"
                  :key="area.name"
                  :value="area.displayName"
                >
                  {{ area.displayName }}
                </option>
              </select>
              <p v-if="newTagAreaError" class="form-error">{{ newTagAreaError }}</p>
            </div>

            <UiButton type="submit" class="w-full" :loading="isCreating">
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
              Create Tag
            </UiButton>
          </form>

          <div class="divider"></div>

          <!-- Stats -->
          <div class="text-center">
            <p class="font-mono text-3xl font-bold">{{ tags.length }}</p>
            <p class="font-mono text-xs uppercase text-concrete-600 mt-1">
              Total Tags
            </p>
          </div>
        </div>
      </div>

      <!-- Tags List -->
      <div class="lg:col-span-2">
        <!-- Search -->
        <div class="card mb-6">
          <div class="form-group">
            <label class="form-label">Search Tags</label>
            <UiInput
              v-model="searchQuery"
              type="text"
              placeholder="Search by name..."
            />
          </div>
        </div>

        <!-- Loading -->
        <div v-if="isLoading" class="flex justify-center py-16">
          <UiSpinner size="lg" />
        </div>

        <!-- Tags Grid -->
        <template v-else-if="filteredTags.length">
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div
              v-for="tag in filteredTags"
              :key="tag.id"
              class="card flex items-center justify-between hover:bg-concrete-100 transition-colors"
            >
              <div class="flex items-center gap-3">
                <div
                  class="w-10 h-10 bg-concrete-200 flex items-center justify-center"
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
                      d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A2 2 0 013 12V7a4 4 0 014-4z"
                    />
                  </svg>
                </div>
                <div>
                  <p class="font-mono text-sm font-bold">{{ tag.name }}</p>
                  <p class="text-xs text-concrete-600">
                    {{ tag.scientificArea }}
                    <span v-if="tag.publicationCount !== undefined">
                      &bull; {{ tag.publicationCount }} publications
                    </span>
                  </p>
                </div>
              </div>

              <button
                type="button"
                class="btn-ghost btn-sm text-danger hover:bg-danger hover:text-concrete-50"
                title="Delete tag"
                @click="tagToDelete = tag"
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
                    d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"
                  />
                </svg>
              </button>
            </div>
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
              d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A2 2 0 013 12V7a4 4 0 014-4z"
            />
          </svg>
          <p class="empty-state-title">
            {{ searchQuery ? "No tags found" : "No tags yet" }}
          </p>
          <p class="empty-state-text">
            {{
              searchQuery
                ? "Try a different search term"
                : "Create your first tag using the form"
            }}
          </p>
        </div>
      </div>
    </div>

    <!-- Delete Confirmation Modal -->
    <UiModal
      :model-value="!!tagToDelete"
      title="Delete Tag"
      @close="tagToDelete = null"
    >
      <div class="space-y-4">
        <p class="text-concrete-700">
          Are you sure you want to delete the tag
          <strong>"{{ tagToDelete?.name }}"</strong>?
        </p>

        <div class="alert-warning" v-if="tagToDelete?.publicationCount > 0">
          <p>
            This tag is used by
            {{ tagToDelete.publicationCount }} publication(s). Deleting it will
            remove the tag from all associated publications.
          </p>
        </div>
      </div>

      <template #footer>
        <UiButton
          variant="secondary"
          @click="tagToDelete = null"
          :disabled="isDeleting"
        >
          Cancel
        </UiButton>
        <UiButton variant="danger" :loading="isDeleting" @click="deleteTag">
          Delete Tag
        </UiButton>
      </template>
    </UiModal>
  </div>
</template>
