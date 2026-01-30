<script setup>
import { useAuth } from '~/composables/useAuth'
import { useToast } from '~/composables/useToast'

definePageMeta({
  layout: 'auth',
  middleware: 'guest'
})

const route = useRoute()
const { login: authLogin } = useAuth()
const toast = useToast()

const form = reactive({
  username: '',
  password: ''
})

const isLoading = ref(false)
const error = ref('')

// Show message if redirected due to expired token
onMounted(() => {
  if (route.query.expired === 'true') {
    toast.warning('Your session has expired. Please log in again.')
  }
})

const login = async () => {
  error.value = ''
  isLoading.value = true

  try {
    await authLogin(form.username, form.password)
    
    toast.success('Welcome back!')
    
    // Redirect to intended page or home
    const redirect = route.query.redirect
    navigateTo(redirect || '/')
  } catch (e) {
    console.error('Login failed:', e)
    if (e.status === 401) {
      error.value = 'Invalid username or password'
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
      <div class="text-center mb-8">
        <h1 class="text-2xl font-mono font-bold uppercase mb-2">Sign In</h1>
        <p class="text-concrete-600">Enter your credentials to continue</p>
      </div>

      <UiAlert v-if="error" variant="danger" class="mb-6" dismissible @dismiss="error = ''">
        {{ error }}
      </UiAlert>

      <form @submit.prevent="login" class="space-y-6">
        <div class="form-group">
          <label for="username" class="form-label">Username</label>
          <UiInput
            id="username"
            v-model="form.username"
            type="text"
            placeholder="Enter your username"
            :disabled="isLoading"
            required
          />
        </div>

        <div class="form-group">
          <label for="password" class="form-label">Password</label>
          <UiInput
            id="password"
            v-model="form.password"
            type="password"
            placeholder="Enter your password"
            :disabled="isLoading"
            required
          />
        </div>

        <div class="flex items-center justify-between">
          <NuxtLink 
            to="/auth/forgot-password" 
            class="text-sm text-concrete-600 hover:text-concrete-900"
          >
            Forgot password?
          </NuxtLink>
        </div>

        <UiButton
          type="submit"
          variant="primary"
          class="w-full"
          :loading="isLoading"
          :disabled="isLoading || !form.username || !form.password"
        >
          Sign In
        </UiButton>
      </form>
    </UiCard>

    <p class="text-center mt-6 text-concrete-600">
      Don't have an account? Contact an administrator.
    </p>
  </div>
</template>
