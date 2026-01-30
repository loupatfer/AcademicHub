<script setup>
import { useUsersService } from "~/services/users";

const props = defineProps({
  modelValue: {
    type: Array,
    default: () => [],
  },
  placeholder: {
    type: String,
    default: "Search users by name or username...",
  },
  disabled: {
    type: Boolean,
    default: false,
  },
  maxCollaborators: {
    type: Number,
    default: 10,
  },
  excludeUsernames: {
    type: Array,
    default: () => [],
  },
});

const emit = defineEmits(["update:modelValue"]);

const usersService = useUsersService();

const searchQuery = ref("");
const isOpen = ref(false);
const isLoading = ref(false);
const searchResults = ref([]);
const inputRef = ref(null);

// Debounce timer
let searchTimeout = null;

// Watch search query and debounce API calls
watch(searchQuery, (query) => {
  if (searchTimeout) {
    clearTimeout(searchTimeout);
  }

  if (!query || query.trim().length < 2) {
    searchResults.value = [];
    return;
  }

  isLoading.value = true;
  searchTimeout = setTimeout(async () => {
    await searchUsers(query);
  }, 300);
});

// Search users from API
const searchUsers = async (query) => {
  try {
    const results = await usersService.searchUsers(query, 10);
    searchResults.value = results || [];
  } catch (error) {
    console.error("Failed to search users:", error);
    searchResults.value = [];
  } finally {
    isLoading.value = false;
  }
};

// Filter out already selected users and excluded usernames
const filteredResults = computed(() => {
  const selectedUsernames = props.modelValue.map((u) => u.username);
  const excludedUsernames = [...props.excludeUsernames, ...selectedUsernames];

  return searchResults.value.filter(
    (user) => !excludedUsernames.includes(user.username),
  );
});

// Check if can add more collaborators
const canAddMore = computed(
  () => props.modelValue.length < props.maxCollaborators,
);

// Add collaborator
const addCollaborator = (user) => {
  if (!canAddMore.value) return;

  emit("update:modelValue", [...props.modelValue, user]);
  searchQuery.value = "";
  searchResults.value = [];
  inputRef.value?.focus();
};

// Remove collaborator
const removeCollaborator = (username) => {
  emit(
    "update:modelValue",
    props.modelValue.filter((u) => u.username !== username),
  );
};

// Handle input focus
const onFocus = () => {
  isOpen.value = true;
};

// Handle click outside
const onClickOutside = (event) => {
  if (!event.target.closest(".collaborator-search")) {
    isOpen.value = false;
  }
};

onMounted(() => {
  document.addEventListener("click", onClickOutside);
});

onUnmounted(() => {
  document.removeEventListener("click", onClickOutside);
  if (searchTimeout) {
    clearTimeout(searchTimeout);
  }
});
</script>

<template>
  <div class="collaborator-search relative">
    <!-- Selected Collaborators -->
    <div
      class="input min-h-12 flex flex-wrap items-center gap-2 cursor-text"
      :class="{ 'opacity-50 cursor-not-allowed': disabled }"
      @click="inputRef?.focus()"
    >
      <!-- Collaborator Chips -->
      <span
        v-for="user in modelValue"
        :key="user.username"
        class="inline-flex items-center gap-1 px-2 py-1 bg-concrete-200 border border-concrete-300 text-sm"
      >
        <UiAvatar :name="user.name || user.username" size="xs" />
        <span class="font-mono text-xs">{{
          user.name || user.username
        }}</span>
        <button
          v-if="!disabled"
          type="button"
          class="ml-1 text-concrete-500 hover:text-danger"
          @click.stop="removeCollaborator(user.username)"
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

      <!-- Search Input -->
      <input
        ref="inputRef"
        v-model="searchQuery"
        type="text"
        :placeholder="modelValue.length ? '' : placeholder"
        :disabled="disabled || !canAddMore"
        class="flex-1 min-w-40 bg-transparent border-none outline-none text-concrete-900 placeholder:text-concrete-500"
        @focus="onFocus"
      />
    </div>

    <!-- Dropdown -->
    <Transition
      enter-active-class="transition duration-150 ease-out"
      enter-from-class="opacity-0 -translate-y-2"
      enter-to-class="opacity-100 translate-y-0"
      leave-active-class="transition duration-100 ease-in"
      leave-from-class="opacity-100 translate-y-0"
      leave-to-class="opacity-0 -translate-y-2"
    >
      <div
        v-if="isOpen && !disabled && (searchQuery.length >= 2 || isLoading)"
        class="absolute z-50 w-full mt-1 bg-concrete-50 border-2 border-concrete-400 shadow-brutal max-h-60 overflow-auto"
      >
        <!-- Loading -->
        <div v-if="isLoading" class="p-4 text-center">
          <UiSpinner size="sm" />
        </div>

        <!-- Results List -->
        <template v-else-if="filteredResults.length">
          <button
            v-for="user in filteredResults"
            :key="user.username"
            type="button"
            class="w-full px-4 py-2 text-left hover:bg-concrete-200 transition-colors flex items-center gap-3"
            @click="addCollaborator(user)"
          >
            <UiAvatar :name="user.name || user.username" size="sm" />
            <div class="flex-1 min-w-0">
              <div class="text-sm font-medium text-concrete-900 truncate">
                {{ user.name || user.username }}
              </div>
              <div class="text-xs text-concrete-500 truncate">
                @{{ user.username }}
              </div>
            </div>
            <svg
              class="w-4 h-4 text-concrete-400 flex-shrink-0"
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
          </button>
        </template>

        <!-- No Results -->
        <div
          v-else-if="searchQuery.length >= 2"
          class="p-4 text-center text-concrete-500 text-sm"
        >
          No users found matching "{{ searchQuery }}"
        </div>

        <!-- Type More -->
        <div v-else class="p-4 text-center text-concrete-500 text-sm">
          Type at least 2 characters to search
        </div>

        <!-- Max Collaborators Warning -->
        <div
          v-if="!canAddMore"
          class="p-2 bg-concrete-200 text-center text-xs text-concrete-600"
        >
          Maximum {{ maxCollaborators }} collaborators allowed
        </div>
      </div>
    </Transition>
  </div>
</template>
