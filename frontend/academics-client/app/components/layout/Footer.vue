<script setup>
const currentYear = new Date().getFullYear()
</script>

<template>
  <footer class="bg-concrete-200 border-t-2 border-concrete-300 mt-auto">
    <div class="container-brutal py-8">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
        <!-- Brand -->
        <div>
          <div class="flex items-center gap-3 mb-4">
            <div class="w-8 h-8 bg-concrete-900 flex items-center justify-center">
              <span class="font-mono font-bold text-concrete-50 text-sm">P</span>
            </div>
            <span class="font-mono font-bold text-concrete-800 uppercase tracking-wide">
              Publications
            </span>
          </div>
          <p class="text-sm text-concrete-600">
            Scientific Publications Management Platform. Share, discover, and collaborate on research.
          </p>
        </div>

        <!-- Quick Links -->
        <div>
          <h3 class="font-mono text-sm font-bold uppercase tracking-wide text-concrete-700 mb-4">
            Quick Links
          </h3>
          <ul class="space-y-2">
            <li>
              <NuxtLink to="/publications" class="text-sm text-concrete-600 hover:text-concrete-900 no-underline">
                Browse Publications
              </NuxtLink>
            </li>
            <li>
              <NuxtLink to="/tags" class="text-sm text-concrete-600 hover:text-concrete-900 no-underline">
                Explore Tags
              </NuxtLink>
            </li>
            <li>
              <NuxtLink to="/publications/upload" class="text-sm text-concrete-600 hover:text-concrete-900 no-underline">
                Upload Publication
              </NuxtLink>
            </li>
          </ul>
        </div>

        <!-- Info -->
        <div>
          <h3 class="font-mono text-sm font-bold uppercase tracking-wide text-concrete-700 mb-4">
            About
          </h3>
          <p class="text-sm text-concrete-600 mb-2">
            Built with Jakarta EE and Nuxt.js
          </p>
          <p class="text-sm text-concrete-600">
            DAE Project - ESTG/IPLeiria
          </p>
        </div>
      </div>

      <!-- Copyright -->
      <div class="mt-8 pt-6 border-t border-concrete-300">
        <p class="text-center text-sm text-concrete-500 font-mono">
          &copy; {{ currentYear }} Publications Platform. All rights reserved.
        </p>
      </div>
    </div>
  </footer>
</template>
