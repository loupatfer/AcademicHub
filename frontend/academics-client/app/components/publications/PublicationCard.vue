<script setup>
const props = defineProps({
  publication: {
    type: Object,
    required: true,
  },
  showActions: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["click", "download"]);

// Format date
const formatDate = (dateString) => {
  if (!dateString) return "N/A";
  const date = new Date(dateString);
  return date.toLocaleDateString("en-US", {
    year: "numeric",
    month: "short",
    day: "numeric",
  });
};

// Get file extension for icon
const fileExtension = computed(() => {
  const filename = props.publication.filename || "";
  const ext = filename.split(".").pop()?.toLowerCase();
  return ext || "file";
});

const isHidden = computed(() => props.publication.visible === false);
</script>

<template>
  <article
    class="card hover:shadow-brutal transition-shadow cursor-pointer group"
    :class="{ 'opacity-60': isHidden }"
    @click="emit('click', publication)"
  >
    <div class="flex gap-4">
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
            d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8l-6-6zm-1 2l5 5h-5V4zM8.5 13a1 1 0 0 1 1-1h.5v3h-.5a1 1 0 0 1-1-1v-1zm3 0c0-.28.22-.5.5-.5s.5.22.5.5v2c0 .28-.22.5-.5.5s-.5-.22-.5-.5v-2zm3 0a1 1 0 0 1 1-1h.5a.5.5 0 0 1 0 1h-.5v.5h.5a.5.5 0 0 1 0 1h-.5V16a.5.5 0 0 1-1 0v-3z"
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

      <!-- Content -->
      <div class="flex-1 min-w-0">
        <!-- Title -->
        <h3
          class="font-mono text-lg font-bold uppercase tracking-tight text-concrete-900 group-hover:text-rust-600 transition-colors truncate"
        >
          {{ publication.title || publication.filename }}
        </h3>

        <!-- Authors -->
        <p
          v-if="publication.authors?.length"
          class="text-sm text-concrete-600 mt-1"
        >
          By
          {{ publication.authors.map((a) => a.name || a.username).join(", ") }}
        </p>

        <!-- Scientific Area Badge -->
        <span
          v-if="
            publication.scientificArea && publication.scientificArea !== 'Outro'
          "
          class="inline-block mt-2 px-2 py-0.5 text-xs font-mono uppercase bg-rust-100 text-rust-700 border border-rust-300"
        >
          {{ publication.scientificArea }}
        </span>

        <!-- Meta Info -->
        <div
          class="flex flex-wrap items-center gap-4 mt-2 text-sm text-concrete-500"
        >
          <!-- Date -->
          <span class="flex items-center gap-1">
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
                d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"
              />
            </svg>
            {{ formatDate(publication.createdAt) }}
          </span>

          <!-- Rating -->
          <span
            v-if="publication.averageRating"
            class="flex items-center gap-1"
          >
            <svg
              class="w-4 h-4 text-rust-500"
              fill="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"
              />
            </svg>
            {{ publication.averageRating.toFixed(1) }}
            <span class="text-concrete-400"
              >({{ publication.ratingCount || 0 }})</span
            >
          </span>

          <!-- Comments -->
          <span class="flex items-center gap-1">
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
                d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"
              />
            </svg>
            {{ publication.commentCount || 0 }}
          </span>

          <!-- Hidden indicator -->
          <span v-if="isHidden" class="flex items-center gap-1 text-warning">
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
                d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21"
              />
            </svg>
            Hidden
          </span>

          <!-- Confidential indicator -->
          <span
            v-if="publication.confidential"
            class="flex items-center gap-1 text-danger font-bold text-xs uppercase tracking-wider"
          >
            Confidential
          </span>
        </div>

        <!-- Tags -->
        <div v-if="publication.tags?.length" class="flex flex-wrap gap-2 mt-3">
          <span
            v-for="tag in publication.tags.slice(0, 5)"
            :key="tag.id"
            class="tag"
          >
            {{ tag.name }}
          </span>
          <span v-if="publication.tags.length > 5" class="tag bg-concrete-300">
            +{{ publication.tags.length - 5 }}
          </span>
        </div>
      </div>

      <!-- Actions -->
      <div
        v-if="showActions"
        class="flex-shrink-0 flex items-start gap-2"
        @click.stop
      >
        <button
          type="button"
          class="p-2 text-concrete-500 hover:text-concrete-900 transition-colors"
          title="Download"
          @click="emit('download', publication)"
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
              d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"
            />
          </svg>
        </button>
      </div>
    </div>
  </article>
</template>
