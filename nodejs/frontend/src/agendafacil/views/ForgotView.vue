<template>
  <div class="forgot-view">
    <ForgotPage />
  </div>
</template>

<script setup>
import ForgotPage from '@/agendafacil/pages/forgot/ForgotPage.vue'
</script>

<style scoped>
.forgot-view {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: var(--color-white-off);
  width: 100%;
  overflow-x: hidden;
}
</style>
