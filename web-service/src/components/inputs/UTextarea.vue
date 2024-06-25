<script lang="ts" setup>
import type { TextareaHTMLAttributes } from 'vue'

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
interface TextareaProps extends /* @vue-ignore */ TextareaHTMLAttributes {
  label: string
  placeholder?: string
}

defineProps<TextareaProps>()

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

const modelValue = defineModel<string>('modelValue', {})

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
</script>

<template>
  <label class="form-control w-full">
    <span class="label-text ml-1">{{ label }}</span>
    <textarea
      v-model="modelValue"
      :placeholder="placeholder"
      class="textarea textarea-bordered w-full mt-2 text-md"
    ></textarea>
  </label>
</template>

<style scoped>

</style>