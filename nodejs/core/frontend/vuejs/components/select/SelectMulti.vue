<template>
  <div ref="container" class="select-container">
    <label v-if="label" :for="id">{{ label }}</label>

    <div
        :class="[
        'select-box',
        'multi',
        { 'select-error': required && selectedValues.length === 0 },
      ]"
        tabindex="0"
        @click="toggleDropdown"
    >
      <div class="selected">
        <div class="title">
          <span v-if="required && selectedValues.length === 0" class="required-asterisk">*</span>
          <template v-if="selectedValues.length">
            <span v-for="(val, index) in selectedValues" :key="index" class="multi-chip">
              {{ val.title }}
            </span>
          </template>
          <template v-else>
            <span class="placeholder">{{ placeholder }}</span>
          </template>
        </div>
      </div>

      <span
          v-if="selectedValues.length"
          class="clear-btn"
          title="Limpar seleção"
          @click.stop="clearSelection"
      >
        &times;
      </span>

      <span v-else class="arrow">&#9662;</span>
    </div>

    <ul v-if="open" class="options">
      <li v-if="!options || options.length === 0" class="no-options">
        Não há registro disponível
      </li>

      <li
          v-for="option in options"
          :key="option.value"
          :class="{
          selected: selectedValues.some((val) => String(val.value) === String(option.value)),
        }"
          @click="toggleOption(option)"
      >
        <div class="title">{{ option.title }}</div>
        <div v-if="option.subtitle" class="subtitle">{{ option.subtitle }}</div>
      </li>
    </ul>
  </div>
</template>

<script lang="ts">
import {defineComponent, onBeforeUnmount, onMounted, ref, watch} from 'vue'

interface Option {
  value: string | number
  title: string
  subtitle?: string
}

export default defineComponent({
  name: 'SelectMulti',
  props: {
    id: {type: String, required: true},
    label: {type: String, required: false},
    options: {type: Array as () => Option[], required: true},
    placeholder: {type: String, default: 'Selecione...'},
    modelValue: {type: Array as () => Option[], default: () => []},
    required: {type: Boolean, default: false},
  },
  emits: ['update:modelValue', 'click', 'change'],
  setup(props, {emit}) {
    const selectedValues = ref<Option[]>([...props.modelValue])
    const open = ref(false)
    const container = ref<HTMLElement | null>(null)

    const toggleDropdown = () => {
      open.value = !open.value
      emit('click')
    }

    const toggleOption = (option: Option) => {
      const index = selectedValues.value.findIndex(
          (val) => String(val.value) === String(option.value)
      )
      if (index >= 0) {
        selectedValues.value.splice(index, 1)
      } else {
        selectedValues.value.push(option)
      }
      emitChange()
    }

    const clearSelection = () => {
      selectedValues.value = []
      emitChange()
    }

    const emitChange = () => {
      emit('update:modelValue', selectedValues.value)
      emit('change', selectedValues.value)
    }

    const handleClickOutside = (event: MouseEvent) => {
      if (container.value && !container.value.contains(event.target as Node)) {
        open.value = false
      }
    }

    onMounted(() => {
      document.addEventListener('click', handleClickOutside)
    })

    onBeforeUnmount(() => {
      document.removeEventListener('click', handleClickOutside)
    })

    watch(
        () => props.modelValue,
        (val) => {
          selectedValues.value = [...val]
        }
    )

    return {
      selectedValues,
      open,
      container,
      toggleDropdown,
      toggleOption,
      clearSelection,
      id: props.id,
      label: props.label,
      placeholder: props.placeholder,
      required: props.required,
      options: props.options,
    }
  },
})
</script>

<style scoped>
.select-box.multi .selected {
  flex-wrap: wrap;
  gap: var(--spacing-xs);
}

.multi-chip {
  display: inline-flex;
  align-items: center;
  background-color: var(--color-primary-light);
  border: 1px solid var(--color-ice);
  color: var(--color-primary);
  border-radius: var(--radius-sm);
  padding: 2px 6px;
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  margin: 2px 4px 2px 0;
  cursor: default;
  user-select: none;
  transition: background 0.2s ease;
}

.multi-chip:hover {
  background-color: var(--color-primary);
  color: var(--color-white-off);
}
</style>
