<script setup>
import { useAuth } from '~/composables/useAuth'
import { useToast } from '~/composables/useToast'
import { useCommentsService } from '~/services/comments'

const props = defineProps({
  publicationId: {
    type: [Number, String],
    required: true
  },
  comments: {
    type: Array,
    default: () => []
  },
  disabled: {
    type: Boolean,
    default: false
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['refresh', 'add', 'delete'])

const { isAuthenticated, username, isResponsible } = useAuth()
const toast = useToast()
const commentsService = useCommentsService()

const newComment = ref('')
const isSubmitting = ref(false)
const deletingId = ref(null)

// Format date
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// Check if user can delete a comment
const canDelete = (comment) => {
  return comment.authorUsername === username.value || isResponsible.value
}

// Check if user can toggle visibility
const canToggleVisibility = computed(() => isResponsible.value)

// Submit new comment
const submitComment = async () => {
  if (!newComment.value.trim() || isSubmitting.value) return

  isSubmitting.value = true
  try {
    await commentsService.addComment(props.publicationId, newComment.value.trim())
    newComment.value = ''
    toast.success('Comment added')
    emit('add')
    emit('refresh')
  } catch (error) {
    console.error('Failed to add comment:', error)
    toast.error('Failed to add comment')
  } finally {
    isSubmitting.value = false
  }
}

// Delete comment
const deleteComment = async (commentId) => {
  if (deletingId.value) return

  deletingId.value = commentId
  try {
    await commentsService.deleteComment(props.publicationId, commentId)
    toast.success('Comment deleted')
    emit('delete', commentId)
    emit('refresh')
  } catch (error) {
    console.error('Failed to delete comment:', error)
    toast.error('Failed to delete comment')
  } finally {
    deletingId.value = null
  }
}

// Toggle comment visibility
const toggleVisibility = async (comment) => {
  try {
    await commentsService.setVisibility(props.publicationId, comment.id, !comment.visible)
    toast.success(comment.visible ? 'Comment hidden' : 'Comment visible')
    emit('refresh')
  } catch (error) {
    console.error('Failed to toggle visibility:', error)
    toast.error('Failed to update comment visibility')
  }
}
</script>

<template>
  <div class="space-y-6">
    <!-- Add Comment Form -->
    <div v-if="isAuthenticated && !disabled" class="card">
      <h4 class="font-mono text-sm font-bold uppercase mb-4">Add Comment</h4>
      <form @submit.prevent="submitComment" class="space-y-4">
        <UiTextArea
          v-model="newComment"
          placeholder="Write your comment..."
          :rows="3"
          :disabled="isSubmitting"
        />
        <div class="flex justify-end">
          <UiButton
            type="submit"
            variant="primary"
            size="sm"
            :loading="isSubmitting"
            :disabled="!newComment.trim() || isSubmitting"
          >
            Post Comment
          </UiButton>
        </div>
      </form>
    </div>

    <!-- Comments Disabled Notice -->
    <UiAlert v-else-if="disabled && isAuthenticated" variant="info">
      Comments are disabled for this publication.
    </UiAlert>

    <!-- Login Prompt -->
    <div v-else-if="!isAuthenticated" class="card bg-concrete-200 text-center">
      <p class="text-concrete-600 mb-4">Sign in to leave a comment</p>
      <NuxtLink to="/auth/login" class="btn-secondary no-underline">
        Sign In
      </NuxtLink>
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="flex justify-center py-8">
      <UiSpinner size="lg" />
    </div>

    <!-- Comments List -->
    <div v-else-if="comments.length" class="space-y-4">
      <h4 class="font-mono text-sm font-bold uppercase text-concrete-600">
        {{ comments.length }} Comment{{ comments.length !== 1 ? 's' : '' }}
      </h4>

      <div 
        v-for="comment in comments" 
        :key="comment.id"
        :class="[
          'card !p-4',
          { 'opacity-50 border-dashed': !comment.visible }
        ]"
      >
        <div class="flex items-start gap-3">
          <UiAvatar :name="comment.authorName || comment.authorUsername" size="sm" />
          
          <div class="flex-1 min-w-0">
            <div class="flex items-center gap-2 mb-1">
              <span class="font-mono text-sm font-bold">
                {{ comment.authorName || comment.authorUsername }}
              </span>
              <span class="text-xs text-concrete-500">
                {{ formatDate(comment.createdAt) }}
              </span>
              <UiBadge v-if="!comment.visible" variant="warning" class="!py-0 !text-xs">
                Hidden
              </UiBadge>
            </div>
            
            <p class="text-concrete-700 whitespace-pre-wrap">{{ comment.text }}</p>
          </div>

          <!-- Actions -->
          <div class="flex items-center gap-1">
            <!-- Toggle Visibility -->
            <button
              v-if="canToggleVisibility"
              type="button"
              class="p-1 text-concrete-400 hover:text-concrete-700 transition-colors"
              :title="comment.visible ? 'Hide comment' : 'Show comment'"
              @click="toggleVisibility(comment)"
            >
              <svg v-if="comment.visible" class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21" />
              </svg>
              <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
              </svg>
            </button>

            <!-- Delete -->
            <button
              v-if="canDelete(comment)"
              type="button"
              class="p-1 text-concrete-400 hover:text-danger transition-colors"
              title="Delete comment"
              :disabled="deletingId === comment.id"
              @click="deleteComment(comment.id)"
            >
              <UiSpinner v-if="deletingId === comment.id" size="sm" />
              <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Empty State -->
    <div v-else class="empty-state">
      <svg class="empty-state-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
      </svg>
      <p class="empty-state-title">No comments yet</p>
      <p class="empty-state-text">Be the first to comment on this publication</p>
    </div>
  </div>
</template>
