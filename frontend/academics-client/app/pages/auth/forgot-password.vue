<script setup>
import { useAuthService } from '~/services/auth'
import { useToast } from '~/composables/useToast'

definePageMeta({
  layout: 'auth',
  middleware: 'guest'
})

const authService = useAuthService()
const toast = useToast()

const email = ref('')
const isLoading = ref(false)
const isSubmitted = ref(false)

const submit = async () => {
  isLoading.value = true

  try {
    await authService.forgotPassword(email.value)
    isSubmitted.value = true
  } catch (e) {
    console.error('Forgot password failed:', e)
    // Always show success to prevent email enumeration
    isSubmitted.value = true
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <div>
    <UiCard elevated>
      <template v-if="!isSubmitted">
        <div class="text-center mb-8">
          <h1 class="text-2xl font-mono font-bold uppercase mb-2">Forgot Password</h1>
          <p class="text-concrete-600">Enter your email to receive a reset link</p>
        </div>

        <form @submit.prevent="submit" class="space-y-6">
          <div class="form-group">
            <label for="email" class="form-label">Email Address</label>
            <UiInput
              id="email"
              v-model="email"
              type="email"
              placeholder="Enter your email"
              :disabled="isLoading"
              required
            />
          </div>

          <UiButton
            type="submit"
            variant="primary"
            class="w-full"
            :loading="isLoading"
            :disabled="isLoading || !email"
          >
            Send Reset Link
          </UiButton>
        </form>
      </template>

      <template v-else>
        <div class="text-center py-8">
          <div class="w-16 h-16 bg-success mx-auto mb-6 flex items-center justify-center">
            <svg class="w-8 h-8 text-concrete-50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
            </svg>
          </div>
          <h2 class="text-xl font-mono font-bold uppercase mb-2">Check Your Email</h2>
          <p class="text-concrete-600 mb-6">
            If an account exists with that email, you will receive a password reset link shortly.
          </p>
          <NuxtLink to="/auth/login" class="btn-secondary no-underline">
            Back to Sign In
          </NuxtLink>
        </div>
      </template>
    </UiCard>

    <p v-if="!isSubmitted" class="text-center mt-6">
      <NuxtLink to="/auth/login" class="text-concrete-600 hover:text-concrete-900">
        Back to Sign In
      </NuxtLink>
    </p>
  </div>
</template>
