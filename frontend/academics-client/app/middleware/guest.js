/**
 * Guest middleware
 * Redirects authenticated users away from auth pages
 */
import { useAuthStore } from '~/stores/auth-store'

export default defineNuxtRouteMiddleware((to, from) => {
  const authStore = useAuthStore()
  
  // Initialize auth store from localStorage (client-side)
  if (import.meta.client) {
    authStore.initialize()
  }

  // If user is authenticated, redirect to home or intended page
  if (authStore.isAuthenticated) {
    const redirect = to.query.redirect
    return navigateTo(redirect || '/')
  }
})
