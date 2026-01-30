<script setup>
const props = defineProps({
  title: {
    type: String,
    required: true,
  },
  value: {
    type: [Number, String],
    required: true,
  },
  icon: {
    type: String,
    default: null,
  },
  trend: {
    type: Object,
    default: null,
    // Format: { value: 12, direction: 'up' | 'down', label: 'vs last week' }
  },
  loading: {
    type: Boolean,
    default: false,
  },
  color: {
    type: String,
    default: 'default',
    validator: (v) => ['default', 'rust', 'success', 'warning'].includes(v),
  },
})

const colorClasses = {
  default: 'border-concrete-300 bg-concrete-50',
  rust: 'border-rust-300 bg-rust-50',
  success: 'border-green-300 bg-green-50',
  warning: 'border-yellow-300 bg-yellow-50',
}

const trendColorClasses = {
  up: 'text-green-600',
  down: 'text-red-600',
  neutral: 'text-concrete-500',
}

const formattedValue = computed(() => {
  if (typeof props.value === 'number') {
    if (props.value >= 1000000) {
      return (props.value / 1000000).toFixed(1) + 'M'
    }
    if (props.value >= 1000) {
      return (props.value / 1000).toFixed(1) + 'K'
    }
    if (Number.isInteger(props.value)) {
      return props.value.toLocaleString()
    }
    return props.value.toFixed(2)
  }
  return props.value
})
</script>

<template>
  <div 
    class="card p-4 border-2 transition-all duration-200 hover:shadow-md"
    :class="colorClasses[color]"
  >
    <!-- Loading state -->
    <div v-if="loading" class="animate-pulse">
      <div class="h-4 bg-concrete-200 rounded w-1/2 mb-2"></div>
      <div class="h-8 bg-concrete-200 rounded w-3/4 mb-2"></div>
      <div class="h-3 bg-concrete-200 rounded w-1/3"></div>
    </div>

    <!-- Content -->
    <div v-else>
      <!-- Header with icon and title -->
      <div class="flex items-center gap-2 mb-2">
        <svg 
          v-if="icon" 
          class="w-5 h-5 text-concrete-500" 
          fill="none" 
          stroke="currentColor" 
          viewBox="0 0 24 24"
        >
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="icon" />
        </svg>
        <span class="text-sm font-mono text-concrete-600 uppercase tracking-wide">
          {{ title }}
        </span>
      </div>

      <!-- Value -->
      <div class="text-3xl font-bold font-mono text-concrete-900 mb-1">
        {{ formattedValue }}
      </div>

      <!-- Trend indicator -->
      <div 
        v-if="trend" 
        class="flex items-center gap-1 text-sm font-mono"
        :class="trendColorClasses[trend.direction || 'neutral']"
      >
        <!-- Up arrow -->
        <svg 
          v-if="trend.direction === 'up'" 
          class="w-4 h-4" 
          fill="none" 
          stroke="currentColor" 
          viewBox="0 0 24 24"
        >
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 10l7-7m0 0l7 7m-7-7v18" />
        </svg>
        <!-- Down arrow -->
        <svg 
          v-else-if="trend.direction === 'down'" 
          class="w-4 h-4" 
          fill="none" 
          stroke="currentColor" 
          viewBox="0 0 24 24"
        >
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 14l-7 7m0 0l-7-7m7 7V3" />
        </svg>
        <span>{{ trend.value }}%</span>
        <span class="text-concrete-500">{{ trend.label }}</span>
      </div>
    </div>
  </div>
</template>
