<script setup>
import { usePublicationsService } from '~/services/publications'
import { useToast } from '~/composables/useToast'

const props = defineProps({
  publicationId: {
    type: [Number, String],
    required: true
  },
  summaryAI: {
    type: String,
    default: null
  },
  canGenerate: {
    type: Boolean,
    default: false
  },
  canEdit: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:summaryAI', 'refresh'])

const publicationsService = usePublicationsService()
const toast = useToast()

// State
const localSummary = ref(props.summaryAI || '')
const isGenerating = ref(false)
const isEditing = ref(false)
const isSaving = ref(false)
const editedSummary = ref('')
const pollInterval = ref(null)
const pollCount = ref(0)
const MAX_POLL_COUNT = 60 // Max 3 minutes of polling (60 * 3 seconds)

// Watch for prop changes
watch(() => props.summaryAI, (newValue) => {
  localSummary.value = newValue || ''
})

// Computed
const hasSummary = computed(() => {
  return localSummary.value && localSummary.value.trim() !== ''
})

// Generate AI summary
const generateSummary = async () => {
  isGenerating.value = true
  pollCount.value = 0

  try {
    await publicationsService.generateAISummary(props.publicationId)
    toast.info('AI summary generation started. This may take a moment...')
    startPolling()
  } catch (error) {
    console.error('Failed to start AI summary generation:', error)
    isGenerating.value = false

    if (error.status === 403) {
      toast.error('You do not have permission to generate summaries for this publication')
    } else {
      toast.error('Failed to start AI summary generation')
    }
  }
}

// Poll for summary status
const startPolling = () => {
  // Clear any existing interval
  if (pollInterval.value) {
    clearInterval(pollInterval.value)
  }

  pollInterval.value = setInterval(async () => {
    pollCount.value++

    // Stop polling after max attempts
    if (pollCount.value >= MAX_POLL_COUNT) {
      stopPolling()
      toast.warning('Summary generation is taking longer than expected. Please refresh the page later.')
      return
    }

    try {
      const response = await publicationsService.getAISummaryStatus(props.publicationId)

      if (response.status === 'COMPLETED' && response.summary) {
        localSummary.value = response.summary
        emit('update:summaryAI', response.summary)
        emit('refresh')
        stopPolling()
        toast.success('AI summary generated successfully!')
      }
    } catch (error) {
      console.error('Error polling summary status:', error)
      // Continue polling on error, might be temporary
    }
  }, 3000) // Poll every 3 seconds
}

// Stop polling
const stopPolling = () => {
  if (pollInterval.value) {
    clearInterval(pollInterval.value)
    pollInterval.value = null
  }
  isGenerating.value = false
  pollCount.value = 0
}

// Start editing
const startEdit = () => {
  editedSummary.value = localSummary.value
  isEditing.value = true
}

// Cancel editing
const cancelEdit = () => {
  isEditing.value = false
  editedSummary.value = ''
}

// Save edited summary
const saveEdit = async () => {
  if (!editedSummary.value.trim()) {
    toast.warning('Summary cannot be empty')
    return
  }

  isSaving.value = true

  try {
    await publicationsService.updateAISummary(props.publicationId, editedSummary.value)
    localSummary.value = editedSummary.value
    emit('update:summaryAI', editedSummary.value)
    isEditing.value = false
    toast.success('AI summary updated successfully')
  } catch (error) {
    console.error('Failed to update AI summary:', error)

    if (error.status === 403) {
      toast.error('You do not have permission to edit this summary')
    } else {
      toast.error('Failed to update AI summary')
    }
  } finally {
    isSaving.value = false
  }
}

// Cleanup on unmount
onUnmounted(() => {
  stopPolling()
})
</script>

<template>
  <UiCard>
    <div class="flex items-center justify-between mb-4">
      <h3 class="font-mono text-sm font-bold uppercase text-concrete-600 flex items-center gap-2">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z" />
        </svg>
        AI Summary
      </h3>

      <!-- Actions for authorized users -->
      <div v-if="!isGenerating && !isEditing" class="flex gap-2">
        <!-- Edit button -->
        <button
          v-if="canEdit && hasSummary"
          type="button"
          class="text-sm text-concrete-600 hover:text-primary flex items-center gap-1 transition-colors"
          @click="startEdit"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
          </svg>
          Edit
        </button>

        <!-- Regenerate button -->
        <button
          v-if="canGenerate && hasSummary"
          type="button"
          class="text-sm text-concrete-600 hover:text-primary flex items-center gap-1 transition-colors"
          @click="generateSummary"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
          </svg>
          Regenerate
        </button>
      </div>
    </div>

    <!-- Generating State -->
    <div v-if="isGenerating" class="flex flex-col items-center justify-center py-8 text-center">
      <UiSpinner size="lg" class="mb-4" />
      <p class="text-concrete-700 font-medium mb-2">AI is analyzing the document...</p>
      <p class="text-sm text-concrete-500">This may take a minute. Please wait.</p>
    </div>

    <!-- Editing State -->
    <div v-else-if="isEditing" class="space-y-4">
      <UiTextArea
        v-model="editedSummary"
        :rows="6"
        placeholder="Enter the summary..."
        class="w-full"
      />
      <div class="flex justify-end gap-3">
        <UiButton
          variant="secondary"
          size="sm"
          :disabled="isSaving"
          @click="cancelEdit"
        >
          Cancel
        </UiButton>
        <UiButton
          variant="primary"
          size="sm"
          :loading="isSaving"
          :disabled="isSaving"
          @click="saveEdit"
        >
          Save Summary
        </UiButton>
      </div>
    </div>

    <!-- Has Summary -->
    <div v-else-if="hasSummary" class="prose prose-sm max-w-none">
      <p class="text-concrete-700 whitespace-pre-wrap leading-relaxed">{{ localSummary }}</p>
    </div>

    <!-- No Summary - Can Generate -->
    <div v-else-if="canGenerate" class="text-center py-6">
      <div class="w-16 h-16 mx-auto mb-4 bg-concrete-100 rounded-full flex items-center justify-center">
        <svg class="w-8 h-8 text-concrete-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z" />
        </svg>
      </div>
      <p class="text-concrete-600 mb-4">No AI summary has been generated yet.</p>
      <UiButton
        variant="primary"
        @click="generateSummary"
      >
        <svg class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z" />
        </svg>
        Generate AI Summary
      </UiButton>
    </div>

    <!-- No Summary - Cannot Generate -->
    <div v-else class="text-center py-6">
      <div class="w-16 h-16 mx-auto mb-4 bg-concrete-100 rounded-full flex items-center justify-center">
        <svg class="w-8 h-8 text-concrete-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z" />
        </svg>
      </div>
      <p class="text-concrete-500">No AI summary available for this publication.</p>
    </div>
  </UiCard>
</template>
