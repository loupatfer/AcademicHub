<script setup>
const props = defineProps({
  currentPage: {
    type: Number,
    required: true
  },
  totalPages: {
    type: Number,
    required: true
  },
  maxVisible: {
    type: Number,
    default: 5
  }
})

const emit = defineEmits(['update:currentPage'])

const pages = computed(() => {
  const current = props.currentPage
  const total = props.totalPages
  const max = props.maxVisible
  
  if (total <= max) {
    return Array.from({ length: total }, (_, i) => i + 1)
  }
  
  const half = Math.floor(max / 2)
  let start = Math.max(1, current - half)
  let end = Math.min(total, start + max - 1)
  
  if (end - start + 1 < max) {
    start = Math.max(1, end - max + 1)
  }
  
  const result = []
  
  if (start > 1) {
    result.push(1)
    if (start > 2) result.push('...')
  }
  
  for (let i = start; i <= end; i++) {
    if (i !== 1 && i !== total) {
      result.push(i)
    }
  }
  
  if (end < total) {
    if (end < total - 1) result.push('...')
    result.push(total)
  }
  
  return result
})

const goToPage = (page) => {
  if (typeof page === 'number' && page >= 1 && page <= props.totalPages) {
    emit('update:currentPage', page)
  }
}

const prevPage = () => {
  if (props.currentPage > 1) {
    emit('update:currentPage', props.currentPage - 1)
  }
}

const nextPage = () => {
  if (props.currentPage < props.totalPages) {
    emit('update:currentPage', props.currentPage + 1)
  }
}
</script>

<template>
  <nav v-if="totalPages > 1" class="pagination" aria-label="Pagination">
    <button
      type="button"
      class="pagination-btn"
      :disabled="currentPage === 1"
      @click="prevPage"
    >
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="square" stroke-width="2" d="M15 19l-7-7 7-7" />
      </svg>
    </button>
    
    <template v-for="(page, index) in pages" :key="index">
      <span v-if="page === '...'" class="px-2 text-concrete-500">...</span>
      <button
        v-else
        type="button"
        :class="[
          'pagination-btn',
          { 'pagination-btn-active': page === currentPage }
        ]"
        @click="goToPage(page)"
      >
        {{ page }}
      </button>
    </template>
    
    <button
      type="button"
      class="pagination-btn"
      :disabled="currentPage === totalPages"
      @click="nextPage"
    >
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="square" stroke-width="2" d="M9 5l7 7-7 7" />
      </svg>
    </button>
  </nav>
</template>
