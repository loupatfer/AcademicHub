<script setup>
const props = defineProps({
  title: {
    type: String,
    required: true
  },
  subtitle: {
    type: String,
    default: ''
  },
  breadcrumbs: {
    type: Array,
    default: () => []
  }
})
</script>

<template>
  <div class="page-header">
    <!-- Breadcrumbs -->
    <nav v-if="breadcrumbs.length" class="mb-4">
      <ol class="flex items-center gap-2 text-sm">
        <li v-for="(crumb, index) in breadcrumbs" :key="index" class="flex items-center gap-2">
          <NuxtLink 
            v-if="crumb.to"
            :to="crumb.to"
            class="text-concrete-500 hover:text-concrete-700 no-underline font-mono uppercase tracking-wide"
          >
            {{ crumb.label }}
          </NuxtLink>
          <span v-else class="text-concrete-700 font-mono uppercase tracking-wide">
            {{ crumb.label }}
          </span>
          <span v-if="index < breadcrumbs.length - 1" class="text-concrete-400">/</span>
        </li>
      </ol>
    </nav>

    <!-- Title & Subtitle -->
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <div>
        <h1 class="page-title">{{ title }}</h1>
        <p v-if="subtitle" class="page-subtitle">{{ subtitle }}</p>
      </div>
      
      <!-- Actions Slot -->
      <div v-if="$slots.actions" class="flex items-center gap-3">
        <slot name="actions" />
      </div>
    </div>
  </div>
</template>
