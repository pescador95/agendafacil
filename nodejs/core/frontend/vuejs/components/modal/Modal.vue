<template>
  <transition name="modal-fade">
    <div v-if="show" class="modal-overlay">
      <div class="modal-content">
        <header class="modal-header">
          <slot name="header"></slot>
          <button class="modal-close" @click="$emit('close')">&times;</button>
        </header>

        <section class="modal-body">
          <slot name="body"></slot>
        </section>

        <footer class="modal-footer">
          <slot name="footer"></slot>
        </footer>
      </div>
    </div>
  </transition>
</template>

<script lang="ts">
import Button from '@agendafacil/frontend/components/button/Button.vue'
import InputField from '@agendafacil/frontend/components/inputField/InputField.vue'
import Select from '@agendafacil/frontend/components/select/Select.vue'
import Title from '@agendafacil/frontend/components/title/Title.vue'

export default {
  name: 'Modal',
  components: {
    Button,
    InputField,
    Select,
    Title,
  },
  props: {
    show: {
      type: Boolean,
      required: true,
    },
  },
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: var(--color-label);
  padding: var(--spacing-sm);
  overflow-y: auto;
}

.modal-content {
  background: var(--color-white-off);
  border-radius: var(--radius-md);
  max-width: 700px;
  width: 100%;
  padding: var(--spacing-lg);
  box-shadow: 0 10px 30px var(--modal-box-shadow);
  display: flex;
  flex-direction: column;
  position: relative;
  transition: transform var(--transition-medium),
  opacity var(--transition-medium);
}

.modal-fade-enter-active,
.modal-fade-leave-active {
  transition: opacity 0.25s ease,
  transform 0.25s ease;
}

.modal-fade-enter-from,
.modal-fade-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

.modal-fade-enter-to,
.modal-fade-leave-from {
  opacity: 1;
  transform: scale(1);
}
</style>
