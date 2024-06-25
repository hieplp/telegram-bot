<script lang="ts" setup>
import ConfigTableHeader from '@/views/config/list/_components/ConfigTableHeader.vue'
import ConfigTableBody from '@/views/config/list/_components/ConfigTableBody.vue'
import type ConfigType from '@/types/config.type'

export interface ConfigTableProps {
  configs: ConfigType[]
}

const { configs } = defineProps<ConfigTableProps>()

</script>

<template>
  <table class="table table-pin-rows h-full">
    <ConfigTableHeader />
    <ConfigTableBody :configs="configs" />
  </table>
</template>

<style scoped></style>
