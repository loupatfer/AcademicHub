<script setup>
const props = defineProps({
  size: {
    type: String,
    default: 'md',
    validator: (v) => ['sm', 'md', 'lg'].includes(v)
  }
})

const sizeClasses = {
  sm: 'w-4 h-4 border-2',
  md: 'w-6 h-6 border-2',
  lg: 'w-10 h-10 border-3'
}
</script>

<template>
  <span 
    :class="[
      'inline-block rounded-full animate-spin',
      'border-concrete-300 border-t-concrete-900',
      sizeClasses[size]
    ]"
    role="status"
    aria-label="Loading"
  ></span>
</template>
