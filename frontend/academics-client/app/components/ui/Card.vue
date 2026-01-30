<script setup>
const props = defineProps({
  elevated: {
    type: Boolean,
    default: false
  },
  padding: {
    type: Boolean,
    default: true
  }
})
</script>

<template>
  <div 
    :class="[
      elevated ? 'card-elevated' : 'card',
      { '!p-0': !padding }
    ]"
  >
    <slot />
  </div>
</template>
