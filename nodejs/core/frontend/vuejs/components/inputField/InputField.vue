<template>
  <div class="input-field">
    <template v-if="type === 'select-multi'">
      <SelectMulti
          :id="id"
          :error="error || (required && isEmpty)"
          :label="placeholder || label"
          :model-value="Array.isArray(internalValue) ? internalValue : []"
          :options="options"
          :required="required"
          @change="$emit('change', internalValue)"
          @update:model-value="updateValue"
      />
    </template>

    <template v-else>
      <div
          :class="{
          'input-error': error || (required && isEmpty),
          'input-active': isActive
        }"
          class="input-box"
      >
        <label :for="id" class="floating-label">
          {{ placeholder || label }}
        </label>

        <span v-if="required && isEmpty && type !== 'date'" class="required-asterisk">*</span>

        <input
            :id="id"
            :type="type === 'password' && showPassword ? 'text' : type"
            :value="internalValue"
            v-bind="$attrs"
            @blur="isFocused = false"
            @focus="isFocused = true"
            @input="updateValue(($event.target as HTMLInputElement).value)"
        />

        <TogglePassword
            v-if="type === 'password'"
            :show="showPassword"
            class="toggle-password"
            @toggle="togglePassword"
        />
      </div>
    </template>
  </div>
</template>

<script lang="ts">
import {computed, defineComponent, type PropType, ref, watch} from 'vue'
import SelectMulti from '@agendafacil/frontend/components/select/SelectMulti.vue'
import TogglePassword from '@agendafacil/frontend/components/inputField/TogglePassword.vue'

interface Option {
  value: string | number
  title: string
  subtitle?: string
}

export default defineComponent({
  name: 'InputField',
  components: {SelectMulti, TogglePassword},
  props: {
    id: {type: String, required: true},
    label: {type: String, required: false},
    type: {type: String, default: 'text'},
    modelValue: {
      type: [String, Number, Array] as PropType<string | number | Option[]>,
      default: '',
    },
    required: {type: Boolean, default: false},
    options: {type: Array as PropType<Option[]>, default: () => []},
    placeholder: {type: String, default: ''},
    error: {type: Boolean, default: false},
  },
  emits: ['update:modelValue', 'change'],
  setup(props, {emit}) {
    const internalValue = ref<string | number | Option[]>(props.modelValue)
    const showPassword = ref(false)
    const isFocused = ref(false)

    const isEmpty = computed(() => {
      if (props.type === 'select-multi') {
        return (
            !internalValue.value ||
            (Array.isArray(internalValue.value) && internalValue.value.length === 0)
        )
      }
      return internalValue.value === '' || internalValue.value == null
    })

    const isActive = computed(() => {
      if (props.type === 'date') return true
      return isFocused.value || !isEmpty.value
    })

    const updateValue = (val: string | number | Option[]) => {
      internalValue.value = val
      emit('update:modelValue', val)
      emit('change', val)
    }

    const togglePassword = () => {
      showPassword.value = !showPassword.value
    }

    watch(
        () => props.modelValue,
        (val) => {
          internalValue.value = val
        }
    )

    return {
      internalValue,
      updateValue,
      isEmpty,
      isActive,
      showPassword,
      togglePassword,
      isFocused,
    }
  },
})
</script>

<style scoped>
.input-field {
  width: 100%;
}

.input-box {
  position: relative;
}

.input-box input {
  width: 100%;
  padding: 16px 12px 6px;
}

.floating-label {
  position: absolute;
  left: 12px;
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

.input-active .floating-label {
  left: 0px;
  top: -10px;
  font-size: 12px;
  background: none;
  color: var(--color-primary);
  border-radius: 4px;
}

.input-error .floating-label {
  color: var(--color-danger, #e53935);
}

.required-asterisk {
  position: absolute;
  left: 8px;
  top: 6px;
  color: var(--color-danger, #e53935);
  margin-right: 4px;
}

.toggle-password {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
}
</style>
