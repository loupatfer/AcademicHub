/**
 * Authentication middleware
 * Redirects to login if user is not authenticated
 */
import { useAuthStore } from '~/stores/auth-store'

export default defineNuxtRouteMiddleware((to, from) => {
  const authStore = useAuthStore()
  
  // Initialize auth store from localStorage (client-side)
  if (import.meta.client) {
    authStore.initialize()
  }

  // Check if user is authenticated
  if (!authStore.isAuthenticated) {
    // Store the intended destination
    const redirect = to.fullPath !== '/' ? to.fullPath : undefined
    
    return navigateTo({
      path: '/auth/login',
      query: redirect ? { redirect } : undefined
    })
  }

  // Check if token is expired
  if (import.meta.client && authStore.isTokenExpired()) {
    authStore.logout()
    return navigateTo({
      path: '/auth/login',
      query: { expired: 'true' }
    })
  }
})
