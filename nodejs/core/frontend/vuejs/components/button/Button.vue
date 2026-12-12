<template>
  <button
      :class="['btn', btnClass, { 'btn--disabled': disabled || isThrottled }]"
      :disabled="disabled || isThrottled"
      :style="customStyle"
      class="btn"
      @click="handleClick"
  >
    <slot/>
  </button>
</template>

<script lang="ts">
import {computed, defineComponent, ref} from 'vue'

export default defineComponent({
  name: 'Button',
  props: {
    type: {
      type: String as () => string,
      default: 'primary',
    },
    disabled: {
      type: Boolean as () => boolean,
      default: false,
    },
    delay: {
      type: String as () => string,
      default: '1500',
    },
    isThrottled: {
      type: Boolean as () => boolean,
      default: false,
    },
    bgColor: {
      type: String as () => string,
      default: '',
    },
    textColor: {
      type: String as () => string,
      default: '',
    },
  },
  emits: ['click'],
  setup(props, {emit}) {
    const isThrottled = ref(false)
    const btnClass = `btn--${props.type}`

    const customStyle = computed(() => {
      if (props.bgColor || props.textColor) {
        return {
          backgroundColor: props.bgColor || undefined,
          color: props.textColor || undefined,
        }
      }
      return {}
    })

    function handleClick(event: MouseEvent) {
      if (props.disabled || isThrottled.value) return

      isThrottled.value = true
      emit('click', event)

      setTimeout(() => {
        isThrottled.value = false
      }, Number(props.delay))
    }

    return {
      btnClass,
      handleClick,
      customStyle,
      isThrottled,
    }
  },
})
</script>