<script setup>
const route = useRoute()

const links = [
  { 
    name: 'Dashboard', 
    to: '/admin', 
    icon: 'M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6',
    exact: true
  },
  { 
    name: 'Statistics', 
    to: '/admin/statistics', 
    icon: 'M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z'
  },
  { 
    name: 'Users', 
    to: '/admin/users', 
    icon: 'M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z'
  },
  { 
    name: 'Tags', 
    to: '/admin/tags', 
    icon: 'M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z'
  },
  { 
    name: 'Audit Logs', 
    to: '/admin/audit-logs', 
    icon: 'M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z'
  }
]

const isActive = (link) => {
  if (link.exact) {
    return route.path === link.to
  }
  return route.path.startsWith(link.to)
}
</script>

<template>
  <aside class="sidebar">
    <div class="p-4 border-b-2 border-concrete-300">
      <h2 class="font-mono text-sm font-bold uppercase tracking-wide text-concrete-600">
        Administration
      </h2>
    </div>
    
    <nav class="py-4">
      <NuxtLink
        v-for="link in links"
        :key="link.to"
        :to="link.to"
        :class="[
          isActive(link) ? 'sidebar-link-active' : 'sidebar-link'
        ]"
      >
        <div class="flex items-center gap-3">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="link.icon" />
          </svg>
          {{ link.name }}
        </div>
      </NuxtLink>
    </nav>
  </aside>
</template>
