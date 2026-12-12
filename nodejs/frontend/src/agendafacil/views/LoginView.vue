<template>
  <div class="login-view">
    <LoginPage />
  </div>
</template>

<script setup>
import LoginPage from '@/agendafacil/pages/login/LoginPage.vue'
</script>

<style scoped>
.login-view {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: var(--color-white-off);
  width: 100%;
  overflow-x: hidden;
}
</style>
