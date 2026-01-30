<script setup>
import { useAdminService } from '~/services/admin'
import { usePagination } from '~/composables/usePagination'
import { useToast } from '~/composables/useToast'

definePageMeta({
  layout: 'admin',
  middleware: 'admin'
})

const router = useRouter()
const adminService = useAdminService()
const toast = useToast()

// Pagination
const pagination = usePagination({ initialPageSize: 15 })

// State
const users = ref([])
const isLoading = ref(true)

// Filters
const filters = reactive({
  role: '',
  search: ''
})

// Role options
const roleOptions = [
  { value: '', label: 'All Roles' },
  { value: 'Administrator', label: 'Administrator' },
  { value: 'Responsible', label: 'Responsible' },
  { value: 'Collaborator', label: 'Collaborator' }
]

// Fetch users
const fetchUsers = async () => {
  isLoading.value = true
  try {
    const params = {
      ...pagination.getParams()
    }
    
    if (filters.role) {
      params.role = filters.role
    }

    const response = await adminService.getUsers(params)
    users.value = response.data || response || []
    
    // Handle pagination
    if (response.totalPages !== undefined) {
      pagination.updateFromResponse(response)
    }
  } catch (error) {
    console.error('Failed to fetch users:', error)
    toast.error('Failed to load users')
  } finally {
    isLoading.value = false
  }
}

// Filtered users (client-side search)
const filteredUsers = computed(() => {
  if (!filters.search) return users.value
  
  const search = filters.search.toLowerCase()
  return users.value.filter(user => 
    user.username?.toLowerCase().includes(search) ||
    user.name?.toLowerCase().includes(search) ||
    user.email?.toLowerCase().includes(search)
  )
})

// View user details
const viewUser = (user) => {
  router.push(`/admin/users/${user.username}`)
}

// Toggle user status
const toggleUserStatus = async (user) => {
  try {
    if (user.active !== false) {
      await adminService.deactivateUser(user.username)
      user.active = false
      toast.success(`User ${user.username} deactivated`)
    } else {
      await adminService.activateUser(user.username)
      user.active = true
      toast.success(`User ${user.username} activated`)
    }
  } catch (error) {
    console.error('Failed to toggle user status:', error)
    toast.error('Failed to update user status')
  }
}

// Get role badge class
const getRoleBadgeClass = (role) => {
  const classes = {
    'Administrator': 'badge-primary',
    'Responsible': 'badge-warning',
    'Collaborator': 'badge-default'
  }
  return classes[role] || 'badge-default'
}

// Watch for filter changes
watch(() => filters.role, () => {
  pagination.reset()
  fetchUsers()
})

// Watch for page changes
watch(() => pagination.currentPage.value, () => {
  fetchUsers()
})

// Initialize
onMounted(() => {
  fetchUsers()
})
</script>

<template>
  <div>
    <LayoutPageHeader
      title="User Management"
      subtitle="Manage system users and their roles"
    >
      <template #actions>
        <NuxtLink to="/admin/users/create" class="btn-primary no-underline">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
          </svg>
          Create User
        </NuxtLink>
      </template>
    </LayoutPageHeader>

    <!-- Filters -->
    <div class="card mb-6">
      <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div class="form-group">
          <label class="form-label">Search</label>
          <UiInput
            v-model="filters.search"
            type="text"
            placeholder="Search by username, name, or email..."
          />
        </div>
        
        <div class="form-group">
          <label class="form-label">Role</label>
          <UiSelect
            v-model="filters.role"
            :options="roleOptions"
            placeholder="Filter by role"
          />
        </div>
      </div>
    </div>

    <!-- Loading -->
    <div v-if="isLoading" class="flex justify-center py-16">
      <UiSpinner size="lg" />
    </div>

    <!-- Users Table -->
    <template v-else-if="filteredUsers.length">
      <div class="overflow-x-auto">
        <table class="table">
          <thead>
            <tr>
              <th>User</th>
              <th>Email</th>
              <th>Role</th>
              <th>Status</th>
              <th class="text-right">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr 
              v-for="user in filteredUsers" 
              :key="user.username"
              class="cursor-pointer"
              @click="viewUser(user)"
            >
              <td>
                <div class="flex items-center gap-3">
                  <UiAvatar :name="user.name || user.username" size="sm" />
                  <div>
                    <p class="font-mono text-sm font-bold">{{ user.name || user.username }}</p>
                    <p class="text-xs text-concrete-600">@{{ user.username }}</p>
                  </div>
                </div>
              </td>
              <td>
                <span class="text-sm text-concrete-700">{{ user.email || '-' }}</span>
              </td>
              <td>
                <span :class="getRoleBadgeClass(user.role)">
                  {{ user.role }}
                </span>
              </td>
              <td>
                <span :class="user.active !== false ? 'badge-success' : 'badge-danger'">
                  {{ user.active !== false ? 'Active' : 'Inactive' }}
                </span>
              </td>
              <td class="text-right" @click.stop>
                <div class="flex items-center justify-end gap-2">
                  <button
                    type="button"
                    class="btn-ghost btn-sm"
                    :title="user.active !== false ? 'Deactivate' : 'Activate'"
                    @click="toggleUserStatus(user)"
                  >
                    <svg v-if="user.active !== false" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
                    </svg>
                    <svg v-else class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                    </svg>
                  </button>
                  
                  <button
                    type="button"
                    class="btn-ghost btn-sm"
                    title="View details"
                    @click="viewUser(user)"
                  >
                    <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                    </svg>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Pagination -->
      <div v-if="pagination.totalPages.value > 1" class="mt-8 flex justify-center">
        <UiPagination
          :current-page="pagination.currentPage.value"
          :total-pages="pagination.totalPages.value"
          @update:current-page="pagination.setPage"
        />
      </div>
    </template>

    <!-- Empty State -->
    <div v-else class="empty-state py-16">
      <svg class="empty-state-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" />
      </svg>
      <p class="empty-state-title">No users found</p>
      <p class="empty-state-text">
        <template v-if="filters.search || filters.role">
          Try adjusting your filters
        </template>
        <template v-else>
          Create the first user to get started
        </template>
      </p>
      <NuxtLink 
        v-if="!filters.search && !filters.role"
        to="/admin/users/create" 
        class="btn-primary no-underline mt-4"
      >
        Create User
      </NuxtLink>
    </div>
  </div>
</template>
