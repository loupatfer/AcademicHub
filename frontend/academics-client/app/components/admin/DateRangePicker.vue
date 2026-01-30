<script setup>
const props = defineProps({
  modelValue: {
    type: Object,
    default: () => ({ start: null, end: null }),
  },
})

const emit = defineEmits(['update:modelValue', 'change'])

const startDate = ref(props.modelValue.start || '')
const endDate = ref(props.modelValue.end || '')

// Watch for external changes
watch(() => props.modelValue, (newVal) => {
  startDate.value = newVal.start || ''
  endDate.value = newVal.end || ''
}, { deep: true })

// Emit changes
watch([startDate, endDate], () => {
  if (startDate.value && endDate.value) {
    const value = { start: startDate.value, end: endDate.value }
    emit('update:modelValue', value)
    emit('change', value)
  }
})

// Quick presets
function setPreset(preset) {
  const today = new Date()
  const formatDate = (d) => d.toISOString().split('T')[0]
  
  let start, end
  end = formatDate(today)
  
  switch (preset) {
    case '7d':
      start = formatDate(new Date(today.setDate(today.getDate() - 6)))
      break
    case '30d':
      start = formatDate(new Date(today.setDate(today.getDate() - 29)))
      break
    case '90d':
      start = formatDate(new Date(today.setDate(today.getDate() - 89)))
      break
    case 'ytd':
      start = `${new Date().getFullYear()}-01-01`
      break
    default:
      return
  }
  
  startDate.value = start
  endDate.value = formatDate(new Date())
}
</script>

<template>
  <div class="flex flex-col sm:flex-row gap-2 items-start sm:items-center">
    <!-- Quick presets -->
    <div class="flex gap-1">
      <button 
        type="button"
        class="px-2 py-1 text-xs font-mono border-2 border-concrete-300 hover:border-rust-500 
               hover:bg-rust-50 transition-colors"
        @click="setPreset('7d')"
      >
        7D
      </button>
      <button 
        type="button"
        class="px-2 py-1 text-xs font-mono border-2 border-concrete-300 hover:border-rust-500 
               hover:bg-rust-50 transition-colors"
        @click="setPreset('30d')"
      >
        30D
      </button>
      <button 
        type="button"
        class="px-2 py-1 text-xs font-mono border-2 border-concrete-300 hover:border-rust-500 
               hover:bg-rust-50 transition-colors"
        @click="setPreset('90d')"
      >
        90D
      </button>
      <button 
        type="button"
        class="px-2 py-1 text-xs font-mono border-2 border-concrete-300 hover:border-rust-500 
               hover:bg-rust-50 transition-colors"
        @click="setPreset('ytd')"
      >
        YTD
      </button>
    </div>

    <!-- Custom date inputs -->
    <div class="flex items-center gap-2">
      <input
        v-model="startDate"
        type="date"
        class="px-2 py-1 text-sm font-mono border-2 border-concrete-300 
               focus:border-rust-500 focus:outline-none"
        :max="endDate || undefined"
      />
      <span class="text-concrete-500 font-mono">to</span>
      <input
        v-model="endDate"
        type="date"
        class="px-2 py-1 text-sm font-mono border-2 border-concrete-300 
               focus:border-rust-500 focus:outline-none"
        :min="startDate || undefined"
      />
    </div>
  </div>
</template>
