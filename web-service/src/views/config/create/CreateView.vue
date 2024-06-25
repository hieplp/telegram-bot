<script lang="ts" setup>
import UInput from '@/components/inputs/UInput.vue'
import { reactive } from 'vue'
import UTextarea from '@/components/inputs/UTextarea.vue'
import FullLayout from '@/components/layouts/FullLayout.vue'

const form = reactive({
  name: '',
  description: '',
  api: ''
})

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

const handleCreate = () => {
  console.log('Form Data: ', form)
}

</script>

<template>
  <FullLayout class="flex">
    <div class="flex flex-col space-y-3 p-6">
      <UInput
        label="Name"
        placeholder="blum_automation_bot"
        type="text"
        v-model="form.name"
      />

      <UTextarea
        label="Description"
        placeholder="Blum Automation Bot"
        v-model="form.description"
      />

      <UInput
        label="API"
        placeholder="/api/v1/config/1"
        type="text"
        v-model="form.api"
      />

      <div class="flex justify-end">
        <button
          class="btn btn-neutral"
          @click="handleCreate"
        >
          Create
        </button>
      </div>
    </div>
  </FullLayout>
</template>

<style scoped></style>
