/**
 * Responsible middleware
 * Restricts access to Responsible and Administrator roles
 */
import { useAuthStore } from '~/stores/auth-store'

export default defineNuxtRouteMiddleware((to, from) => {
  const authStore = useAuthStore()
  
  // Initialize auth store from localStorage (client-side)
  if (import.meta.client) {
    authStore.initialize()
  }

  // Check if user is authenticated first
  if (!authStore.isAuthenticated) {
    return navigateTo({
      path: '/auth/login',
      query: { redirect: to.fullPath }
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

  // Check if user is at least Responsible
  if (!authStore.isResponsible) {
    // Redirect to home with error
    return navigateTo('/?error=unauthorized')
  }
})
