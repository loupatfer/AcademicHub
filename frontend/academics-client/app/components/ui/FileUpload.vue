<script setup>
const props = defineProps({
  accept: {
    type: String,
    default: '*'
  },
  multiple: {
    type: Boolean,
    default: false
  },
  maxSize: {
    type: Number,
    default: 10 * 1024 * 1024 // 10MB
  },
  disabled: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['select', 'error'])

const isDragging = ref(false)
const fileInput = ref(null)

const formatSize = (bytes) => {
  if (bytes === 0) return '0 Bytes'
  const k = 1024
  const sizes = ['Bytes', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const validateFiles = (files) => {
  const validFiles = []
  const errors = []

  for (const file of files) {
    if (file.size > props.maxSize) {
      errors.push(`${file.name} exceeds maximum size of ${formatSize(props.maxSize)}`)
      continue
    }
    validFiles.push(file)
  }

  if (errors.length) {
    emit('error', errors)
  }

  return validFiles
}

const handleFiles = (files) => {
  const validFiles = validateFiles(Array.from(files))
  if (validFiles.length) {
    emit('select', props.multiple ? validFiles : validFiles[0])
  }
}

const onDrop = (event) => {
  event.preventDefault()
  isDragging.value = false
  if (!props.disabled) {
    handleFiles(event.dataTransfer.files)
  }
}

const onDragOver = (event) => {
  event.preventDefault()
  if (!props.disabled) {
    isDragging.value = true
  }
}

const onDragLeave = () => {
  isDragging.value = false
}

const onClick = () => {
  if (!props.disabled) {
    fileInput.value?.click()
  }
}

const onFileChange = (event) => {
  handleFiles(event.target.files)
  event.target.value = '' // Reset to allow selecting the same file again
}
</script>

<template>
  <div
    :class="[
      'upload-zone',
      { 'upload-zone-active': isDragging },
      { 'opacity-50 cursor-not-allowed': disabled }
    ]"
    @drop="onDrop"
    @dragover="onDragOver"
    @dragleave="onDragLeave"
    @click="onClick"
  >
    <input
      ref="fileInput"
      type="file"
      class="hidden"
      :accept="accept"
      :multiple="multiple"
      :disabled="disabled"
      @change="onFileChange"
    />
    
    <svg class="w-12 h-12 text-concrete-400 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
      <path stroke-linecap="square" stroke-width="2" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
    </svg>
    
    <p class="font-mono text-sm font-bold uppercase text-concrete-700 mb-2">
      <slot name="title">Drop files here or click to upload</slot>
    </p>
    
    <p class="text-sm text-concrete-500">
      <slot name="description">
        Max file size: {{ formatSize(maxSize) }}
      </slot>
    </p>
  </div>
</template>
