<script setup>
const props = defineProps({
  modelValue: {
    type: Number,
    default: 0
  },
  readonly: {
    type: Boolean,
    default: false
  },
  maxStars: {
    type: Number,
    default: 5
  },
  size: {
    type: String,
    default: 'md',
    validator: (v) => ['sm', 'md', 'lg'].includes(v)
  },
  showValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue'])

const hoverValue = ref(0)

const sizeClasses = {
  sm: 'w-4 h-4',
  md: 'w-6 h-6',
  lg: 'w-8 h-8'
}

const setRating = (value) => {
  if (!props.readonly) {
    emit('update:modelValue', value)
  }
}

const setHover = (value) => {
  if (!props.readonly) {
    hoverValue.value = value
  }
}

const clearHover = () => {
  hoverValue.value = 0
}

const getStarClass = (index) => {
  const value = hoverValue.value || props.modelValue
  return index <= value ? 'text-rust-500' : 'text-concrete-400'
}
</script>

<template>
  <div class="inline-flex items-center gap-1">
    <button
      v-for="index in maxStars"
      :key="index"
      type="button"
      :disabled="readonly"
      :class="[
        'transition-colors duration-150',
        readonly ? 'cursor-default' : 'cursor-pointer hover:scale-110',
        getStarClass(index)
      ]"
      @click="setRating(index)"
      @mouseenter="setHover(index)"
      @mouseleave="clearHover"
    >
      <svg 
        :class="sizeClasses[size]" 
        fill="currentColor" 
        viewBox="0 0 24 24"
      >
        <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z" />
      </svg>
    </button>
    <span 
      v-if="showValue" 
      class="ml-2 font-mono text-sm text-concrete-600"
    >
      {{ modelValue.toFixed(1) }}
    </span>
  </div>
</template>
