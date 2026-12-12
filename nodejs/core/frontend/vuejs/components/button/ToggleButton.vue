<template>
  <button
      :class="['toggle-button', { active: isActive }]"
      :disabled="disabled"
      @click="toggle"
  >
    {{ isActive ? labels[0] : labels[1] }}
  </button>
</template>

<script lang="ts">
import {defineComponent, ref, watch} from 'vue'

export default defineComponent({
  name: 'ToggleButton',
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    labels: {
      type: Array as () => [string, string],
      default: () => ['Ativo', 'Inativo'],
    },
    disabled: {
      type: Boolean,
      default: false,
    },
  },
  emits: ['update:modelValue', 'change'],
  setup(props, {emit}) {
    const isActive = ref<boolean>(props.modelValue)

    const toggle = (): void => {
      if (props.disabled) return
      isActive.value = !isActive.value
      emit('update:modelValue', isActive.value)
      emit('change', isActive.value)
    }

    watch(
        () => props.modelValue,
        (val) => {
          isActive.value = val
        },
    )

    return {isActive, toggle}
  },
})
</script>

<style scoped>
.toggle-button {
  padding: 6px 14px;
  border: 1px solid var(--color-grey-500);
  border-radius: var(--radius-sm);
  background-color: var(--color-white-off);
  color: var(--color-grey-900);
  cursor: pointer;
  transition: all 0.2s;
}

.toggle-button.active {
  background-color: var(--color-success);
  color: var(--color-white-off);
  border-color: var(--color-success-dark);
}

.toggle-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
