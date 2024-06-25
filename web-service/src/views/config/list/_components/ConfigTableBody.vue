<script lang="ts" setup>
import type ConfigType from '@/types/config.type'
import TblActionBtn from '@/views/config/list/_components/TblActionBtn.vue'

export interface ConfigTableBodyProps {
  configs: ConfigType[]
}

const { configs } = defineProps<ConfigTableBodyProps>()

</script>

<template>
  <tbody>
  <tr
    v-for="(config, index) in configs"
    :key="config.configId"
    class="text-center"
  >
    <td class="px-0 py-0">
      {{ index + 1 }}
    </td>

    <td class="px-0 py-0">
      {{ config.name }}
    </td>

    <td class="px-0 py-0">
      {{ config.description }}
    </td>

    <td class="px-0 py-0">
      {{ config.api }}
    </td>

    <td class="flex items-center justify-center px-0 py-0">
      <TblActionBtn :config-id="config.configId" />
    </td>
  </tr>
  </tbody>
</template>

<style scoped>

</style>