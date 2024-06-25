<script lang="ts" setup>
import { ChevronLeftIcon, ChevronRightIcon } from '@heroicons/vue/24/solid'
import { computed } from 'vue'

type PaginationProps = {
  total: number
  currentPage: number
  pageSize: number
}

const { total, currentPage, pageSize } = defineProps<PaginationProps>()

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const emit = defineEmits(['page-changed'])

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const totalPages = computed(() => Math.ceil(total / pageSize))

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

const setCurrentPage = (page: number) => {
  emit('page-changed', page)
}

</script>

<template>
  <div class="flex items-center justify-between border-t border-gray-700 py-3 w-full">
    <div class="hidden sm:flex sm:flex-1 sm:items-center sm:justify-between">
      <div>
        <p class="text-sm">
          Showing
          <span class="font-medium">
            {{ currentPage * pageSize + 1 }}
          </span>
          to
          <span class="font-medium">
            {{ (currentPage + 1) * pageSize }}
          </span>
          of
          <span class="font-medium">
            {{ total }}
          </span>
          results
        </p>
      </div>
      <div>
        <nav aria-label="Pagination" class="isolate inline-flex -space-x-px rounded-md shadow-sm join">

          <!-- Previous Button -->
          <button
            :disabled="currentPage === 0"
            class="btn join-item text-lg"
            @click="setCurrentPage(currentPage - 1)"
          >
            <ChevronLeftIcon class="h-4 w-4" />
          </button>
          <!-- End of Previous Button -->

          <!-- First -->
          <button
            class="btn join-item"
            @click="setCurrentPage(1)"
          >
            1
          </button>
          <!-- End of First -->

          <!-- Second -->
          <button
            v-if="currentPage < 3 || currentPage > (totalPages - 2)"
            class="btn join-item"
            @click="setCurrentPage(2)"
          >
            2
          </button>
          <!-- End of Second -->

          <!-- Show when currentPage is in range [3,...,(totalPages - 2)] -->
          <template v-if="currentPage >= 3 && currentPage <= (totalPages - 2)">
            <button class="btn join-item">
              {{ currentPage - 1 }}
            </button>

            <button class="btn join-item">
              {{ currentPage }}
            </button>

            <button class="btn join-item">
              {{ currentPage + 1 }}
            </button>
          </template>

          <!-- Show when there are more than 4 pages -->
          <button
            v-if="totalPages > 4"
            class="btn join-item disabled"
          >
            ...
          </button>

          <!--
               Second last. Will be showed when currentPage is 1, 2, (totalPage -1), totalPages.
               And there are more than 4 pages
          -->
          <button
            v-if="(currentPage < 3 || currentPage > (totalPages -2)) && totalPages > 3"
            class="btn join-item"
            @click="setCurrentPage(totalPages - 1)"
          >
            {{ totalPages - 1 }}
          </button>

          <!--
                Last. Will be showed when currentPage is 1, 2, (totalPage -1), totalPages.
                And there are more than 3 pages
           -->
          <button
            v-if="totalPages > 2"
            class="btn join-item"
            @click="setCurrentPage(totalPages)"
          >
            {{ totalPages }}
          </button>

          <!-- Previous Button -->
          <button
            :disabled="currentPage === totalPages"
            class="btn join-item"
            @click="setCurrentPage(currentPage + 1)"
          >
            <ChevronRightIcon class="h-4 w-4" />
          </button>

        </nav>
      </div>
    </div>
  </div>
</template>

<style scoped></style>
