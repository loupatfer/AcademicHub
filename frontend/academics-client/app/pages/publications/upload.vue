<script setup>
import { usePublicationsService } from "~/services/publications";
import { useAuth } from "~/composables/useAuth";
import { useToast } from "~/composables/useToast";

definePageMeta({
  middleware: "auth",
});

const router = useRouter();
const publicationsService = usePublicationsService();
const toast = useToast();
const { isAuthenticated, username } = useAuth();

// State
const selectedFile = ref(null);
const title = ref("");
const selectedTags = ref([]);
const selectedCoAuthors = ref([]);
const isConfidential = ref(false);
const isUploading = ref(false);
const uploadProgress = ref(0);
const uploadError = ref("");

// File validation
const maxFileSize = 50 * 1024 * 1024; // 50MB
const allowedTypes = [".pdf", ".zip"];

// Handle file selection
const handleFileSelect = (file) => {
  uploadError.value = "";

  // Validate file type
  const ext = "." + file.name.split(".").pop().toLowerCase();
  if (!allowedTypes.includes(ext)) {
    uploadError.value = `Invalid file type. Allowed: ${allowedTypes.join(", ")}`;
    return;
  }

  // Validate file size
  if (file.size > maxFileSize) {
    uploadError.value = `File too large. Maximum size is ${maxFileSize / 1024 / 1024}MB`;
    return;
  }

  selectedFile.value = file;
};

// Handle file upload errors from component
const handleFileError = (errors) => {
  uploadError.value = errors.join(", ");
};

// Remove selected file
const removeFile = () => {
  selectedFile.value = null;
  uploadError.value = "";
};

// Format file size
const formatSize = (bytes) => {
  if (bytes === 0) return "0 Bytes";
  const k = 1024;
  const sizes = ["Bytes", "KB", "MB", "GB"];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + " " + sizes[i];
};

// Get file extension
const fileExtension = computed(() => {
  if (!selectedFile.value) return "";
  return selectedFile.value.name.split(".").pop().toLowerCase();
});

// Submit upload
const submitUpload = async () => {
  if (!selectedFile.value) {
    toast.error("Please select a file");
    return;
  }

  isUploading.value = true;
  uploadProgress.value = 0;
  uploadError.value = "";

  try {
    const tagIds = selectedTags.value.map((t) => t.id);
    const coAuthorUsernames = selectedCoAuthors.value.map((u) => u.username);
    const result = await publicationsService.uploadPublication(
      selectedFile.value,
      tagIds,
      isConfidential.value,
      title.value,
      coAuthorUsernames,
    );

    toast.success("Publication uploaded successfully!");

    // Navigate to the new publication
    if (result && result.id) {
      router.push(`/publications/${result.id}`);
    } else {
      router.push("/publications");
    }
  } catch (error) {
    console.error("Upload failed:", error);
    uploadError.value =
      error.data?.message || "Failed to upload publication. Please try again.";
    toast.error("Upload failed");
  } finally {
    isUploading.value = false;
  }
};

// Breadcrumbs
const breadcrumbs = [
  { label: "Publications", to: "/publications" },
  { label: "Upload" },
];
</script>

<template>
  <div class="container-brutal py-8">
    <LayoutPageHeader
      title="Upload Publication"
      subtitle="Share your research with the community"
      :breadcrumbs="breadcrumbs"
    />

    <div class="max-w-2xl mx-auto">
      <UiCard elevated>
        <form @submit.prevent="submitUpload" class="space-y-8">
          <!-- Error Alert -->
          <UiAlert
            v-if="uploadError"
            variant="danger"
            dismissible
            @dismiss="uploadError = ''"
          >
            {{ uploadError }}
          </UiAlert>

          <!-- Title (Optional) -->
          <div>
            <label class="form-label">Title (Optional)</label>
            <p class="text-sm text-concrete-500 mb-2">
              Give your publication a clear, descriptive title. If left empty,
              the filename will be used.
            </p>
            <UiInput
              v-model="title"
              type="text"
              placeholder="e.g. Advanced Machine Learning Techniques"
            />
          </div>

          <!-- File Upload Zone -->
          <div>
            <label class="form-label">Publication File</label>

            <!-- Selected File Preview -->
            <div v-if="selectedFile" class="border-2 border-concrete-400 p-4">
              <div class="flex items-center gap-4">
                <!-- File Icon -->
                <div
                  class="flex-shrink-0 w-12 h-12 bg-concrete-200 flex items-center justify-center border-2 border-concrete-300"
                >
                  <svg
                    v-if="fileExtension === 'pdf'"
                    class="w-6 h-6 text-rust-600"
                    fill="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path
                      d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8l-6-6zm-1 2l5 5h-5V4z"
                    />
                  </svg>
                  <svg
                    v-else
                    class="w-6 h-6 text-concrete-500"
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
                </div>

                <!-- File Info -->
                <div class="flex-1 min-w-0">
                  <p class="font-mono font-bold text-concrete-900 truncate">
                    {{ selectedFile.name }}
                  </p>
                  <p class="text-sm text-concrete-500">
                    {{ formatSize(selectedFile.size) }} &middot;
                    {{ fileExtension.toUpperCase() }}
                  </p>
                </div>

                <!-- Remove Button -->
                <button
                  type="button"
                  class="p-2 text-concrete-500 hover:text-danger transition-colors"
                  @click="removeFile"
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
                      d="M6 18L18 6M6 6l12 12"
                    />
                  </svg>
                </button>
              </div>
            </div>

            <!-- Upload Zone -->
            <UiFileUpload
              v-else
              :accept="allowedTypes.join(',')"
              :max-size="maxFileSize"
              @select="handleFileSelect"
              @error="handleFileError"
            >
              <template #title>Drop your file here or click to browse</template>
              <template #description>
                Supported formats: PDF and ZIP (max 50MB)
              </template>
            </UiFileUpload>
          </div>

          <!-- Tags Selection -->
          <div>
            <label class="form-label">Tags (Optional)</label>
            <p class="text-sm text-concrete-500 mb-2">
              Add tags to help others discover your publication
            </p>
            <PublicationsTagSelector
              v-model="selectedTags"
              placeholder="Search and select tags..."
              :max-tags="10"
            />
          </div>

          <!-- Co-Authors Selection -->
          <div>
            <label class="form-label">Co-Authors (Optional)</label>
            <p class="text-sm text-concrete-500 mb-2">
              Add collaborators who can also manage this publication
            </p>
            <PublicationsCollaboratorSearch
              v-model="selectedCoAuthors"
              placeholder="Search users by name or username..."
              :exclude-usernames="username ? [username] : []"
              :max-collaborators="10"
            />
          </div>

          <!-- Confidential Option -->
          <div
            class="flex items-center gap-3 p-4 border-2 border-concrete-300 bg-concrete-50"
          >
            <input
              id="confidential"
              v-model="isConfidential"
              type="checkbox"
              class="w-5 h-5 border-2 border-concrete-400 accent-rust-500"
            />
            <div>
              <label
                for="confidential"
                class="font-mono text-sm font-bold uppercase cursor-pointer"
              >
                Make Confidential
              </label>
              <p class="text-sm text-concrete-500">
                Only authenticated users will be able to view this publication
              </p>
            </div>
          </div>

          <!-- Upload Progress -->
          <div v-if="isUploading" class="space-y-2">
            <div class="flex items-center justify-between text-sm">
              <span class="font-mono uppercase text-concrete-600"
                >Uploading...</span
              >
              <span class="font-mono text-concrete-600"
                >{{ uploadProgress }}%</span
              >
            </div>
            <div class="h-2 bg-concrete-200 border border-concrete-300">
              <div
                class="h-full bg-rust-500 transition-all duration-300"
                :style="{ width: `${uploadProgress}%` }"
              ></div>
            </div>
          </div>

          <!-- Actions -->
          <div
            class="flex items-center justify-between pt-6 border-t-2 border-concrete-200"
          >
            <NuxtLink to="/publications" class="btn-ghost no-underline">
              Cancel
            </NuxtLink>

            <UiButton
              type="submit"
              variant="primary"
              :loading="isUploading"
              :disabled="!selectedFile || isUploading"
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
                  d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12"
                />
              </svg>
              Upload Publication
            </UiButton>
          </div>
        </form>
      </UiCard>

      <!-- Guidelines -->
      <div class="mt-8 p-6 bg-concrete-200 border-2 border-concrete-300">
        <h3
          class="font-mono text-sm font-bold uppercase text-concrete-700 mb-4"
        >
          Upload Guidelines
        </h3>
        <ul class="space-y-2 text-sm text-concrete-600">
          <li class="flex items-start gap-2">
            <svg
              class="w-5 h-5 text-success flex-shrink-0 mt-0.5"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M5 13l4 4L19 7"
              />
            </svg>
            Ensure you have the rights to share this publication
          </li>
          <li class="flex items-start gap-2">
            <svg
              class="w-5 h-5 text-success flex-shrink-0 mt-0.5"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M5 13l4 4L19 7"
              />
            </svg>
            Use descriptive filenames for better discoverability
          </li>
          <li class="flex items-start gap-2">
            <svg
              class="w-5 h-5 text-success flex-shrink-0 mt-0.5"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M5 13l4 4L19 7"
              />
            </svg>
            Add relevant tags to help categorize your work
          </li>
          <li class="flex items-start gap-2">
            <svg
              class="w-5 h-5 text-success flex-shrink-0 mt-0.5"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M5 13l4 4L19 7"
              />
            </svg>
            PDF format is recommended for best compatibility
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>
