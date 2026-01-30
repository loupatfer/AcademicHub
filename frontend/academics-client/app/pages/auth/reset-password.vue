<script setup>
import { useAuthService } from '~/services/auth'
import { useToast } from '~/composables/useToast'

definePageMeta({
  layout: 'auth',
  middleware: 'guest'
})

const route = useRoute()
const authService = useAuthService()
const toast = useToast()

const token = computed(() => route.query.token)

const form = reactive({
  newPassword: '',
  confirmPassword: ''
})

const isLoading = ref(false)
const isSubmitted = ref(false)
const error = ref('')

const passwordsMatch = computed(() => form.newPassword === form.confirmPassword)
const isValid = computed(() => form.newPassword.length >= 6 && passwordsMatch.value)

const submit = async () => {
  if (!isValid.value) return
  
  error.value = ''
  isLoading.value = true

  try {
    await authService.resetPassword(token.value, form.newPassword)
    isSubmitted.value = true
    toast.success('Password reset successfully!')
  } catch (e) {
    console.error('Reset password failed:', e)
    if (e.status === 400 || e.status === 404) {
      error.value = 'Invalid or expired reset token. Please request a new one.'
    } else {
      error.value = 'An error occurred. Please try again.'
    }
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <div>
    <UiCard elevated>
      <!-- No token provided -->
      <template v-if="!token">
        <div class="text-center py-8">
          <div class="w-16 h-16 bg-danger mx-auto mb-6 flex items-center justify-center">
            <svg class="w-8 h-8 text-concrete-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </div>
          <h2 class="text-xl font-mono font-bold uppercase mb-2">Invalid Link</h2>
          <p class="text-concrete-600 mb-6">
            This password reset link is invalid. Please request a new one.
          </p>
          <NuxtLink to="/auth/forgot-password" class="btn-primary no-underline">
            Request New Link
          </NuxtLink>
        </div>
      </template>

      <!-- Success -->
      <template v-else-if="isSubmitted">
        <div class="text-center py-8">
          <div class="w-16 h-16 bg-success mx-auto mb-6 flex items-center justify-center">
            <svg class="w-8 h-8 text-concrete-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
            </svg>
          </div>
          <h2 class="text-xl font-mono font-bold uppercase mb-2">Password Reset</h2>
          <p class="text-concrete-600 mb-6">
            Your password has been successfully reset. You can now sign in with your new password.
          </p>
          <NuxtLink to="/auth/login" class="btn-primary no-underline">
            Sign In
          </NuxtLink>
        </div>
      </template>

      <!-- Reset Form -->
      <template v-else>
        <div class="text-center mb-8">
          <h1 class="text-2xl font-mono font-bold uppercase mb-2">Reset Password</h1>
          <p class="text-concrete-600">Enter your new password</p>
        </div>

        <UiAlert v-if="error" variant="danger" class="mb-6" dismissible @dismiss="error = ''">
          {{ error }}
        </UiAlert>

        <form @submit.prevent="submit" class="space-y-6">
          <div class="form-group">
            <label for="newPassword" class="form-label">New Password</label>
            <UiInput
              id="newPassword"
              v-model="form.newPassword"
              type="password"
              placeholder="Enter new password"
              :disabled="isLoading"
              :error="form.newPassword.length > 0 && form.newPassword.length < 6"
              required
            />
            <p v-if="form.newPassword.length > 0 && form.newPassword.length < 6" class="form-error">
              Password must be at least 6 characters
            </p>
          </div>

          <div class="form-group">
            <label for="confirmPassword" class="form-label">Confirm Password</label>
            <UiInput
              id="confirmPassword"
              v-model="form.confirmPassword"
              type="password"
              placeholder="Confirm new password"
              :disabled="isLoading"
              :error="form.confirmPassword.length > 0 && !passwordsMatch"
              required
            />
            <p v-if="form.confirmPassword.length > 0 && !passwordsMatch" class="form-error">
              Passwords do not match
            </p>
          </div>

          <UiButton
            type="submit"
            variant="primary"
            class="w-full"
            :loading="isLoading"
            :disabled="isLoading || !isValid"
          >
            Reset Password
          </UiButton>
        </form>
      </template>
    </UiCard>

    <p v-if="token && !isSubmitted" class="text-center mt-6">
      <NuxtLink to="/auth/login" class="text-concrete-600 hover:text-concrete-900">
        Back to Sign In
      </NuxtLink>
    </p>
  </div>
</template>
