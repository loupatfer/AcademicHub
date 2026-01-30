<script setup>
import { useAuth } from '~/composables/useAuth'

const route = useRoute()
const { isAuthenticated, user, isAdmin, logout: authLogout, displayName, username } = useAuth()

const isMenuOpen = ref(false)
const isUserMenuOpen = ref(false)

const navLinks = computed(() => {
  const links = [
    { name: 'Publications', to: '/publications', show: true },
    { name: 'Tags', to: '/tags', show: true },
  ]
  
  if (isAuthenticated.value) {
    links.push({ name: 'Subscriptions', to: '/subscriptions', show: true })
  }
  
  if (isAdmin.value) {
    links.push({ name: 'Admin', to: '/admin', show: true })
  }
  
  return links.filter(l => l.show)
})

const isActive = (to) => {
  return route.path === to || route.path.startsWith(to + '/')
}

const toggleMenu = () => {
  isMenuOpen.value = !isMenuOpen.value
}

const toggleUserMenu = () => {
  isUserMenuOpen.value = !isUserMenuOpen.value
}

const closeUserMenu = () => {
  isUserMenuOpen.value = false
}

const logout = () => {
  closeUserMenu()
  authLogout()
}

// Close menus when clicking outside
const handleClickOutside = (event) => {
  if (!event.target.closest('.user-menu-container')) {
    isUserMenuOpen.value = false
  }
}

// Close mobile menu on route change
watch(() => route.path, () => {
  isMenuOpen.value = false
})

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<template>
  <nav class="bg-concrete-900 border-b-4 border-rust-500">
    <div class="container-brutal">
      <div class="flex items-center justify-between h-16">
        <!-- Logo -->
        <NuxtLink to="/" class="flex items-center gap-3 no-underline">
          <div class="w-10 h-10 bg-rust-500 flex items-center justify-center">
            <span class="font-mono font-bold text-concrete-50 text-xl">P</span>
          </div>
          <span class="font-mono font-bold text-concrete-50 text-lg uppercase tracking-wide hidden sm:block">
            Publications
          </span>
        </NuxtLink>

        <!-- Desktop Navigation -->
        <div class="hidden md:flex items-center gap-6">
          <NuxtLink
            v-for="link in navLinks"
            :key="link.to"
            :to="link.to"
            :class="[
              'font-mono text-sm font-medium uppercase tracking-wide no-underline transition-colors',
              isActive(link.to) 
                ? 'text-rust-400' 
                : 'text-concrete-400 hover:text-concrete-50'
            ]"
          >
            {{ link.name }}
          </NuxtLink>
        </div>

        <!-- User Menu / Auth Buttons -->
        <div class="flex items-center gap-4">
          <!-- Logged In State -->
          <template v-if="isAuthenticated">
            <div class="relative user-menu-container">
              <button
                type="button"
                class="flex items-center gap-2 text-concrete-300 hover:text-concrete-50 transition-colors"
                @click="toggleUserMenu"
              >
                <UiAvatar :name="displayName" size="sm" />
                <span class="hidden sm:block font-mono text-sm uppercase">
                  {{ username }}
                </span>
                <svg 
                  class="w-4 h-4 transition-transform" 
                  :class="{ 'rotate-180': isUserMenuOpen }"
                  fill="none" 
                  stroke="currentColor" 
                  viewBox="0 0 24 24"
                >
                  <path stroke-linecap="square" stroke-width="2" d="M19 9l-7 7-7-7" />
                </svg>
              </button>

              <!-- Dropdown -->
              <Transition
                enter-active-class="transition duration-150 ease-out"
                enter-from-class="opacity-0 -translate-y-2"
                enter-to-class="opacity-100 translate-y-0"
                leave-active-class="transition duration-100 ease-in"
                leave-from-class="opacity-100 translate-y-0"
                leave-to-class="opacity-0 -translate-y-2"
              >
                <div v-if="isUserMenuOpen" class="dropdown right-0">
                  <NuxtLink 
                    to="/profile" 
                    class="dropdown-item no-underline"
                    @click="closeUserMenu"
                  >
                    Profile
                  </NuxtLink>
                  <NuxtLink 
                    to="/profile/publications" 
                    class="dropdown-item no-underline"
                    @click="closeUserMenu"
                  >
                    My Publications
                  </NuxtLink>
                  <div class="border-t border-concrete-300 my-2"></div>
                  <button
                    type="button"
                    class="dropdown-item text-danger"
                    @click="logout"
                  >
                    Logout
                  </button>
                </div>
              </Transition>
            </div>
          </template>

          <!-- Logged Out State -->
          <template v-else>
            <NuxtLink 
              to="/auth/login" 
              class="font-mono text-sm font-medium uppercase tracking-wide text-concrete-300 hover:text-concrete-50 no-underline transition-colors"
            >
              Login
            </NuxtLink>
          </template>

          <!-- Mobile Menu Button -->
          <button
            type="button"
            class="md:hidden p-2 text-concrete-400 hover:text-concrete-50 transition-colors"
            @click="toggleMenu"
          >
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path 
                v-if="!isMenuOpen"
                stroke-linecap="square" 
                stroke-width="2" 
                d="M4 6h16M4 12h16M4 18h16" 
              />
              <path 
                v-else
                stroke-linecap="square" 
                stroke-width="2" 
                d="M6 6l12 12M6 18L18 6" 
              />
            </svg>
          </button>
        </div>
      </div>

      <!-- Mobile Navigation -->
      <Transition
        enter-active-class="transition duration-200 ease-out"
        enter-from-class="opacity-0 -translate-y-4"
        enter-to-class="opacity-100 translate-y-0"
        leave-active-class="transition duration-150 ease-in"
        leave-from-class="opacity-100 translate-y-0"
        leave-to-class="opacity-0 -translate-y-4"
      >
        <div v-if="isMenuOpen" class="md:hidden py-4 border-t border-concrete-700">
          <div class="flex flex-col gap-2">
            <NuxtLink
              v-for="link in navLinks"
              :key="link.to"
              :to="link.to"
              :class="[
                'px-4 py-2 font-mono text-sm font-medium uppercase tracking-wide no-underline',
                isActive(link.to) 
                  ? 'text-rust-400 bg-concrete-800' 
                  : 'text-concrete-400 hover:text-concrete-50 hover:bg-concrete-800'
              ]"
            >
              {{ link.name }}
            </NuxtLink>
          </div>
        </div>
      </Transition>
    </div>
  </nav>
</template>
