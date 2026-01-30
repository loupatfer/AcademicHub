<script setup>
import { useAuthStore } from '~/stores/auth-store'
import { useUsersService } from '~/services/users'
import { useAuthService } from '~/services/auth'
import { useToast } from '~/composables/useToast'

definePageMeta({
  middleware: 'auth'
})

const authStore = useAuthStore()
const usersService = useUsersService()
const authService = useAuthService()
const toast = useToast()

// State
const isLoading = ref(true)
const isSaving = ref(false)
const isEditing = ref(false)
const userData = ref(null)

// Password change state
const isSecurityExpanded = ref(false)
const isChangingPassword = ref(false)

// Form data
const form = reactive({
  name: '',
  email: ''
})

// Password form data
const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// Errors
const errors = reactive({
  name: '',
  email: ''
})

// Password errors
const passwordErrors = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// Fetch user data
const fetchUserData = async () => {
  isLoading.value = true
  try {
    userData.value = await usersService.getUser(authStore.username)
    form.name = userData.value.name || ''
    form.email = userData.value.email || ''
  } catch (error) {
    console.error('Failed to fetch user data:', error)
    // Fallback to auth store data
    userData.value = authStore.user
    form.name = authStore.user?.name || ''
    form.email = authStore.user?.email || ''
  } finally {
    isLoading.value = false
  }
}

// Start editing
const startEditing = () => {
  form.name = userData.value?.name || ''
  form.email = userData.value?.email || ''
  errors.name = ''
  errors.email = ''
  isEditing.value = true
}

// Cancel editing
const cancelEditing = () => {
  isEditing.value = false
  form.name = userData.value?.name || ''
  form.email = userData.value?.email || ''
  errors.name = ''
  errors.email = ''
}

// Validate form
const validateForm = () => {
  let isValid = true
  errors.name = ''
  errors.email = ''

  if (!form.name.trim()) {
    errors.name = 'Name is required'
    isValid = false
  }

  if (!form.email.trim()) {
    errors.email = 'Email is required'
    isValid = false
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
    errors.email = 'Invalid email format'
    isValid = false
  }

  return isValid
}

// Save changes
const saveChanges = async () => {
  if (!validateForm()) return

  isSaving.value = true
  try {
    await usersService.updateUser(authStore.username, {
      name: form.name,
      email: form.email
    })
    
    // Update local data
    userData.value = { ...userData.value, name: form.name, email: form.email }
    
    // Update auth store
    authStore.setUser({ ...authStore.user, name: form.name, email: form.email })
    
    isEditing.value = false
    toast.success('Profile updated successfully')
  } catch (error) {
    console.error('Failed to update profile:', error)
    toast.error(error.message || 'Failed to update profile')
  } finally {
    isSaving.value = false
  }
}

// Get role badge variant
const getRoleBadgeClass = (role) => {
  const classes = {
    'Administrator': 'badge-primary',
    'Responsible': 'badge-warning',
    'Collaborator': 'badge-default'
  }
  return classes[role] || 'badge-default'
}

// Password validation computed properties
const passwordsMatch = computed(() => 
  passwordForm.newPassword === passwordForm.confirmPassword
)

const isPasswordValid = computed(() => 
  passwordForm.currentPassword.length > 0 &&
  passwordForm.newPassword.length >= 6 &&
  passwordsMatch.value
)

// Toggle security section
const toggleSecurity = () => {
  isSecurityExpanded.value = !isSecurityExpanded.value
  if (!isSecurityExpanded.value) {
    resetPasswordForm()
  }
}

// Reset password form
const resetPasswordForm = () => {
  passwordForm.currentPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordErrors.currentPassword = ''
  passwordErrors.newPassword = ''
  passwordErrors.confirmPassword = ''
}

// Validate password form
const validatePasswordForm = () => {
  let isValid = true
  passwordErrors.currentPassword = ''
  passwordErrors.newPassword = ''
  passwordErrors.confirmPassword = ''

  if (!passwordForm.currentPassword) {
    passwordErrors.currentPassword = 'Current password is required'
    isValid = false
  }

  if (!passwordForm.newPassword) {
    passwordErrors.newPassword = 'New password is required'
    isValid = false
  } else if (passwordForm.newPassword.length < 6) {
    passwordErrors.newPassword = 'Password must be at least 6 characters'
    isValid = false
  }

  if (!passwordForm.confirmPassword) {
    passwordErrors.confirmPassword = 'Please confirm your new password'
    isValid = false
  } else if (!passwordsMatch.value) {
    passwordErrors.confirmPassword = 'Passwords do not match'
    isValid = false
  }

  return isValid
}

// Change password
const changePassword = async () => {
  if (!validatePasswordForm()) return

  isChangingPassword.value = true
  try {
    await authService.changePassword(
      passwordForm.currentPassword,
      passwordForm.newPassword
    )
    
    toast.success('Password changed successfully. Please sign in again.')
    
    // Force logout after successful password change
    setTimeout(() => {
      authService.logout()
    }, 1500)
  } catch (error) {
    console.error('Failed to change password:', error)
    
    // Handle specific error messages from backend
    const errorMessage = error.data || error.message || 'Failed to change password'
    
    if (errorMessage.toLowerCase().includes('current password')) {
      passwordErrors.currentPassword = 'Current password is incorrect'
    } else if (errorMessage.toLowerCase().includes('different')) {
      passwordErrors.newPassword = 'New password must be different from current password'
    } else {
      toast.error(errorMessage)
    }
  } finally {
    isChangingPassword.value = false
  }
}

// Initialize
onMounted(() => {
  fetchUserData()
})
</script>

<template>
  <div class="container-brutal py-8">
    <LayoutPageHeader
      title="Profile"
      subtitle="Manage your account information"
    />

    <!-- Loading State -->
    <div v-if="isLoading" class="flex justify-center py-16">
      <UiSpinner size="lg" />
    </div>

    <template v-else>
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <!-- Profile Card -->
        <div class="lg:col-span-1">
          <div class="card text-center">
            <UiAvatar
              :name="userData?.name || authStore.username"
              size="xl"
              class="mx-auto mb-4"
            />
            
            <h2 class="text-xl font-mono font-bold uppercase">
              {{ userData?.name || authStore.username }}
            </h2>
            
            <p class="text-concrete-600 mt-1">
              @{{ authStore.username }}
            </p>
            
            <div class="mt-4">
              <span :class="getRoleBadgeClass(userData?.role || authStore.userRole)">
                {{ userData?.role || authStore.userRole }}
              </span>
            </div>

            <div class="divider"></div>

            <div class="text-left space-y-3">
              <div>
                <span class="form-label text-xs">Email</span>
                <p class="text-concrete-700">{{ userData?.email || 'Not set' }}</p>
              </div>
              
              <div v-if="userData?.createdAt">
                <span class="form-label text-xs">Member Since</span>
                <p class="text-concrete-700">
                  {{ new Date(userData.createdAt).toLocaleDateString() }}
                </p>
              </div>
            </div>

<div class="mt-6">
              <NuxtLink 
                to="/profile/publications" 
                class="btn-secondary w-full no-underline"
              >
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                </svg>
                My Publications
              </NuxtLink>
              
              <NuxtLink 
                to="/profile/activity" 
                class="btn-secondary w-full no-underline mt-3"
              >
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                Activity History
              </NuxtLink>
            </div>
          </div>
        </div>

        <!-- Edit Form -->
        <div class="lg:col-span-2">
          <div class="card">
            <div class="flex items-center justify-between mb-6">
              <h3 class="font-mono text-lg font-bold uppercase">Account Information</h3>
              
              <UiButton
                v-if="!isEditing"
                variant="secondary"
                size="sm"
                @click="startEditing"
              >
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                </svg>
                Edit
              </UiButton>
            </div>

            <form @submit.prevent="saveChanges" class="space-y-6">
              <!-- Username (readonly) -->
              <div class="form-group">
                <label class="form-label">Username</label>
                <UiInput
                  :model-value="authStore.username"
                  disabled
                  class="bg-concrete-200"
                />
                <p class="form-hint">Username cannot be changed</p>
              </div>

              <!-- Name -->
              <div class="form-group">
                <label class="form-label">Full Name</label>
                <UiInput
                  v-if="isEditing"
                  v-model="form.name"
                  type="text"
                  placeholder="Enter your full name"
                  :error="errors.name"
                />
                <p v-else class="text-concrete-700 py-3">{{ userData?.name || 'Not set' }}</p>
                <p v-if="errors.name" class="form-error">{{ errors.name }}</p>
              </div>

              <!-- Email -->
              <div class="form-group">
                <label class="form-label">Email Address</label>
                <UiInput
                  v-if="isEditing"
                  v-model="form.email"
                  type="email"
                  placeholder="Enter your email"
                  :error="errors.email"
                />
                <p v-else class="text-concrete-700 py-3">{{ userData?.email || 'Not set' }}</p>
                <p v-if="errors.email" class="form-error">{{ errors.email }}</p>
              </div>

              <!-- Role (readonly) -->
              <div class="form-group">
                <label class="form-label">Role</label>
                <p class="py-3">
                  <span :class="getRoleBadgeClass(userData?.role || authStore.userRole)">
                    {{ userData?.role || authStore.userRole }}
                  </span>
                </p>
                <p class="form-hint">Contact an administrator to change your role</p>
              </div>

              <!-- Actions -->
              <div v-if="isEditing" class="flex items-center gap-4 pt-4 border-t-2 border-concrete-300">
                <UiButton
                  type="submit"
                  :loading="isSaving"
                >
                  Save Changes
                </UiButton>
                <UiButton
                  type="button"
                  variant="secondary"
                  @click="cancelEditing"
                  :disabled="isSaving"
                >
                  Cancel
                </UiButton>
              </div>
            </form>
          </div>

          <!-- Security Section (Collapsible) -->
          <div class="card mt-6">
            <button
              type="button"
              class="w-full flex items-center justify-between text-left"
              @click="toggleSecurity"
            >
              <div class="flex items-center gap-3">
                <div class="w-10 h-10 bg-concrete-200 flex items-center justify-center">
                  <svg class="w-5 h-5 text-concrete-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
                  </svg>
                </div>
                <div>
                  <h3 class="font-mono text-lg font-bold uppercase">Security</h3>
                  <p class="text-sm text-concrete-600">Change your password</p>
                </div>
              </div>
              <svg 
                class="w-5 h-5 text-concrete-600 transition-transform duration-200"
                :class="{ 'rotate-180': isSecurityExpanded }"
                fill="none" 
                stroke="currentColor" 
                viewBox="0 0 24 24"
              >
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
              </svg>
            </button>

            <!-- Collapsible Content -->
            <div 
              v-show="isSecurityExpanded"
              class="mt-6 pt-6 border-t-2 border-concrete-300"
            >
              <form @submit.prevent="changePassword" class="space-y-6">
                <!-- Current Password -->
                <div class="form-group">
                  <label for="currentPassword" class="form-label">Current Password</label>
                  <UiInput
                    id="currentPassword"
                    v-model="passwordForm.currentPassword"
                    type="password"
                    placeholder="Enter your current password"
                    :disabled="isChangingPassword"
                    :error="passwordErrors.currentPassword"
                  />
                  <p v-if="passwordErrors.currentPassword" class="form-error">
                    {{ passwordErrors.currentPassword }}
                  </p>
                </div>

                <!-- New Password -->
                <div class="form-group">
                  <label for="newPassword" class="form-label">New Password</label>
                  <UiInput
                    id="newPassword"
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="Enter new password (min. 6 characters)"
                    :disabled="isChangingPassword"
                    :error="passwordErrors.newPassword || (passwordForm.newPassword.length > 0 && passwordForm.newPassword.length < 6)"
                  />
                  <p v-if="passwordErrors.newPassword" class="form-error">
                    {{ passwordErrors.newPassword }}
                  </p>
                  <p v-else-if="passwordForm.newPassword.length > 0 && passwordForm.newPassword.length < 6" class="form-error">
                    Password must be at least 6 characters
                  </p>
                </div>

                <!-- Confirm Password -->
                <div class="form-group">
                  <label for="confirmPassword" class="form-label">Confirm New Password</label>
                  <UiInput
                    id="confirmPassword"
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="Confirm your new password"
                    :disabled="isChangingPassword"
                    :error="passwordErrors.confirmPassword || (passwordForm.confirmPassword.length > 0 && !passwordsMatch)"
                  />
                  <p v-if="passwordErrors.confirmPassword" class="form-error">
                    {{ passwordErrors.confirmPassword }}
                  </p>
                  <p v-else-if="passwordForm.confirmPassword.length > 0 && !passwordsMatch" class="form-error">
                    Passwords do not match
                  </p>
                </div>

                <!-- Actions -->
                <div class="flex items-center gap-4 pt-4 border-t-2 border-concrete-300">
                  <UiButton
                    type="submit"
                    :loading="isChangingPassword"
                    :disabled="isChangingPassword || !isPasswordValid"
                  >
                    Change Password
                  </UiButton>
                  <UiButton
                    type="button"
                    variant="secondary"
                    @click="resetPasswordForm"
                    :disabled="isChangingPassword"
                  >
                    Clear
                  </UiButton>
                </div>

                <UiAlert variant="info" class="mt-4">
                  <p class="text-sm">
                    You will be logged out after changing your password and will need to sign in again with your new credentials.
                  </p>
                </UiAlert>
              </form>
            </div>
          </div>

<!-- Quick Links -->
          <div class="card mt-6">
            <h3 class="font-mono text-lg font-bold uppercase mb-4">Quick Links</h3>
            
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <NuxtLink 
                to="/profile/activity" 
                class="card hover:bg-concrete-100 transition-colors no-underline group"
              >
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 bg-concrete-200 flex items-center justify-center">
                    <svg class="w-5 h-5 text-concrete-600 group-hover:text-rust-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                    </svg>
                  </div>
                  <div>
                    <p class="font-mono text-sm font-bold uppercase text-concrete-900">Activity</p>
                    <p class="text-xs text-concrete-600">View your history</p>
                  </div>
                </div>
              </NuxtLink>

              <NuxtLink 
                to="/publications/upload" 
                class="card hover:bg-concrete-100 transition-colors no-underline group"
              >
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 bg-concrete-200 flex items-center justify-center">
                    <svg class="w-5 h-5 text-concrete-600 group-hover:text-rust-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12" />
                    </svg>
                  </div>
                  <div>
                    <p class="font-mono text-sm font-bold uppercase text-concrete-900">Upload</p>
                    <p class="text-xs text-concrete-600">Add new publication</p>
                  </div>
                </div>
              </NuxtLink>

              <NuxtLink 
                to="/subscriptions" 
                class="card hover:bg-concrete-100 transition-colors no-underline group"
              >
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 bg-concrete-200 flex items-center justify-center">
                    <svg class="w-5 h-5 text-concrete-600 group-hover:text-rust-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
                    </svg>
                  </div>
                  <div>
                    <p class="font-mono text-sm font-bold uppercase text-concrete-900">Subscriptions</p>
                    <p class="text-xs text-concrete-600">Manage tag subscriptions</p>
                  </div>
                </div>
              </NuxtLink>

              <NuxtLink 
                to="/tags" 
                class="card hover:bg-concrete-100 transition-colors no-underline group"
              >
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 bg-concrete-200 flex items-center justify-center">
                    <svg class="w-5 h-5 text-concrete-600 group-hover:text-rust-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A2 2 0 013 12V7a4 4 0 014-4z" />
                    </svg>
                  </div>
                  <div>
                    <p class="font-mono text-sm font-bold uppercase text-concrete-900">Tags</p>
                    <p class="text-xs text-concrete-600">Browse all tags</p>
                  </div>
                </div>
              </NuxtLink>

              <NuxtLink 
                to="/publications" 
                class="card hover:bg-concrete-100 transition-colors no-underline group"
              >
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 bg-concrete-200 flex items-center justify-center">
                    <svg class="w-5 h-5 text-concrete-600 group-hover:text-rust-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                    </svg>
                  </div>
                  <div>
                    <p class="font-mono text-sm font-bold uppercase text-concrete-900">Browse</p>
                    <p class="text-xs text-concrete-600">Explore publications</p>
                  </div>
                </div>
              </NuxtLink>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
