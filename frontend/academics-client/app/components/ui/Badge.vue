<script setup>
const props = defineProps({
  variant: {
    type: String,
    default: 'default',
    validator: (v) => ['default', 'primary', 'success', 'warning', 'danger'].includes(v)
  }
})

const variantClasses = {
  default: 'badge-default',
  primary: 'badge-primary',
  success: 'badge-success',
  warning: 'badge-warning',
  danger: 'badge-danger'
}
</script>

<template>
  <span :class="['badge', variantClasses[variant]]">
    <slot />
  </span>
</template>
