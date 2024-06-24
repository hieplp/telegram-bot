<script lang="ts" setup>
import TblActionBtn from '@/views/config/components/TblActionBtn.vue'
import UPagination from '@/components/paginations/UPagination.vue'
import FullLayout from '@/components/layouts/FullLayout.vue'

type ConfigType = {
  configId: string
  name: string
  description: string
  api: string
}

const rows = [] as ConfigType[]

for (let i = 0; i < 100; i++) {
  rows.push({
    configId: i.toString(),
    name: `Config ${i}`,
    description: `Description ${i}`,
    api: `http://localhost:8080/api/v1/config/${i}`
  })
}
</script>

<template>
  <FullLayout>
    <div class="relative flex flex-1 max-h-[83vh] overflow-auto">
      <table class="table table-md table-pin-rows h-full">
        <!-- Header -->
        <thead>
          <tr class="text-center">
            <th class="font-bold">#</th>
            <th class="">Name</th>
            <th class="">Description</th>
            <th class="">API</th>
            <th class="">Action</th>
          </tr>
        </thead>
        <!-- End Of Header -->

        <!-- Body -->
        <tbody>
          <tr v-for="(row, index) in rows" :key="row.configId" class="text-center p-0">
            <td class="font-bold text-gray-600">{{ index + 1 }}</td>
            <td>{{ row.name }}</td>
            <td>{{ row.description }}</td>
            <td>{{ row.api }}</td>

            <td class="flex items-center justify-center">
              <TblActionBtn :config-id="row.configId" />
            </td>
          </tr>
        </tbody>
        <!-- End Of Body -->
      </table>
    </div>

    <div class="flex justify-center mb-">
      <UPagination
        :current="2"
        :onPageChanged="console.log"
        :page-range="1"
        :page-size="1"
        :total="100"
      />
    </div>
  </FullLayout>
</template>

<style scoped></style>
