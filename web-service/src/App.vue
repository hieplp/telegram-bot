<script lang="ts" setup>
import UHeader from '@/components/headers/UHeader.vue'
import UFooter from '@/components/footers/UFooter.vue'
</script>

<template>
  <div class="flex flex-col bg-gray-50 dark:bg-gray-900 min-h-screen">
    <UHeader />
    <main class="flex flex-col flex-grow container max-w-6xl mx-auto py-4">
      <RouterView />
    </main>
    <UFooter />
  </div>
</template>

<style scoped></style>
