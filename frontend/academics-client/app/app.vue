<script setup>
import { useAuthStore } from '~/stores/auth-store'

// Initialize auth store on app mount (client-side)
onMounted(() => {
  const authStore = useAuthStore()
  authStore.initialize()
})
</script>

<template>
  <NuxtLayout>
    <NuxtPage />
  </NuxtLayout>
  
  <!-- Global Toast Container -->
  <UiToastContainer />
</template>
