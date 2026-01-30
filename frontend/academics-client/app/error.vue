<script setup>
const error = useError();
</script>

<template>
  <div
    class="min-h-screen bg-concrete-100 flex flex-col items-center justify-center p-8"
  >
    <img src="/dud.png" alt="Nothing to see here" class="w-64 h-auto mb-8" />
    <h1 class="font-mono text-2xl font-bold uppercase text-concrete-900 mb-4">
      404
    </h1>
    <p class="font-mono text-lg text-concrete-600 mb-8">
      nothing to see here, only the dud
    </p>
    <NuxtLink to="/" class="btn-primary no-underline"> Go Home </NuxtLink>
  </div>
</template>
