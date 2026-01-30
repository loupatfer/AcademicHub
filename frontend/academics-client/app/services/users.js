/**
 * Users API service (for Responsible/Admin)
 */
import { useApiService } from './api'

export function useUsersService() {
  const api = useApiService()

  /**
   * Get all collaborators
   */
  async function getUsers() {
    return api.get('/users')
  }

  /**
   * Create a new collaborator
   */
  async function createUser(userData) {
    return api.post('/users', userData)
  }

  /**
   * Get collaborator by username
   */
  async function getUser(username) {
    return api.get(`/users/${username}`)
  }

  /**
   * Update collaborator
   */
  async function updateUser(username, userData) {
    return api.put(`/users/${username}/edit`, userData)
  }

  /**
   * Get collaborator's publications
   */
  async function getUserPublications(username) {
    return api.get(`/users/${username}/publication`)
  }

/**
   * Send email to collaborator
   */
  async function sendEmail(username, subject, body) {
    return api.post(`/users/${username}/email`, { subject, body })
  }

  /**
   * Get user activity history
   * @param {string} username - The username
   * @param {object} params - Query params: type (UPLOAD|COMMENT|RATING|ACTION), page, size
   */
  async function getUserActivity(username, params = {}) {
    return api.get(`/users/${username}/activity`, params)
  }

  /**
   * Get user activity statistics (counts by type)
   * @param {string} username - The username
   */
  async function getUserActivityStats(username) {
    return api.get(`/users/${username}/activity/stats`)
  }

  /**
   * Search for users by username or name
   * Used for finding collaborators to add as co-authors
   * @param {string} query - Search string
   * @param {number} limit - Maximum results (default 10)
   * @returns {Promise<Array<{username: string, name: string}>>}
   */
  async function searchUsers(query, limit = 10) {
    if (!query || query.trim().length === 0) {
      return []
    }
    return api.get('/users/search', { q: query.trim(), limit })
  }

  return {
    getUsers,
    createUser,
    getUser,
    updateUser,
    getUserPublications,
    sendEmail,
    getUserActivity,
    getUserActivityStats,
    searchUsers
  }
}
