<template>
  <div class="container">
    <div class="forgot-page">
      <div class="forgot-left">
        <img alt="Agenda Fácil" src="@/agendafacil/assets/logo/logo.png" />
      </div>
      <div class="forgot-right">
        <h1>Esqueceu a senha?</h1>
        <h2>
          Informe o seu e-mail ou login de acesso cadastrado para enviarmos um link para a
          recuperação da senha.
        </h2>
        <InputField
          id="email"
          v-model="email"
          class="input-field input-field--full-width"
          placeholder="E-mail"
        />
        <Button :disabled="!email" class="btn btn--primary" delay="4000" @click="handleSubmmit()"
          >Enviar
        </Button>
        <div class="forgot-button">
          <RouterLink :to="{ name: 'Auth' }" class="forgot-password">
            Deseja fazer login?
          </RouterLink>
        </div>
      </div>
    </div>
  </div>
</template>

<script src="./ForgotPage.ts"></script>
<style scoped>
.forgot-page {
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

  .forgot-page {
    flex-direction: column;
    padding: 0 0 10px;
    overflow-x: hidden;
  }

  .forgot-left,
  .forgot-right {
    width: 100%;
    padding: 15px;
    box-sizing: border-box;
  }

  h1 {
    font-size: 1.5rem;
  }
}

@media (max-width: 320px) {
  .forgot-left img {
    width: 100%;
    height: auto;
  }

  h1 {
    font-size: 1.25rem;
  }

  .forgot-password {
    font-size: 0.7rem;
  }
}

.forgot-left {
  background-color: #f5f5f5;
  max-width: 300px;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.forgot-left img {
  width: 100%;
  height: auto;
  object-fit: contain;
}

.forgot-right {
  background-color: var(--color-white-off);
  max-width: 500px;
  width: 100%;
  gap: 0.5rem;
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

.forgot-button {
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

.forgot-content {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px 32px;
  margin-top: 20px;
  width: 100%;
  box-sizing: border-box;
}
</style>
