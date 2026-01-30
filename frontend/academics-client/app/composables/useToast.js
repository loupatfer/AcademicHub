/**
 * Toast notification composable
 */

// Global toast state
const toasts = ref([])
let toastId = 0

export function useToast() {
  /**
   * Add a toast notification
   * @param {object} options
   * @param {string} options.message - Toast message
   * @param {string} options.type - Toast type (success, error, warning, info)
   * @param {number} options.duration - Duration in ms (default: 5000, 0 = persistent)
   * @param {string} options.title - Optional title
   */
  function add(options) {
    const id = ++toastId
    const toast = {
      id,
      message: options.message || '',
      type: options.type || 'info',
      title: options.title || '',
      duration: options.duration ?? 5000
    }

    toasts.value.push(toast)

    // Auto remove after duration
    if (toast.duration > 0) {
      setTimeout(() => {
        remove(id)
      }, toast.duration)
    }

    return id
  }

  /**
   * Remove a toast by ID
   */
  function remove(id) {
    const index = toasts.value.findIndex(t => t.id === id)
    if (index > -1) {
      toasts.value.splice(index, 1)
    }
  }

  /**
   * Clear all toasts
   */
  function clear() {
    toasts.value = []
  }

  /**
   * Show success toast
   */
  function success(message, options = {}) {
    return add({ message, type: 'success', ...options })
  }

  /**
   * Show error toast
   */
  function error(message, options = {}) {
    return add({ message, type: 'danger', duration: 8000, ...options })
  }

  /**
   * Show warning toast
   */
  function warning(message, options = {}) {
    return add({ message, type: 'warning', ...options })
  }

  /**
   * Show info toast
   */
  function info(message, options = {}) {
    return add({ message, type: 'info', ...options })
  }

  return {
    toasts: readonly(toasts),
    add,
    remove,
    clear,
    success,
    error,
    warning,
    info
  }
}
