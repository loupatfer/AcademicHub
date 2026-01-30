/**
 * Auth composable for authentication utilities
 */
import { useAuthStore } from '~/stores/auth-store'

export function useAuth() {
  const authStore = useAuthStore()
  const config = useRuntimeConfig()
  const baseUrl = config.public.apiBase

  // Initialize auth on client side
  if (import.meta.client) {
    authStore.initialize()
  }

  // Computed properties from store
  const isAuthenticated = computed(() => authStore.isAuthenticated)
  const user = computed(() => authStore.user)
  const token = computed(() => authStore.token)
  const isAdmin = computed(() => authStore.isAdmin)
  const isResponsible = computed(() => authStore.isResponsible)
  const isCollaborator = computed(() => authStore.isCollaborator)
  const username = computed(() => authStore.username)
  const displayName = computed(() => authStore.displayName)
  const userRole = computed(() => authStore.userRole)

  /**
   * Login with credentials
   */
  async function login(usernameInput, password) {
    // Get token
    const tokenResponse = await $fetch(`${baseUrl}/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json'
      },
      body: { username: usernameInput, password }
    })

    // Get user info
    const userResponse = await $fetch(`${baseUrl}/auth/user`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json',
        Authorization: `Bearer ${tokenResponse}`
      }
    })

    // Store auth data
    authStore.setAuth(tokenResponse, userResponse)

    return { token: tokenResponse, user: userResponse }
  }

  /**
   * Logout and redirect to login
   */
  function logout(redirect = true) {
    authStore.logout()
    if (redirect) {
      navigateTo('/auth/login')
    }
  }

  /**
   * Refresh user info from server
   */
  async function refreshUser() {
    if (!authStore.token) return null

    try {
      const userResponse = await $fetch(`${baseUrl}/auth/user`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
          Accept: 'application/json',
          Authorization: `Bearer ${authStore.token}`
        }
      })

      authStore.setUser(userResponse)
      return userResponse
    } catch (error) {
      if (error.status === 401) {
        logout()
      }
      throw error
    }
  }

  /**
   * Check if user has a specific role or higher
   */
  function hasRole(role) {
    return authStore.hasRole(role)
  }

  /**
   * Check if current user owns a resource
   */
  function isOwner(resourceUsername) {
    return authStore.username === resourceUsername
  }

  /**
   * Check if user can perform moderation actions
   */
  function canModerate() {
    return authStore.isResponsible
  }

  /**
   * Check if user can perform admin actions
   */
  function canAdmin() {
    return authStore.isAdmin
  }

  return {
    // State
    isAuthenticated,
    user,
    token,
    isAdmin,
    isResponsible,
    isCollaborator,
    username,
    displayName,
    userRole,

    // Actions
    login,
    logout,
    refreshUser,
    hasRole,
    isOwner,
    canModerate,
    canAdmin
  }
}
