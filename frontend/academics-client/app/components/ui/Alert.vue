<script setup>
const props = defineProps({
  variant: {
    type: String,
    default: "info",
    validator: (v) => ["info", "success", "warning", "danger"].includes(v),
  },
  dismissible: {
    type: Boolean,
    default: false,
  },
  title: {
    type: String,
    default: "",
  },
  showIcon: {
    type: Boolean,
    default: true,
  },
});

const emit = defineEmits(["dismiss"]);

const visible = ref(true);

const variantClasses = {
  info: "alert-info",
  success: "alert-success",
  warning: "alert-warning",
  danger: "alert-danger",
};

const icons = {
  info: "M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z",
  success: "M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z",
  warning:
    "M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z",
  danger:
    "M10 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2m7-2a9 9 0 11-18 0 9 9 0 0118 0z",
};

const dismiss = () => {
  visible.value = false;
  emit("dismiss");
};
</script>

<template>
  <Transition
    enter-active-class="transition-opacity duration-200"
    leave-active-class="transition-opacity duration-200"
    enter-from-class="opacity-0"
    leave-to-class="opacity-0"
  >
    <div v-if="visible" :class="['alert', variantClasses[variant]]">
      <div class="flex items-start gap-3">
        <svg
          v-if="showIcon"
          class="w-5 h-5 flex-shrink-0 mt-0.5"
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
        >
          <path
            stroke-linecap="round"
            stroke-linejoin="round"
            stroke-width="2"
            :d="icons[variant]"
          />
        </svg>
        <div class="flex-1 min-w-0">
          <p v-if="title" class="font-mono font-bold uppercase text-sm mb-1">
            {{ title }}
          </p>
          <div class="text-sm">
            <slot />
          </div>
        </div>
        <button
          v-if="dismissible"
          type="button"
          class="flex-shrink-0 p-1 text-concrete-500 hover:text-concrete-900 transition-colors"
          @click="dismiss"
        >
          <svg
            class="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="square"
              stroke-width="2"
              d="M6 6l12 12M6 18L18 6"
            />
          </svg>
        </button>
      </div>
    </div>
  </Transition>
</template>
