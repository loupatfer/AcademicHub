<script setup>
// Admin layout with sidebar navigation
</script>

<template>
  <div class="min-h-screen flex flex-col bg-concrete-200">
    <LayoutNavbar />

    <div class="flex-1 flex">
      <LayoutSidebar />

      <main class="flex-1 p-6 lg:p-8">
        <slot />
      </main>
    </div>
  </div>
</template>
