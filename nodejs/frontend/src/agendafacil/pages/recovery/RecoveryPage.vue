<template>
  <div class="container">
    <div class="recovery-page">
      <div class="recovery-left">
        <img alt="Agenda Fácil" src="@/agendafacil/assets/logo/logo.png" />
      </div>
      <div class="recovery-right">
        <h1>Digite a sua nova senha</h1>
        <InputField
          id="password"
          v-model="password"
          class="input-field input-field--full-width"
          placeholder="Senha"
          type="password"
        />
        <InputField
          id="confirmpassword"
          v-model="confirmpassword"
          class="input-field input-field--full-width"
          placeholder="Confirmar Senha"
          type="password"
        />
        <Button class="btn btn--primary" delay="3000" @click="handleSubmmit()">ALTERAR</Button>
        <div class="recover-button">
          <RouterLink :to="{ name: 'Auth' }" class="forgot-password">
            Deseja fazer login?
          </RouterLink>
        </div>
      </div>
    </div>
  </div>
</template>

<script src="./RecoveryPage.ts"></script>
<style scoped>
.recovery-page {
  display: flex;
  flex-direction: row;
  justify-content: center;
  align-items: center;
  height: 100vh;
  width: 100vw;
  background-color: var(--color-white-off);
  padding: 0;
  box-sizing: border-box;
  overflow: hidden;
  max-width: 100vw;
}

@media (max-width: 768px) {
  .container {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
  }

  .recovery-page {
    flex-direction: column;
    padding: 0 0 10px;
    overflow-x: hidden;
  }

  .recovery-left,
  .recovery-right {
    width: 100%;
    padding: 24px;
    box-sizing: border-box;
  }

  h1 {
    font-size: 1.5rem;
  }
}

@media (max-width: 320px) {
  .recovery-left img {
    width: 100%;
    height: auto;
  }

  h1 {
    font-size: 1.25rem;
  }

  .recovery-password {
    font-size: 0.7rem;
  }
}

.recovery-left {
  background-color: #f5f5f5;
  max-width: 300px;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.recovery-left img {
  width: 100%;
  height: auto;
  object-fit: contain;
}

.recovery-right {
  background-color: var(--color-white-off);
  max-width: 500px;
  width: 100%;
  gap: 1.5rem;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

h1 {
  font-size: 2rem;
  color: var(--color-grey-900);
  margin-bottom: 20px;
  text-align: center;
}

h2 {
  font-size: 1rem;
  color: var(--color-grey-900);
  margin-bottom: 20px;
  text-align: left;
}

*,
*::before,
*::after {
  box-sizing: border-box;
}

.recover-button {
  display: flex;
  flex-direction: column;
  width: 100%;
  margin-top: 1.5rem;
}

.input-field {
  width: 100%;
  height: 42px;
  box-sizing: border-box;
  font-size: 16px;
}

.btn {
  padding: 12px;
  justify-content: center;
}
</style>
