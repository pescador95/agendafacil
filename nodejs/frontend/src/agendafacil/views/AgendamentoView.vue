<template>
  <div class="agendamento-view">
    <AgendamentoPage />
  </div>
</template>

<script setup>
import AgendamentoPage from '@/agendafacil/pages/agendamento/AgendamentoPage.vue'
</script>

<style scoped>
.agendamento-view {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: var(--color-white-off);
  width: 100%;
  overflow-x: hidden;
}
</style>
