/**
 * API composable for making requests with loading and error state
 */
import { useAuthStore } from '~/stores/auth-store'

export function useApi() {
  const config = useRuntimeConfig()
  const baseUrl = config.public.apiBase
  const authStore = useAuthStore()

  const isLoading = ref(false)
  const error = ref(null)
  const data = ref(null)

  /**
   * Execute an API request with automatic loading/error handling
   */
  async function execute(requestFn) {
    isLoading.value = true
    error.value = null

    try {
      const result = await requestFn()
      data.value = result
      return result
    } catch (e) {
      error.value = parseError(e)
      throw e
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Parse error response into user-friendly message
   */
  function parseError(e) {
    if (e.status === 401) {
      return 'Your session has expired. Please log in again.'
    }
    if (e.status === 403) {
      return 'You do not have permission to perform this action.'
    }
    if (e.status === 404) {
      return 'The requested resource was not found.'
    }
    if (e.status === 409) {
      return e.data?.message || 'A conflict occurred. The resource may already exist.'
    }
    if (e.status === 400) {
      return e.data?.message || 'Invalid request. Please check your input.'
    }
    if (e.status >= 500) {
      return 'A server error occurred. Please try again later.'
    }
    return e.message || 'An unexpected error occurred.'
  }

  /**
   * Make an authenticated GET request
   */
  async function get(endpoint, params = {}) {
    return execute(async () => {
      const queryString = new URLSearchParams(
        Object.entries(params).filter(([_, v]) => v !== undefined && v !== null && v !== '')
      ).toString()
      
      const url = queryString ? `${baseUrl}${endpoint}?${queryString}` : `${baseUrl}${endpoint}`
      
      const headers = {
        'Content-Type': 'application/json',
        Accept: 'application/json'
      }
      
      if (authStore.token) {
        headers.Authorization = `Bearer ${authStore.token}`
      }

      return await $fetch(url, { method: 'GET', headers })
    })
  }

  /**
   * Make an authenticated POST request
   */
  async function post(endpoint, body = {}) {
    return execute(async () => {
      const headers = {
        'Content-Type': 'application/json',
        Accept: 'application/json'
      }
      
      if (authStore.token) {
        headers.Authorization = `Bearer ${authStore.token}`
      }

      return await $fetch(`${baseUrl}${endpoint}`, {
        method: 'POST',
        headers,
        body
      })
    })
  }

  /**
   * Make an authenticated PUT request
   */
  async function put(endpoint, body = {}) {
    return execute(async () => {
      const headers = {
        'Content-Type': 'application/json',
        Accept: 'application/json'
      }
      
      if (authStore.token) {
        headers.Authorization = `Bearer ${authStore.token}`
      }

      return await $fetch(`${baseUrl}${endpoint}`, {
        method: 'PUT',
        headers,
        body
      })
    })
  }

  /**
   * Make an authenticated PATCH request
   */
  async function patch(endpoint, body = {}) {
    return execute(async () => {
      const headers = {
        'Content-Type': 'application/json',
        Accept: 'application/json'
      }
      
      if (authStore.token) {
        headers.Authorization = `Bearer ${authStore.token}`
      }

      return await $fetch(`${baseUrl}${endpoint}`, {
        method: 'PATCH',
        headers,
        body
      })
    })
  }

  /**
   * Make an authenticated DELETE request
   */
  async function del(endpoint) {
    return execute(async () => {
      const headers = {
        'Content-Type': 'application/json',
        Accept: 'application/json'
      }
      
      if (authStore.token) {
        headers.Authorization = `Bearer ${authStore.token}`
      }

      return await $fetch(`${baseUrl}${endpoint}`, {
        method: 'DELETE',
        headers
      })
    })
  }

  /**
   * Reset state
   */
  function reset() {
    isLoading.value = false
    error.value = null
    data.value = null
  }

  return {
    isLoading,
    error,
    data,
    execute,
    get,
    post,
    put,
    patch,
    del,
    reset,
    parseError
  }
}
