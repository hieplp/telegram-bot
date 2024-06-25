<script lang="ts" setup>
import { EllipsisVerticalIcon } from '@heroicons/vue/24/solid'

export interface TbActionBtnProps {
  configId: string
}

const { configId } = defineProps<TbActionBtnProps>()
</script>

<template>
  <div class="dropdown dropdown-end">
    <div class="btn btn-ghost m-1" role="button" tabindex="0">
      <EllipsisVerticalIcon class="w-5 h-5" />
    </div>
    <ul class="dropdown-content menu bg-base-100 rounded z-[10] w-52 p-2 shadow" tabindex="0">
      <li>
        <a>Update</a>
      </li>
      <li><a>Detail</a></li>
      <li><a>Jobs</a></li>
      <li><a>Profiles</a></li>
      <li><a class="text-error">Remove</a></li>
    </ul>
  </div>
</template>

<style scoped></style>
