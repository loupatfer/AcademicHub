/**
 * Base API service with authentication and error handling
 */
import { useAuthStore } from '~/stores/auth-store'

export function useApiService() {
  const config = useRuntimeConfig()
  const baseUrl = config.public.apiBase
  const authStore = useAuthStore()

  /**
   * Make an authenticated API request
   */
  async function request(endpoint, options = {}) {
    const url = endpoint.startsWith('http') ? endpoint : `${baseUrl}${endpoint}`
    
    const headers = {
      'Content-Type': 'application/json',
      Accept: 'application/json',
      ...options.headers
    }

    // Add auth token if available
    if (authStore.token) {
      headers.Authorization = `Bearer ${authStore.token}`
    }

    try {
      const response = await $fetch(url, {
        ...options,
        headers
      })
      return response
    } catch (error) {
      // Handle 401 - unauthorized
      if (error.status === 401) {
        authStore.logout()
        navigateTo('/auth/login')
      }
      throw error
    }
  }

  /**
   * GET request
   */
  function get(endpoint, params = {}) {
    const queryString = new URLSearchParams(
      Object.entries(params).filter(([_, v]) => v !== undefined && v !== null && v !== '')
    ).toString()
    
    const url = queryString ? `${endpoint}?${queryString}` : endpoint
    return request(url, { method: 'GET' })
  }

  /**
   * POST request
   */
  function post(endpoint, body = {}) {
    return request(endpoint, {
      method: 'POST',
      body
    })
  }

  /**
   * PUT request
   */
  function put(endpoint, body = {}) {
    return request(endpoint, {
      method: 'PUT',
      body
    })
  }

  /**
   * PATCH request
   */
  function patch(endpoint, body = {}) {
    return request(endpoint, {
      method: 'PATCH',
      body
    })
  }

  /**
   * DELETE request
   */
  function del(endpoint) {
    return request(endpoint, { method: 'DELETE' })
  }

  /**
   * Upload file with multipart form data
   */
  async function upload(endpoint, file, additionalData = {}) {
    const formData = new FormData()
    formData.append('file', file)
    
    // Add any additional form fields
    Object.entries(additionalData).forEach(([key, value]) => {
      if (Array.isArray(value)) {
        value.forEach(v => formData.append(key, v))
      } else {
        formData.append(key, value)
      }
    })

    const headers = {}
    if (authStore.token) {
      headers.Authorization = `Bearer ${authStore.token}`
    }

    try {
      const response = await $fetch(`${baseUrl}${endpoint}`, {
        method: 'POST',
        body: formData,
        headers
      })
      return response
    } catch (error) {
      if (error.status === 401) {
        authStore.logout()
        navigateTo('/auth/login')
      }
      throw error
    }
  }

  /**
   * Download file
   */
  async function download(endpoint, filename) {
    const headers = {}
    if (authStore.token) {
      headers.Authorization = `Bearer ${authStore.token}`
    }

    try {
      const response = await $fetch(`${baseUrl}${endpoint}`, {
        method: 'GET',
        headers,
        responseType: 'blob'
      })
      
      // Create download link
      const url = window.URL.createObjectURL(response)
      const link = document.createElement('a')
      link.href = url
      link.download = filename
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)
      
      return true
    } catch (error) {
      if (error.status === 401) {
        authStore.logout()
        navigateTo('/auth/login')
      }
      throw error
    }
  }

  return {
    request,
    get,
    post,
    put,
    patch,
    del,
    upload,
    download,
    baseUrl
  }
}
