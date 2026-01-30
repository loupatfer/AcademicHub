/**
 * Authentication API service
 */
import { useAuthStore } from '~/stores/auth-store'

export function useAuthService() {
  const config = useRuntimeConfig()
  const baseUrl = config.public.apiBase
  const authStore = useAuthStore()

  /**
   * Login with username and password
   * @returns {Promise<{token: string, user: object}>}
   */
  async function login(username, password) {
    // Get token
    const token = await $fetch(`${baseUrl}/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json'
      },
      body: { username, password }
    })

    // Get user info
    const user = await $fetch(`${baseUrl}/auth/user`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json',
        Authorization: `Bearer ${token}`
      }
    })

    // Store auth data
    authStore.setAuth(token, user)

    return { token, user }
  }

  /**
   * Logout and clear stored auth data
   */
  function logout() {
    authStore.logout()
    navigateTo('/auth/login')
  }

  /**
   * Get current user info
   */
  async function getCurrentUser() {
    if (!authStore.token) {
      throw new Error('Not authenticated')
    }

    const user = await $fetch(`${baseUrl}/auth/user`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json',
        Authorization: `Bearer ${authStore.token}`
      }
    })

    authStore.setUser(user)
    return user
  }

  /**
   * Request password reset
   */
  async function forgotPassword(email) {
    await $fetch(`${baseUrl}/auth/forgot-password`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: { email }
    })
  }

  /**
   * Reset password with token
   */
  async function resetPassword(token, newPassword) {
    await $fetch(`${baseUrl}/auth/reset-password`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: { token, newPassword }
    })
  }

  /**
   * Change password for authenticated user
   * @param {string} currentPassword - The user's current password
   * @param {string} newPassword - The desired new password
   */
  async function changePassword(currentPassword, newPassword) {
    if (!authStore.token) {
      throw new Error('Not authenticated')
    }

    await $fetch(`${baseUrl}/auth/change-password`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${authStore.token}`
      },
      body: { currentPassword, newPassword }
    })
  }

  /**
   * Refresh user info from server
   */
  async function refreshUser() {
    if (!authStore.token) return null
    
    try {
      const user = await getCurrentUser()
      return user
    } catch (error) {
      if (error.status === 401) {
        authStore.logout()
      }
      throw error
    }
  }

  return {
    login,
    logout,
    getCurrentUser,
    forgotPassword,
    resetPassword,
    changePassword,
    refreshUser
  }
}
