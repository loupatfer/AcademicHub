/**
 * Tags API service
 */
import { useApiService } from './api'

export function useTagsService() {
  const api = useApiService()

  /**
   * Get all tags (public endpoint)
   * @param {string} q - Optional search query
   */
  async function getTags(q = '') {
    return api.get('/tags', q ? { q } : {})
  }

  /**
   * Get all available scientific areas
   * @returns {Promise<Array<{name: string, displayName: string}>>}
   */
  async function getScientificAreas() {
    return api.get('/tags/scientific-areas')
  }

  /**
   * Create a new tag (Admin only)
   * @param {string} name - Tag name
   * @param {string} scientificArea - Scientific area display name (required)
   */
  async function createTag(name, scientificArea) {
    return api.post('/tags', { name, scientificArea })
  }

  /**
   * Delete a tag (Admin only)
   */
  async function deleteTag(id) {
    return api.del(`/tags/${id}`)
  }

  /**
   * Search tags by name
   */
  async function searchTags(query) {
    return api.get('/tags', { q: query })
  }

  return {
    getTags,
    getScientificAreas,
    createTag,
    deleteTag,
    searchTags
  }
}
