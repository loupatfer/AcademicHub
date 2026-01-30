<script setup>
import { usePublicationsService } from "~/services/publications";
import { useCommentsService } from "~/services/comments";
import { useRatingsService } from "~/services/ratings";
import { useAuth } from "~/composables/useAuth";
import { useToast } from "~/composables/useToast";

const route = useRoute();
const router = useRouter();
const publicationsService = usePublicationsService();
const commentsService = useCommentsService();
const ratingsService = useRatingsService();
const toast = useToast();
const { isAuthenticated, username, isResponsible, isAdmin } = useAuth();

const publicationId = computed(() => route.params.id);

// State
const publication = ref(null);
const comments = ref([]);
const userRating = ref(0);
const isLoading = ref(true);
const isLoadingComments = ref(true);
const isLoadingRating = ref(false);
const showDeleteModal = ref(false);
const showTagModal = ref(false);
const selectedTags = ref([]);
const isAddingTags = ref(false);

// Author management state
const showAddAuthor = ref(false);
const selectedNewAuthors = ref([]);
const isAddingAuthor = ref(false);
const showRemoveAuthorModal = ref(false);
const authorToRemove = ref(null);

// Title editing state
const isEditingTitle = ref(false);
const editedTitle = ref("");
const showTitleConfirmModal = ref(false);
const isSavingTitle = ref(false);

// Activity log ref
const activityLogRef = ref(null);

// Check if user is author
const isAuthor = computed(() => {
  if (!publication.value || !username.value) return false;
  return publication.value.authors?.some((a) => a.username === username.value);
});

// Check if user can edit (author, responsible or admin)
const canEdit = computed(() => isAuthor.value || isResponsible.value || isAdmin.value);

// Check if a user is the original uploader
const isOriginalUploader = (authorUsername) => {
  return publication.value?.originalUploader === authorUsername;
};

// Get current author usernames for exclusion in search
const currentAuthorUsernames = computed(() => {
  if (!publication.value?.authors) return [];
  return publication.value.authors.map((a) => a.username);
});

// Check if user can generate/edit AI summary (author, responsible, or admin)
const canGenerateAISummary = computed(
  () => isAuthor.value || isResponsible.value || isAdmin.value,
);

// Handle AI summary update
const handleSummaryUpdate = (newSummary) => {
  if (publication.value) {
    publication.value.summaryAI = newSummary;
  }
};

// Format date
const formatDate = (dateString) => {
  if (!dateString) return "N/A";
  const date = new Date(dateString);
  return date.toLocaleDateString("en-US", {
    year: "numeric",
    month: "long",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
};

// Fetch publication
const fetchPublication = async () => {
  isLoading.value = true;
  try {
    publication.value = await publicationsService.getPublication(
      publicationId.value,
    );
  } catch (error) {
    console.error("Failed to fetch publication:", error);
    if (error.status === 404) {
      toast.error("Publication not found");
      router.push("/publications");
    } else {
      toast.error("Failed to load publication");
    }
  } finally {
    isLoading.value = false;
  }
};

// Fetch comments
const fetchComments = async () => {
  isLoadingComments.value = true;
  try {
    comments.value = await commentsService.getComments(publicationId.value);
  } catch (error) {
    console.error("Failed to fetch comments:", error);
  } finally {
    isLoadingComments.value = false;
  }
};

// Fetch user rating
const fetchUserRating = async () => {
  if (!isAuthenticated.value) return;

  try {
    const rating = await ratingsService.getRating(publicationId.value);
    userRating.value = rating?.value || 0;
  } catch (error) {
    // No rating exists yet
    userRating.value = 0;
  }
};

// Submit rating (or remove if clicking same value)
const submitRating = async (value) => {
  if (!isAuthenticated.value) {
    toast.warning("Please sign in to rate publications");
    return;
  }

  isLoadingRating.value = true;
  try {
    // If clicking on same value, remove rating
    if (value === userRating.value) {
      await ratingsService.deleteRating(publicationId.value);
      userRating.value = 0;
      toast.success("Rating removed");
    } else {
      await ratingsService.setRating(publicationId.value, value);
      userRating.value = value;
      toast.success("Rating submitted");
    }
    // Refresh publication to get updated average
    await fetchPublication();
  } catch (error) {
    console.error("Failed to submit rating:", error);
    toast.error("Failed to submit rating");
  } finally {
    isLoadingRating.value = false;
  }
};

// Download publication
const downloadPublication = async () => {
  try {
    await publicationsService.downloadPublication(
      publicationId.value,
      publication.value.filename,
    );
    toast.success("Download started");
  } catch (error) {
    console.error("Failed to download:", error);
    toast.error("Failed to download publication");
  }
};

// Toggle visibility
const toggleVisibility = async () => {
  try {
    await publicationsService.setVisibility(
      publicationId.value,
      !publication.value.visible,
    );
    publication.value.visible = !publication.value.visible;
    toast.success(
      publication.value.visible
        ? "Publication is now visible"
        : "Publication is now hidden",
    );
    refreshActivityLog();
  } catch (error) {
    console.error("Failed to toggle visibility:", error);
    toast.error("Failed to update visibility");
  }
};

// Toggle comments
const toggleComments = async () => {
  try {
    await publicationsService.setCommentsDisabled(
      publicationId.value,
      !publication.value.disableComments,
    );
    publication.value.disableComments = !publication.value.disableComments;
    toast.success(
      publication.value.disableComments
        ? "Comments disabled"
        : "Comments enabled",
    );
    refreshActivityLog();
  } catch (error) {
    console.error("Failed to toggle comments:", error);
    toast.error("Failed to update comment settings");
  }
};

// Toggle confidential
const toggleConfidential = async () => {
  try {
    await publicationsService.setConfidential(
      publicationId.value,
      !publication.value.confidential,
    );
    publication.value.confidential = !publication.value.confidential;
    toast.success(
      publication.value.confidential
        ? "Publication is now confidential (login required)"
        : "Publication is now public",
    );
    refreshActivityLog();
  } catch (error) {
    console.error("Failed to toggle confidentiality:", error);
    toast.error("Failed to update confidentiality");
  }
};

// Add tags
const addTags = async () => {
  if (!selectedTags.value.length) return;

  isAddingTags.value = true;
  try {
    for (const tag of selectedTags.value) {
      if (!publication.value.tags.some((t) => t.id === tag.id)) {
        await publicationsService.addTag(publicationId.value, tag.id);
      }
    }
    toast.success("Tags added successfully");
    showTagModal.value = false;
    selectedTags.value = [];
    await fetchPublication();
    refreshActivityLog();
  } catch (error) {
    console.error("Failed to add tags:", error);
    toast.error("Failed to add tags");
  } finally {
    isAddingTags.value = false;
  }
};

// ===== Author Management =====

// Add selected authors to publication
const addAuthors = async () => {
  if (!selectedNewAuthors.value.length) return;

  isAddingAuthor.value = true;
  try {
    for (const author of selectedNewAuthors.value) {
      await publicationsService.addAuthor(publicationId.value, author.username);
    }
    toast.success(
      selectedNewAuthors.value.length > 1
        ? `${selectedNewAuthors.value.length} co-authors added`
        : "Co-author added",
    );
    selectedNewAuthors.value = [];
    showAddAuthor.value = false;
    await fetchPublication();
    refreshActivityLog();
  } catch (error) {
    console.error("Failed to add author:", error);
    toast.error(error.data?.message || "Failed to add co-author");
  } finally {
    isAddingAuthor.value = false;
  }
};

// Confirm remove author
const confirmRemoveAuthor = (author) => {
  authorToRemove.value = author;
  showRemoveAuthorModal.value = true;
};

// Remove author from publication
const removeAuthor = async () => {
  if (!authorToRemove.value) return;

  try {
    await publicationsService.removeAuthor(
      publicationId.value,
      authorToRemove.value.username,
    );
    toast.success("Co-author removed");
    showRemoveAuthorModal.value = false;
    authorToRemove.value = null;
    await fetchPublication();
    refreshActivityLog();
  } catch (error) {
    console.error("Failed to remove author:", error);
    toast.error(error.data?.message || "Failed to remove co-author");
  }
};

// Cancel remove author
const cancelRemoveAuthor = () => {
  showRemoveAuthorModal.value = false;
  authorToRemove.value = null;
};

// Remove tag
const removeTag = async (tagId) => {
  try {
    await publicationsService.removeTag(publicationId.value, tagId);
    publication.value.tags = publication.value.tags.filter(
      (t) => t.id !== tagId,
    );
    toast.success("Tag removed");
    refreshActivityLog();
  } catch (error) {
    console.error("Failed to remove tag:", error);
    toast.error("Failed to remove tag");
  }
};

// ===== Title Editing =====

// Start editing title
const startEditingTitle = () => {
  editedTitle.value = publication.value.title || publication.value.filename;
  isEditingTitle.value = true;
};

// Cancel editing title
const cancelEditingTitle = () => {
  isEditingTitle.value = false;
  editedTitle.value = "";
};

// Request title change (show confirmation)
const requestTitleChange = () => {
  if (!editedTitle.value.trim()) {
    toast.warning("Title cannot be empty");
    return;
  }
  if (editedTitle.value === publication.value.title) {
    cancelEditingTitle();
    return;
  }
  showTitleConfirmModal.value = true;
};

// Confirm and save title change
const confirmTitleChange = async () => {
  isSavingTitle.value = true;
  try {
    const updated = await publicationsService.updateTitle(
      publicationId.value,
      editedTitle.value.trim(),
    );
    publication.value.title = updated.title;
    toast.success("Title updated successfully");
    showTitleConfirmModal.value = false;
    isEditingTitle.value = false;
    editedTitle.value = "";
    // Refresh activity log
    if (activityLogRef.value) {
      activityLogRef.value.refresh();
    }
  } catch (error) {
    console.error("Failed to update title:", error);
    toast.error(error.data?.message || "Failed to update title");
  } finally {
    isSavingTitle.value = false;
  }
};

// Cancel title confirmation
const cancelTitleConfirm = () => {
  showTitleConfirmModal.value = false;
};

// Refresh activity log after actions
const refreshActivityLog = () => {
  if (activityLogRef.value) {
    activityLogRef.value.refresh();
  }
};

// Initial fetch
onMounted(() => {
  fetchPublication();
  fetchComments();
  fetchUserRating();
});

// Breadcrumbs
const breadcrumbs = computed(() => [
  { label: "Publications", to: "/publications" },
  {
    label:
      publication.value?.title || publication.value?.filename || "Loading...",
  },
]);
</script>

<template>
  <div class="container-brutal py-8">
    <!-- Loading -->
    <div v-if="isLoading" class="flex justify-center py-16">
      <UiSpinner size="lg" />
    </div>

    <template v-else-if="publication">
      <!-- Custom Header with Editable Title -->
      <div class="mb-8">
        <!-- Breadcrumbs -->
        <nav class="mb-4">
          <ol class="flex items-center gap-2 text-sm">
            <li>
              <NuxtLink to="/publications" class="text-concrete-500 hover:text-concrete-700">
                Publications
              </NuxtLink>
            </li>
            <li class="text-concrete-400">/</li>
            <li class="text-concrete-700 truncate max-w-xs">
              {{ publication.title || publication.filename }}
            </li>
          </ol>
        </nav>

        <!-- Title Section -->
        <div class="flex items-start justify-between gap-4">
          <div class="flex-1 min-w-0">
            <!-- Editing Mode -->
            <div v-if="isEditingTitle && canEdit" class="flex items-center gap-2">
              <input
                v-model="editedTitle"
                type="text"
                class="flex-1 text-2xl md:text-3xl font-bold font-mono uppercase bg-white border-2 border-concrete-400 px-3 py-1 focus:outline-none focus:border-rust-500"
                @keyup.enter="requestTitleChange"
                @keyup.escape="cancelEditingTitle"
              />
              <button
                type="button"
                class="p-2 text-green-600 hover:bg-green-50 border-2 border-green-600 transition-colors"
                title="Save"
                @click="requestTitleChange"
              >
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
                </svg>
              </button>
              <button
                type="button"
                class="p-2 text-concrete-600 hover:bg-concrete-100 border-2 border-concrete-300 transition-colors"
                title="Cancel"
                @click="cancelEditingTitle"
              >
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            </div>
            <!-- Display Mode -->
            <div v-else class="flex items-center gap-2 group">
              <h1 class="text-2xl md:text-3xl font-bold font-mono uppercase text-concrete-900 truncate">
                {{ publication.title || publication.filename }}
              </h1>
              <button
                v-if="canEdit"
                type="button"
                class="p-1.5 text-concrete-400 hover:text-concrete-700 hover:bg-concrete-100 opacity-0 group-hover:opacity-100 transition-all"
                title="Edit title"
                @click="startEditingTitle"
              >
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                </svg>
              </button>
            </div>
          </div>

          <!-- Download Button -->
          <UiButton variant="primary" @click="downloadPublication">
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
                d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"
              />
            </svg>
            Download
          </UiButton>
        </div>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <!-- Main Content -->
        <main class="lg:col-span-2 space-y-8">
          <!-- Publication Info Card -->
          <UiCard>
            <!-- Visibility Warning -->
            <UiAlert v-if="!publication.visible" variant="warning" class="mb-6">
              This publication is hidden and only visible to you and
              administrators.
            </UiAlert>

            <!-- Confidential Warning -->
            <UiAlert
              v-if="publication.confidential"
              variant="danger"
              class="mb-6 py-2"
              :show-icon="false"
            >
              <span class="font-bold">CONFIDENTIAL:</span> This publication is
              classified. Do not share.
            </UiAlert>

            <!-- Authors -->
            <div class="mb-6">
              <h3
                class="font-mono text-sm font-bold uppercase text-concrete-600 mb-2"
              >
                Authors
              </h3>
              <div class="flex flex-wrap gap-3">
                <div
                  v-for="author in publication.authors"
                  :key="author.username"
                  class="flex items-center gap-2"
                >
                  <UiAvatar :name="author.name || author.username" size="sm" />
                  <span class="text-concrete-700">{{
                    author.name || author.username
                  }}</span>
                </div>
              </div>
            </div>

            <!-- Scientific Area -->
            <div
              v-if="
                publication.scientificArea &&
                publication.scientificArea !== 'Outro'
              "
              class="mb-6"
            >
              <h3
                class="font-mono text-sm font-bold uppercase text-concrete-600 mb-2"
              >
                Scientific Area
              </h3>
              <span
                class="inline-block px-3 py-1 text-sm font-mono uppercase bg-rust-100 text-rust-700 border border-rust-300"
              >
                {{ publication.scientificArea }}
              </span>
            </div>

            <!-- Tags -->
            <div class="mb-6">
              <h3
                class="font-mono text-sm font-bold uppercase text-concrete-600 mb-2"
              >
                Tags
              </h3>
              <div v-if="publication.tags?.length" class="flex flex-wrap gap-2">
                <span
                  v-for="tag in publication.tags"
                  :key="tag.id"
                  class="tag group"
                >
                  {{ tag.name }}
                  <button
                    v-if="canEdit"
                    type="button"
                    class="ml-1 text-concrete-400 hover:text-danger opacity-0 group-hover:opacity-100 transition-opacity"
                    @click="removeTag(tag.id)"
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
              <p v-else class="text-concrete-500 text-sm">No tags assigned</p>
            </div>

            <!-- Stats -->
            <div
              class="grid grid-cols-3 gap-4 pt-6 border-t-2 border-concrete-200"
            >
              <div class="text-center">
                <div class="text-2xl font-mono font-bold text-concrete-900">
                  {{ publication.averageRating?.toFixed(1) || "—" }}
                </div>
                <div class="text-xs font-mono uppercase text-concrete-500">
                  Avg Rating ({{ publication.ratingCount || 0 }})
                </div>
              </div>
              <div class="text-center">
                <div class="text-2xl font-mono font-bold text-concrete-900">
                  {{ publication.commentCount || 0 }}
                </div>
                <div class="text-xs font-mono uppercase text-concrete-500">
                  Comments
                </div>
              </div>
              <div class="text-center">
                <div class="text-2xl font-mono font-bold text-concrete-900">
                  {{ formatDate(publication.createdAt).split(",")[0] }}
                </div>
                <div class="text-xs font-mono uppercase text-concrete-500">
                  Uploaded
                </div>
              </div>
            </div>
          </UiCard>

          <!-- AI Summary Section -->
          <PublicationsAISummary
            :publication-id="publicationId"
            :summary-a-i="publication.summaryAI"
            :can-generate="canGenerateAISummary"
            :can-edit="canGenerateAISummary"
            @update:summary-a-i="handleSummaryUpdate"
            @refresh="fetchPublication"
          />

          <!-- Rating Section -->
          <UiCard v-if="isAuthenticated">
            <h3
              class="font-mono text-sm font-bold uppercase text-concrete-600 mb-4"
            >
              Your Rating
            </h3>
            <div class="flex items-center gap-4">
              <UiStarRating
                :model-value="userRating"
                size="lg"
                :readonly="isLoadingRating"
                @update:model-value="submitRating"
              />
              <span v-if="userRating" class="text-concrete-600">
                You rated this {{ userRating }} star{{
                  userRating !== 1 ? "s" : ""
                }}
              </span>
              <span v-else class="text-concrete-500"> Click to rate </span>
            </div>
          </UiCard>

          <!-- Comments Section -->
          <div>
            <h3 class="font-mono text-lg font-bold uppercase mb-4">Comments</h3>
            <PublicationsCommentList
              :publication-id="publicationId"
              :comments="comments"
              :disabled="publication.disableComments"
              :loading="isLoadingComments"
              @refresh="fetchComments"
            />
          </div>
        </main>

        <!-- Sidebar -->
        <aside class="lg:col-span-1 space-y-6">
          <!-- Actions Card (for authors/admins) -->
          <UiCard v-if="canEdit">
            <h3
              class="font-mono text-sm font-bold uppercase text-concrete-600 mb-4"
            >
              Manage
            </h3>
            <div class="space-y-3">
              <!-- Add Tags Button -->
              <button
                type="button"
                class="w-full flex items-center gap-3 p-3 text-left border-2 border-concrete-300 hover:bg-concrete-100 transition-colors"
                @click="showTagModal = true"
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
                    d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z"
                  />
                </svg>
                <div>
                  <div class="font-mono text-sm font-bold uppercase">
                    Add Tags
                  </div>
                  <div class="text-xs text-concrete-500">
                    Add descriptive tags to this publication
                  </div>
                </div>
              </button>

              <!-- Toggle Visibility -->
              <button
                type="button"
                class="w-full flex items-center gap-3 p-3 text-left border-2 border-concrete-300 hover:bg-concrete-100 transition-colors"
                @click="toggleVisibility"
              >
                <svg
                  v-if="publication.visible"
                  class="w-5 h-5 text-concrete-600"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l18 18"
                  />
                </svg>
                <svg
                  v-else
                  class="w-5 h-5 text-concrete-600"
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
                <div>
                  <div class="font-mono text-sm font-bold uppercase">
                    {{
                      publication.visible
                        ? "Hide Publication"
                        : "Show Publication"
                    }}
                  </div>
                  <div class="text-xs text-concrete-500">
                    {{
                      publication.visible
                        ? "Make this publication private"
                        : "Make this publication public"
                    }}
                  </div>
                </div>
              </button>

              <!-- Toggle Comments -->
              <button
                type="button"
                class="w-full flex items-center gap-3 p-3 text-left border-2 border-concrete-300 hover:bg-concrete-100 transition-colors"
                @click="toggleComments"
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
                    d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"
                  />
                </svg>
                <div>
                  <div class="font-mono text-sm font-bold uppercase">
                    {{
                      publication.disableComments
                        ? "Enable Comments"
                        : "Disable Comments"
                    }}
                  </div>
                  <div class="text-xs text-concrete-500">
                    {{
                      publication.disableComments
                        ? "Allow users to comment"
                        : "Prevent new comments"
                    }}
                  </div>
                </div>
              </button>

              <!-- Toggle Confidential -->
              <button
                type="button"
                class="w-full flex items-center gap-3 p-3 text-left border-2 border-concrete-300 hover:bg-concrete-100 transition-colors"
                @click="toggleConfidential"
              >
                <svg
                  class="w-5 h-5 text-concrete-600"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    v-if="publication.confidential"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"
                  />
                  <path
                    v-else
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M8 11V7a4 4 0 118 0m-4 8v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2z"
                  />
                </svg>
                <div>
                  <div class="font-mono text-sm font-bold uppercase">
                    {{
                      publication.confidential
                        ? "Make Public"
                        : "Make Confidential"
                    }}
                  </div>
                  <div class="text-xs text-concrete-500">
                    {{
                      publication.confidential
                        ? "Allow anonymous access"
                        : "Require login to view"
                    }}
                  </div>
                </div>
              </button>
            </div>
          </UiCard>

          <!-- Authors Management Card -->
          <UiCard v-if="canEdit">
            <h3
              class="font-mono text-sm font-bold uppercase text-concrete-600 mb-4"
            >
              Manage Authors
            </h3>

            <!-- Current Authors List -->
            <div class="space-y-2 mb-4">
              <div
                v-for="author in publication.authors"
                :key="author.username"
                class="flex items-center justify-between p-2 border border-concrete-200 bg-concrete-50"
              >
                <div class="flex items-center gap-2">
                  <UiAvatar :name="author.name || author.username" size="sm" />
                  <div>
                    <div class="text-sm font-medium text-concrete-900">
                      {{ author.name || author.username }}
                    </div>
                    <div class="text-xs text-concrete-500">
                      @{{ author.username }}
                      <span
                        v-if="isOriginalUploader(author.username)"
                        class="ml-1 text-rust-600 font-mono uppercase"
                      >
                        (Uploader)
                      </span>
                    </div>
                  </div>
                </div>
                <button
                  v-if="!isOriginalUploader(author.username)"
                  type="button"
                  class="p-1 text-concrete-400 hover:text-danger transition-colors"
                  title="Remove author"
                  @click="confirmRemoveAuthor(author)"
                >
                  <svg
                    class="w-4 h-4"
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
              </div>
            </div>

            <!-- Add Author Section -->
            <div v-if="showAddAuthor" class="space-y-3">
              <PublicationsCollaboratorSearch
                v-model="selectedNewAuthors"
                placeholder="Search users..."
                :exclude-usernames="currentAuthorUsernames"
                :max-collaborators="5"
              />
              <div class="flex gap-2">
                <UiButton
                  size="sm"
                  variant="primary"
                  :loading="isAddingAuthor"
                  :disabled="!selectedNewAuthors.length || isAddingAuthor"
                  @click="addAuthors"
                >
                  Add
                </UiButton>
                <UiButton
                  size="sm"
                  variant="ghost"
                  :disabled="isAddingAuthor"
                  @click="showAddAuthor = false; selectedNewAuthors = []"
                >
                  Cancel
                </UiButton>
              </div>
            </div>

            <!-- Add Author Button -->
            <button
              v-else
              type="button"
              class="w-full flex items-center justify-center gap-2 p-2 text-sm font-mono uppercase border-2 border-dashed border-concrete-300 text-concrete-600 hover:bg-concrete-100 hover:border-concrete-400 transition-colors"
              @click="showAddAuthor = true"
            >
              <svg
                class="w-4 h-4"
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
              Add Co-Author
            </button>
          </UiCard>

          <!-- Publication Details -->
          <UiCard>
            <h3
              class="font-mono text-sm font-bold uppercase text-concrete-600 mb-4"
            >
              Details
            </h3>
            <dl class="space-y-3">
              <div>
                <dt class="text-xs font-mono uppercase text-concrete-500">
                  Filename
                </dt>
                <dd class="text-concrete-700 break-all">
                  {{ publication.filename }}
                </dd>
              </div>
              <div>
                <dt class="text-xs font-mono uppercase text-concrete-500">
                  Uploaded
                </dt>
                <dd class="text-concrete-700">
                  {{ formatDate(publication.createdAt) }}
                </dd>
              </div>
              <div>
                <dt class="text-xs font-mono uppercase text-concrete-500">
                  ID
                </dt>
                <dd class="text-concrete-700 font-mono">
                  {{ publication.id }}
                </dd>
              </div>
            </dl>
          </UiCard>

          <!-- Related by Tags -->
          <UiCard v-if="publication.tags?.length">
            <h3
              class="font-mono text-sm font-bold uppercase text-concrete-600 mb-4"
            >
              Browse by Tag
            </h3>
            <div class="flex flex-wrap gap-2">
              <NuxtLink
                v-for="tag in publication.tags"
                :key="tag.id"
                :to="`/publications?tag=${tag.name}`"
                class="tag hover:bg-concrete-300 no-underline"
              >
                {{ tag.name }}
              </NuxtLink>
            </div>
          </UiCard>

          <!-- Activity Log (for authors/admins) -->
          <UiCard v-if="canEdit">
            <h3
              class="font-mono text-sm font-bold uppercase text-concrete-600 mb-4"
            >
              Activity Log
            </h3>
            <PublicationsActivityLog
              ref="activityLogRef"
              :publication-id="publicationId"
            />
          </UiCard>
        </aside>
      </div>

      <!-- Remove Author Confirmation Modal -->
      <UiModal
        v-model="showRemoveAuthorModal"
        title="Remove Co-Author"
        @close="cancelRemoveAuthor"
      >
        <p class="text-concrete-700 mb-4">
          Are you sure you want to remove
          <strong>{{
            authorToRemove?.name || authorToRemove?.username
          }}</strong>
          as a co-author from this publication?
        </p>
        <p class="text-sm text-concrete-500 mb-6">
          They will no longer be able to manage this publication's settings.
        </p>
        <div class="flex justify-end gap-3">
          <UiButton variant="ghost" @click="cancelRemoveAuthor">
            Cancel
          </UiButton>
          <UiButton variant="danger" @click="removeAuthor">
            Remove Co-Author
          </UiButton>
        </div>
      </UiModal>
    </template>

    <!-- Add Tags Modal -->
    <UiModal
      v-model="showTagModal"
      title="Add Tags"
      @close="selectedTags = []"
    >
      <!-- Added pb-32 to ensure the absolute dropdown doesn't cover footer buttons when scrolling -->
      <div class="space-y-4 min-h-[300px] pb-32">
        <p class="text-sm text-concrete-600">
          Search and select tags to help categorize this publication.
        </p>
        <PublicationsTagSelector
          v-model="selectedTags"
          :exclude-ids="publication.tags.map(t => t.id)"
          placeholder="Search and select tags..."
          :max-tags="10"
        />
      </div>
      <template #footer>
        <div class="flex justify-end gap-3">
          <UiButton variant="ghost" @click="showTagModal = false">
            Cancel
          </UiButton>
          <UiButton
            variant="primary"
            :loading="isAddingTags"
            :disabled="!selectedTags.length || isAddingTags"
            @click="addTags"
          >
            Add Selected Tags
          </UiButton>
        </div>
      </template>
    </UiModal>

    <!-- Title Change Confirmation Modal -->
    <UiModal
      v-model="showTitleConfirmModal"
      title="Confirm Title Change"
      @close="cancelTitleConfirm"
    >
      <div class="space-y-4">
        <p class="text-concrete-700">
          Are you sure you want to change the publication title?
        </p>
        <div class="bg-concrete-100 border border-concrete-200 p-4 space-y-2">
          <div>
            <span class="text-xs font-mono uppercase text-concrete-500">Current Title:</span>
            <p class="text-concrete-700 font-medium">{{ publication?.title || publication?.filename }}</p>
          </div>
          <div>
            <span class="text-xs font-mono uppercase text-concrete-500">New Title:</span>
            <p class="text-concrete-900 font-bold">{{ editedTitle }}</p>
          </div>
        </div>
        <p class="text-sm text-concrete-500">
          This change will be logged in the publication's activity history.
        </p>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3">
          <UiButton variant="ghost" :disabled="isSavingTitle" @click="cancelTitleConfirm">
            Cancel
          </UiButton>
          <UiButton
            variant="primary"
            :loading="isSavingTitle"
            @click="confirmTitleChange"
          >
            Confirm Change
          </UiButton>
        </div>
      </template>
    </UiModal>
  </div>
</template>