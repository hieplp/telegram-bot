<script lang="ts" setup>
import { computed } from 'vue'

type UPaginationProps = {
  total: number
  current: number
  pageRange: number
  pageSize: number
}

const { total, current, pageRange, pageSize } = defineProps<UPaginationProps>()

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const emit = defineEmits(['page-changed'])

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

const totalPages = computed(() => Math.ceil(total / pageSize))

const rangeStart = computed(() => {
  const start = current - pageRange
  return start > 0 ? start : 1
})

const rangeEnd = computed(() => {
  const end = current + pageRange
  return end < totalPages.value ? end : totalPages.value
})

const renderPages = computed(() => {
  const pages = []
  for (let i = rangeStart.value; i <= rangeEnd.value; i++) {
    pages.push(i)
  }
  return pages
})

const hasFirst = computed(() => rangeStart.value !== 1 && totalPages.value - 2 > pageRange)

const hasLast = computed(
  () => rangeEnd.value < totalPages.value && totalPages.value - 2 > pageRange
)

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const selectPage = (page: number) => {
  emit('page-changed', page)
}

const nextPage = () => {
  if (current < totalPages.value) {
    selectPage(current + 1)
  }
}

const prevPage = () => {
  if (current > 1) {
    selectPage(current - 1)
  }
}
</script>

<template>
  <div class="join">
    <button class="join-item btn" @click="prevPage">«</button>

    <template v-if="hasFirst">
      <button class="join-item btn" @click="1">1</button>
      <button class="join-item btn btn-disabled">...</button>
    </template>

    <button v-for="page in renderPages" :key="page" class="join-item btn" @click="selectPage(page)">
      {{ page }}
    </button>

    <template v-if="hasLast">
      <button class="join-item btn btn-disabled">...</button>
      <button v-if="totalPages - 1 > 1" class="join-item btn" @click="selectPage(totalPages - 1)">
        {{ totalPages - 1 }}
      </button>
      <button class="join-item btn" @click="selectPage(totalPages)">{{ totalPages }}</button>
    </template>

    <button class="join-item btn" @click="nextPage">»</button>
  </div>
</template>

<style scoped></style>
