/**
 * Admin API service
 */
import { useApiService } from './api'
import { useAuthStore } from '~/stores/auth-store'

export function useAdminService() {
  const api = useApiService()

  // ===== User Management =====

  /**
   * Get all users with pagination and filters
   * @param {object} params
   * @param {string} params.role - Filter by role
   * @param {number} params.page - Page number
   * @param {number} params.size - Page size
   */
  async function getUsers(params = {}) {
    return api.get('/admin/users', params)
  }

  /**
   * Create a new user with role
   */
  async function createUser(userData) {
    return api.post('/admin/users', userData)
  }

  /**
   * Get user details
   */
  async function getUser(username) {
    return api.get(`/admin/users/${username}`)
  }

  /**
   * Update user (name, email, role)
   */
  async function updateUser(username, userData) {
    return api.put(`/admin/users/${username}`, userData)
  }

  /**
   * Activate user account
   */
  async function activateUser(username) {
    return api.patch(`/admin/users/${username}/activate`)
  }

  /**
   * Deactivate user account
   */
  async function deactivateUser(username) {
    return api.patch(`/admin/users/${username}/deactivate`)
  }

  /**
   * Delete user permanently
   */
  async function deleteUser(username) {
    return api.del(`/admin/users/${username}`)
  }

  // ===== Audit Logs =====

  /**
   * Get audit logs with filters
   * @param {object} params
   * @param {string} params.admin - Filter by admin username
   * @param {string} params.target - Filter by target user
   * @param {string} params.action - Filter by action type
   * @param {number} params.page - Page number
   * @param {number} params.size - Page size
   */
  async function getAuditLogs(params = {}) {
    return api.get('/admin/audit-logs', params)
  }

  /**
   * Get user's activity/audit trail
   */
  async function getUserActivity(username) {
    return api.get(`/admin/users/${username}/activity`)
  }

  // ===== Statistics =====

  /**
   * Get system statistics
   */
  async function getStats() {
    return api.get('/admin/stats')
  }

  /**
   * Get extended statistics with all platform metrics
   */
  async function getExtendedStats() {
    return api.get('/admin/stats/extended')
  }

  /**
   * Get activity timeline data for charts
   * @param {object} params
   * @param {string} params.period - "7d", "30d", "12m", or "custom"
   * @param {string} params.startDate - Start date for custom period (yyyy-MM-dd)
   * @param {string} params.endDate - End date for custom period (yyyy-MM-dd)
   */
  async function getActivityTimeline(params = {}) {
    return api.get('/admin/stats/timeline', params)
  }

  /**
   * Get distribution data for pie/donut charts
   */
  async function getDistributions() {
    return api.get('/admin/stats/distributions')
  }

  /**
   * Get leaderboard data
   * @param {number} limit - Maximum items per leaderboard (default: 10)
   */
  async function getLeaderboards(limit = 10) {
    return api.get('/admin/stats/leaderboards', { limit })
  }

  /**
   * Get live activity feed
   * @param {number} limit - Maximum activity items (default: 20)
   */
  async function getLiveActivity(limit = 20) {
    return api.get('/admin/stats/live-activity', { limit })
  }

  /**
   * Generate AI insights from statistics
   */
  async function generateAIInsights() {
    return api.post('/admin/stats/ai-insights')
  }

  /**
   * Export statistics as CSV (returns blob URL)
   */
  async function exportStatsCSV() {
    const authStore = useAuthStore()
    const response = await fetch(api.baseUrl + '/admin/stats/export', {
      headers: {
        'Authorization': `Bearer ${authStore.token}`,
      },
    })
    if (!response.ok) {
      throw new Error('Failed to export statistics')
    }
    return response.text()
  }

  return {
    // User Management
    getUsers,
    createUser,
    getUser,
    updateUser,
    activateUser,
    deactivateUser,
    deleteUser,
    
    // Audit Logs
    getAuditLogs,
    getUserActivity,
    
    // Statistics
    getStats,
    getExtendedStats,
    getActivityTimeline,
    getDistributions,
    getLeaderboards,
    getLiveActivity,
    generateAIInsights,
    exportStatsCSV,
  }
}
