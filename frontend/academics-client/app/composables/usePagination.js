/**
 * Pagination composable
 */
export function usePagination(options = {}) {
  const {
    initialPage = 1,
    initialPageSize = 20,
    pageSizeOptions = [10, 20, 50, 100]
  } = options

  const currentPage = ref(initialPage)
  const pageSize = ref(initialPageSize)
  const totalItems = ref(0)
  const totalPages = ref(0)

  // Computed
  const hasNextPage = computed(() => currentPage.value < totalPages.value)
  const hasPrevPage = computed(() => currentPage.value > 1)
  
  const offset = computed(() => (currentPage.value - 1) * pageSize.value)
  
  const pageInfo = computed(() => {
    const start = offset.value + 1
    const end = Math.min(offset.value + pageSize.value, totalItems.value)
    return {
      start,
      end,
      total: totalItems.value
    }
  })

  // For API calls (0-indexed)
  const apiPage = computed(() => currentPage.value - 1)

  // Actions
  function setPage(page) {
    if (page >= 1 && page <= totalPages.value) {
      currentPage.value = page
    }
  }

  function nextPage() {
    if (hasNextPage.value) {
      currentPage.value++
    }
  }

  function prevPage() {
    if (hasPrevPage.value) {
      currentPage.value--
    }
  }

  function firstPage() {
    currentPage.value = 1
  }

  function lastPage() {
    currentPage.value = totalPages.value
  }

  function setPageSize(size) {
    pageSize.value = size
    // Reset to first page when changing page size
    currentPage.value = 1
  }

  /**
   * Update pagination from API response
   * @param {object} response - API response with pagination info
   */
  function updateFromResponse(response) {
    if (response.totalOfPublicationsAvailable !== undefined) {
      totalItems.value = response.totalOfPublicationsAvailable
    } else if (response.totalItems !== undefined) {
      totalItems.value = response.totalItems
    } else if (response.total !== undefined) {
      totalItems.value = response.total
    }

    if (response.totalPages !== undefined) {
      totalPages.value = response.totalPages
    } else if (totalItems.value > 0) {
      totalPages.value = Math.ceil(totalItems.value / pageSize.value)
    }

    // Adjust current page if it exceeds total pages
    if (currentPage.value > totalPages.value && totalPages.value > 0) {
      currentPage.value = totalPages.value
    }
  }

  /**
   * Reset pagination to initial state
   */
  function reset() {
    currentPage.value = initialPage
    pageSize.value = initialPageSize
    totalItems.value = 0
    totalPages.value = 0
  }

  /**
   * Get pagination params for API request
   */
  function getParams() {
    return {
      page: apiPage.value,
      size: pageSize.value
    }
  }

  return {
    // State
    currentPage,
    pageSize,
    totalItems,
    totalPages,
    pageSizeOptions,
    
    // Computed
    hasNextPage,
    hasPrevPage,
    offset,
    pageInfo,
    apiPage,
    
    // Actions
    setPage,
    nextPage,
    prevPage,
    firstPage,
    lastPage,
    setPageSize,
    updateFromResponse,
    reset,
    getParams
  }
}
