<script lang="ts" setup>
import FullLayout from '@/components/layouts/FullLayout.vue'
import ConfigTable from '@/views/config/list/_components/ConfigTable.vue'
import CPagination from '@/components/paginations/UPagination.vue'

type ConfigType = {
  configId: string
  name: string
  description: string
  api: string
}

const configs = [] as ConfigType[]

for (let i = 0; i < 100; i++) {
  configs.push({
    configId: i.toString(),
    name: `Config ${i}`,
    description: `Description ${i}`,
    api: `http://localhost:8080/api/v1/config/${i}`
  })
}
</script>

<template>
  <FullLayout>
    <div class="relative flex flex-col flex-1 max-h-[83vh] overflow-auto">
      <ConfigTable :configs="configs" />
    </div>

    <div class="flex justify-center mb-">
      <CPagination
        :current-page="1"
        :page-range="3"
        :page-size="10"
        :total="100"
      />
    </div>
  </FullLayout>
</template>

<style scoped></style>
