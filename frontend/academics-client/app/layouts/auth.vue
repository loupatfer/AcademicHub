<script setup>
// Auth layout - minimal layout for login/password reset pages
</script>

<template>
  <div class="min-h-screen flex flex-col bg-concrete-200">
    <!-- Simple header -->
    <header class="py-6">
      <div class="container-brutal">
        <NuxtLink to="/" class="flex items-center gap-3 no-underline w-fit">
          <div class="w-10 h-10 bg-concrete-900 flex items-center justify-center">
            <span class="font-mono font-bold text-concrete-50 text-xl">P</span>
          </div>
          <span class="font-mono font-bold text-concrete-900 text-lg uppercase tracking-wide">
            Publications
          </span>
        </NuxtLink>
      </div>
    </header>
    
    <!-- Centered content -->
    <main class="flex-1 flex items-center justify-center p-4">
      <div class="w-full max-w-md">
        <slot />
      </div>
    </main>
    
    <!-- Simple footer -->
    <footer class="py-6 text-center">
      <p class="text-sm text-concrete-500 font-mono">
        &copy; {{ new Date().getFullYear() }} Publications Platform
      </p>
    </footer>
  </div>
</template>
