<script lang="ts" setup>
import { type InputHTMLAttributes } from 'vue'

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
interface InputProps extends /* @vue-ignore */ InputHTMLAttributes {
  label: string,
  placeholder?: string,
  type?: 'text' | 'password' | 'email' | 'number' | 'tel' | 'url',
}

defineProps<InputProps>()

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

const modelValue = defineModel<string>('modelValue', {})

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

</script>

<template>
  <label class="form-control w-full">
    <span class="label-text ml-1">{{ label }}</span>
    <input
      v-model="modelValue"
      :placeholder="placeholder ?? ''"
      :type="type ?? 'text'"
      class="input input-bordered input-md w-full mt-2"
    />
  </label>
</template>

<style scoped>

</style>