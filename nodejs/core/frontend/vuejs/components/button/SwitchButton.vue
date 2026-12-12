<template>
  <div
      :class="{ disabled }"
      class="switch-container"
      @click="toggle"
  >
    <div :class="{ on: isOn }" class="switch-track">
      <div :class="{ on: isOn }" class="switch-thumb"></div>
    </div>
    <span class="switch-label">{{ isOn ? labelOn : labelOff }}</span>
  </div>
</template>

<script lang="ts">
import {defineComponent, ref, watch} from 'vue'

export default defineComponent({
  name: 'SwitchButton',
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    labelOn: {
      type: String,
      default: 'ON',
    },
    labelOff: {
      type: String,
      default: 'OFF',
    },
    disabled: {
      type: Boolean,
      default: false,
    },
  },
  emits: ['update:modelValue', 'change'],
  setup(props, {emit}) {
    const isOn = ref<boolean>(props.modelValue)

    const toggle = (): void => {
      if (props.disabled) return
      isOn.value = !isOn.value
      emit('update:modelValue', isOn.value)
      emit('change', isOn.value)
    }

    watch(
        () => props.modelValue,
        (val) => {
          isOn.value = val
        },
    )

    return {isOn, toggle}
  },
})
</script>

<style scoped>
.switch-container {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  user-select: none;
}

.switch-container.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.switch-track {
  width: 40px;
  height: 20px;
  background-color: var(--color-grey-600);
  border-radius: 12px;
  position: relative;
  transition: background-color 0.2s;
}

.switch-track.on {
  background-color: var(--color-success);
}

.switch-thumb {
  width: 16px;
  height: 16px;
  background-color: white;
  border-radius: 50%;
  position: absolute;
  top: 2px;
  left: 2px;
  transition: transform 0.2s;
}

.switch-thumb.on {
  transform: translateX(20px);
}

.switch-label {
  font-size: 0.875rem;
  color: var(--color-grey-900);
}
</style>
