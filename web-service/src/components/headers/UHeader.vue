<script lang="ts" setup>
import USideBar from '@/components/headers/USideBar.vue'
</script>

<template>
  <header
    class="shadow dark:border dark:bg-gray-800 dark:border-gray-700 justify-center flex w-full"
  >
    <div class="navbar max-w-6xl">
      <div class="flex-1">
        <a class="btn btn-ghost text-xl">Bot</a>
      </div>

      <div class="flex-none">
        <USideBar />
      </div>
    </div>
  </header>
</template>

<style scoped></style>
