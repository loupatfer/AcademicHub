<script setup>
const props = defineProps({
  insights: {
    type: String,
    default: null,
  },
  generatedAt: {
    type: String,
    default: null,
  },
  loading: {
    type: Boolean,
    default: false,
  },
  error: {
    type: String,
    default: null,
  },
})

const emit = defineEmits(['generate'])

const formattedTime = computed(() => {
  if (!props.generatedAt) return null
  const date = new Date(props.generatedAt)
  return date.toLocaleString()
})

// Format the insights text with better readability
const formattedInsights = computed(() => {
  if (!props.insights) return ''
  return props.insights
    // Add line breaks for better readability
    .replace(/(\d+\.)/g, '\n$1')
    // Clean up multiple line breaks
    .replace(/\n{3,}/g, '\n\n')
    .trim()
})
</script>

<template>
  <div class="card border-2 border-concrete-300">
    <!-- Header -->
    <div class="flex items-center justify-between p-4 border-b-2 border-concrete-200 bg-concrete-100">
      <div class="flex items-center gap-2">
        <!-- AI Icon -->
        <svg class="w-5 h-5 text-rust-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                d="M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17h14a2 2 0 002-2V5a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
        </svg>
        <h3 class="font-mono font-bold text-sm uppercase tracking-wide text-concrete-700">
          AI Insights
        </h3>
      </div>
      
      <button
        type="button"
        class="btn-secondary text-sm flex items-center gap-2"
        :disabled="loading"
        @click="emit('generate')"
      >
        <svg 
          v-if="loading" 
          class="w-4 h-4 animate-spin" 
          fill="none" 
          stroke="currentColor" 
          viewBox="0 0 24 24"
        >
          <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
          <path class="opacity-75" fill="currentColor" 
                d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
        </svg>
        <svg 
          v-else 
          class="w-4 h-4" 
          fill="none" 
          stroke="currentColor" 
          viewBox="0 0 24 24"
        >
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
        </svg>
        {{ loading ? 'Generating...' : 'Generate' }}
      </button>
    </div>

    <!-- Content -->
    <div class="p-4">
      <!-- Loading state -->
      <div v-if="loading" class="space-y-3 animate-pulse">
        <div class="h-4 bg-concrete-200 rounded w-full"></div>
        <div class="h-4 bg-concrete-200 rounded w-5/6"></div>
        <div class="h-4 bg-concrete-200 rounded w-4/6"></div>
        <div class="h-4 bg-concrete-200 rounded w-full"></div>
        <div class="h-4 bg-concrete-200 rounded w-3/4"></div>
      </div>

      <!-- Error state -->
      <div v-else-if="error" class="flex items-start gap-3 text-red-600">
        <svg class="w-5 h-5 flex-shrink-0 mt-0.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
        <div>
          <p class="font-mono text-sm font-medium">Unable to generate insights</p>
          <p class="text-sm mt-1">{{ error }}</p>
        </div>
      </div>

      <!-- Empty state -->
      <div v-else-if="!insights" class="text-center py-6">
        <svg class="w-12 h-12 text-concrete-300 mx-auto mb-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                d="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z" />
        </svg>
        <p class="text-concrete-500 font-mono text-sm">
          Click "Generate" to get AI-powered insights
        </p>
        <p class="text-concrete-400 text-xs mt-1">
          Powered by Ollama (llama3.2)
        </p>
      </div>

      <!-- Insights content -->
      <div v-else>
        <div class="prose prose-sm max-w-none font-mono text-concrete-700 whitespace-pre-line">
          {{ formattedInsights }}
        </div>
        
        <!-- Generation timestamp -->
        <div v-if="formattedTime" class="mt-4 pt-3 border-t border-concrete-200">
          <p class="text-xs text-concrete-400 font-mono">
            Generated: {{ formattedTime }}
          </p>
        </div>
      </div>
    </div>
  </div>
</template>
