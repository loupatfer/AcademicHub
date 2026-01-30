<script setup>
// Default layout with navbar and footer
</script>

<template>
  <div class="min-h-screen flex flex-col bg-concrete-100">
    <LayoutNavbar />
    
    <main class="flex-1">
      <slot />
    </main>
    
    <LayoutFooter />
  </div>
</template>
