/**
 * Comments API service
 */
import { useApiService } from './api'

export function useCommentsService() {
  const api = useApiService()

  /**
   * Get comments for a publication
   */
  async function getComments(publicationId) {
    return api.get(`/publications/${publicationId}/comments`)
  }

  /**
   * Add a comment to a publication
   */
  async function addComment(publicationId, text) {
    return api.post(`/publications/${publicationId}/comments`, { text })
  }

  /**
   * Delete a comment
   */
  async function deleteComment(publicationId, commentId) {
    return api.del(`/publications/${publicationId}/comments/${commentId}`)
  }

  /**
   * Toggle comment visibility (Responsible/Admin only)
   */
  async function setVisibility(publicationId, commentId, visible) {
    return api.patch(`/publications/${publicationId}/comments/${commentId}/visibility`, { visible })
  }

  return {
    getComments,
    addComment,
    deleteComment,
    setVisibility
  }
}
