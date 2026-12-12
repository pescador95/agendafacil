<template>
  <button class="toggle-btn" type="button" @click="$emit('toggle')">
    <img v-if="!show" alt="Mostrar senha" class="icon" src="@agendafacil/frontend/assets/icons/eye.svg"/>
    <img v-else alt="Ocultar senha" class="icon" src="@agendafacil/frontend/assets/icons/eye-closed.svg"/>
  </button>
</template>

<script lang="ts" setup>
defineProps({
  show: {type: Boolean, required: true},
})
defineEmits(['toggle'])
</script>

<style scoped>
.toggle-btn {
  background: none;
  padding: 0;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.toggle-btn:focus {
  outline: none;
}

.icon {
  width: 1.25rem;
  height: 1.25rem;
  opacity: 0.8;
  transition: opacity 0.3s ease;
}
</style>
