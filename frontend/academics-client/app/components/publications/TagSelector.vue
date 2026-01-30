<script setup>
import { useTagsService } from '~/services/tags'

const props = defineProps({
  modelValue: {
    type: Array,
    default: () => []
  },
  excludeIds: {
    type: Array,
    default: () => []
  },
  placeholder: {
    type: String,
    default: 'Search tags...'
  },
  disabled: {
    type: Boolean,
    default: false
  },
  maxTags: {
    type: Number,
    default: 10
  }
})

const emit = defineEmits(['update:modelValue'])

const tagsService = useTagsService()

const searchQuery = ref('')
const isOpen = ref(false)
const isLoading = ref(false)
const availableTags = ref([])
const inputRef = ref(null)
const containerRef = ref(null)

// Fetch tags on mount
onMounted(async () => {
  await fetchTags()
})

// Fetch all tags
const fetchTags = async () => {
  isLoading.value = true
  try {
    availableTags.value = await tagsService.getTags()
  } catch (error) {
    console.error('Failed to fetch tags:', error)
  } finally {
    isLoading.value = false
  }
}

// Filter tags based on search and exclusions
const filteredTags = computed(() => {
  const selected = props.modelValue.map(t => t.id)
  const excluded = props.excludeIds
  const query = searchQuery.value.toLowerCase()
  
  return availableTags.value.filter(tag => {
    const matchesSearch = !query || tag.name.toLowerCase().includes(query)
    const notSelected = !selected.includes(tag.id)
    const notExcluded = !excluded.includes(tag.id)
    return matchesSearch && notSelected && notExcluded
  })
})

// Check if can add more tags
const canAddMore = computed(() => props.modelValue.length < props.maxTags)

// Add tag
const addTag = (tag) => {
  if (!canAddMore.value) return
  
  emit('update:modelValue', [...props.modelValue, tag])
  searchQuery.value = ''
  // Focus input back to allow continuous typing, but let the click-outside handle closing if needed
  inputRef.value?.focus()
}

// Remove tag
const removeTag = (tagId) => {
  emit('update:modelValue', props.modelValue.filter(t => t.id !== tagId))
}

// Handle input focus
const onFocus = () => {
  isOpen.value = true
}

// Handle click outside - more robust check using ref
const onClickOutside = (event) => {
  if (containerRef.value && !containerRef.value.contains(event.target)) {
    isOpen.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', onClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', onClickOutside)
})
</script>

<template>
  <div ref="containerRef" class="tag-selector relative">
    <!-- Selected Tags Area -->
    <div 
      class="input min-h-12 flex flex-wrap items-center gap-2 cursor-text"
      :class="{ 'opacity-50 cursor-not-allowed': disabled, 'border-concrete-900': isOpen }"
      @click="inputRef?.focus()"
    >
      <!-- Tags -->
      <span 
        v-for="tag in modelValue" 
        :key="tag.id"
        class="tag-removable"
      >
        {{ tag.name }}
        <button
          v-if="!disabled"
          type="button"
          class="ml-1 text-concrete-500 hover:text-concrete-700"
          @click.stop="removeTag(tag.id)"
        >
          <svg class="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </span>

      <!-- Input -->
      <input
        ref="inputRef"
        v-model="searchQuery"
        type="text"
        :placeholder="modelValue.length ? '' : placeholder"
        :disabled="disabled || !canAddMore"
        class="flex-1 min-w-32 bg-transparent border-none outline-none text-concrete-900 placeholder:text-concrete-500"
        @focus="onFocus"
      />
    </div>

    <!-- Dropdown List -->
    <Transition
      enter-active-class="transition duration-150 ease-out"
      enter-from-class="opacity-0 -translate-y-2"
      enter-to-class="opacity-100 translate-y-0"
      leave-active-class="transition duration-100 ease-in"
      leave-from-class="opacity-100 translate-y-0"
      leave-to-class="opacity-0 -translate-y-2"
    >
      <div 
        v-if="isOpen && !disabled" 
        class="absolute z-50 w-full mt-1 bg-concrete-50 border-2 border-concrete-400 shadow-brutal max-h-48 overflow-auto"
      >
        <!-- Loading -->
        <div v-if="isLoading" class="p-4 text-center">
          <UiSpinner size="sm" />
        </div>

        <!-- Tags List -->
        <template v-else-if="filteredTags.length">
          <button
            v-for="tag in filteredTags"
            :key="tag.id"
            type="button"
            class="w-full px-4 py-2 text-left text-sm hover:bg-concrete-200 transition-colors flex items-center justify-between"
            @click.stop="addTag(tag)"
          >
            <span>{{ tag.name }}</span>
            <svg class="w-4 h-4 text-concrete-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
            </svg>
          </button>
        </template>

        <!-- No Results -->
        <div v-else class="p-4 text-center text-concrete-500 text-sm">
          <template v-if="searchQuery">
            No tags found matching "{{ searchQuery }}"
          </template>
          <template v-else>
            No more tags available
          </template>
        </div>
      </div>
    </Transition>
  </div>
</template>