<script setup>
const props = defineProps({
  name: {
    type: String,
    default: ''
  },
  src: {
    type: String,
    default: ''
  },
  size: {
    type: String,
    default: 'md',
    validator: (v) => ['sm', 'md', 'lg', 'xl'].includes(v)
  }
})

const sizeClasses = {
  sm: 'avatar-sm',
  md: 'avatar-md',
  lg: 'avatar-lg',
  xl: 'avatar-xl'
}

const initials = computed(() => {
  if (!props.name) return '?'
  const parts = props.name.trim().split(/\s+/)
  if (parts.length === 1) {
    return parts[0].charAt(0).toUpperCase()
  }
  return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase()
})

const imageError = ref(false)

const showImage = computed(() => props.src && !imageError.value)

const handleError = () => {
  imageError.value = true
}
</script>

<template>
  <div :class="['avatar', sizeClasses[size]]">
    <img
      v-if="showImage"
      :src="src"
      :alt="name"
      class="w-full h-full object-cover"
      @error="handleError"
    />
    <span v-else>{{ initials }}</span>
  </div>
</template>
