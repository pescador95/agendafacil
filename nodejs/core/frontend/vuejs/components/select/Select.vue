<template>
  <div
      ref="container"
      :class="{
      'select-disabled': disabled,
      'select-active': open || !!selectedValue,
      'select-error': error || (required && !selectedValue)
    }"
      class="select-container"
  >

    <label :for="id" class="floating-label">
      {{ placeholder || label }}
    </label>

    <div
        class="select-box"
        tabindex="0"
        @click="toggleDropdown"
    >
      <div class="selected">
        <div class="title">
          <span v-if="required && !selectedValue" class="required-asterisk">*</span>

          <span v-if="selectedOption">
            {{ selectedOption.title }}
            <small v-if="selectedOption.subtitle" class="subtitle">
              - {{ selectedOption.subtitle }}
            </small>
          </span>

          <span v-else class="placeholder">&nbsp;</span>
        </div>
      </div>

      <span
          v-if="!disabled && selectedValue"
          class="clear-btn"
          title="Limpar seleção"
          @click.stop="clearSelection"
      >
        &times;
      </span>

      <span v-else class="arrow">&#9662;</span>
    </div>

    <ul v-if="open" class="options">
      <li
          v-if="!options || options.length === 0"
          class="no-options"
      >
        Não há registro disponível
      </li>

      <li
          v-for="option in options"
          :key="option.value"
          :class="{ selected: String(option.value) === String(selectedValue) }"
          @click="selectOption(option)"
      >
        <div class="title">{{ option.title }}</div>
        <div v-if="option.subtitle" class="subtitle">{{ option.subtitle }}</div>
      </li>
    </ul>
  </div>
</template>

<script lang="ts">
import {computed, defineComponent, onBeforeUnmount, onMounted, ref, watch} from 'vue'

interface Option {
  value: string | number
  title: string
  subtitle?: string
}

export default defineComponent({
  name: 'Select',
  props: {
    id: {type: String, required: true},
    label: {type: String, required: false},
    options: {type: Array as () => Option[], required: true},
    placeholder: {type: String, default: 'Selecione...'},
    modelValue: {type: [String, Number], default: ''},
    required: {type: Boolean, default: false},
    error: {type: Boolean, default: false},
    disabled: {type: Boolean, default: false},
  },
  emits: ['update:modelValue', 'click', 'change'],
  setup(props, {emit}) {
    const selectedValue = ref(props.modelValue !== null ? String(props.modelValue) : null)
    const open = ref(false)
    const container = ref<HTMLElement | null>(null)

    const selectedOption = computed(() =>
        props.options.find(
            (o) => String(o.value) === String(selectedValue.value)
        )
    )

    const emitChange = () => {
      emit('update:modelValue', selectedValue.value || null)
      emit('change', selectedValue.value || null)
    }

    const toggleDropdown = () => {
      if (props.disabled) return
      open.value = !open.value
      emit('click')
    }

    const selectOption = (option: Option) => {
      if (props.disabled) return
      selectedValue.value = String(option.value)
      emitChange()
      open.value = false
    }

    const clearSelection = () => {
      if (props.disabled) return
      selectedValue.value = ''
      emit('update:modelValue', null)
      emit('change', null)
    }

    const resetSelect = () => {
      if (props.disabled) return
      selectedValue.value = ''
      emit('update:modelValue', null)
      emit('change', null)
    }

    const setSelect = (selected: string | number) => {
      if (props.disabled) return
      selectedValue.value = String(selected)
      emit('update:modelValue', selectedValue.value)
      emit('change', selectedValue.value)
    }


    const handleClickOutside = (event: MouseEvent) => {
      if (
          container.value &&
          !container.value.contains(event.target as Node)
      ) {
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
          selectedValue.value = String(val ?? '')
        }
    )

    return {
      selectedValue,
      selectedOption,
      open,
      container,
      toggleDropdown,
      selectOption,
      clearSelection,
      resetSelect,
      setSelect
    }
  },
})
</script>

<style scoped>
.select-container {
  position: relative;
  width: 100%;
}

.select-box {
  padding: 16px 12px 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.floating-label {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 14px;
  color: #888;
  pointer-events: none;
  transition: all 0.2s ease;
  background: none;
  padding: 0 6px;
  z-index: 1;
}

.select-active .floating-label {
  left: 0px;
  top: -10px;
  font-size: 12px;
  background: none;
  color: var(--color-primary);
  border-radius: 4px;
}

.select-error .floating-label {
  color: var(--color-danger, #e53935);
}

.required-asterisk {
  color: var(--color-danger, #e53935);
  margin-right: 4px;
}

.placeholder {
  color: transparent;
}

.clear-btn {
  cursor: pointer;
}

.options {
  margin-top: 4px;
}
</style>
