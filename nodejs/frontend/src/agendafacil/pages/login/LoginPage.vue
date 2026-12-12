<template>
  <div class="container">
    <div class="login-page">
      <div class="login-left">
        <img alt="Agenda Fácil" src="@/agendafacil/assets/logo/logo.png" />
      </div>
      <div class="login-right">
        <h1>Login</h1>
        <InputField
          id="user"
          v-model="user"
          class="input-field input-field--full-width"
          placeholder="Usuário"
        />
        <InputField
          id="password"
          v-model="password"
          class="input-field input-field--full-width"
          placeholder="Senha"
          type="password"
        />

        <div class="sigin-button">
          <Button class="btn btn--primary" delay="2000" @click="handleLogin()">Entrar</Button>
          <div class="forgot-button">
            <RouterLink :to="{ name: 'Forgot' }" class="forgot-password">
              Esqueceu a senha?
            </RouterLink>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script src="./LoginPage.ts"></script>
<style scoped>
.login-page {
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

  .login-page {
    flex-direction: column;
    padding: 0 0 10px;
    overflow-x: hidden;
  }

  .login-left,
  .login-right {
    width: 100%;
    padding: 24px;
    box-sizing: border-box;
  }

  h1 {
    font-size: 1.5rem;
  }

  .forgot-password {
    font-size: 0.75rem;
  }
}

@media (max-width: 320px) {
  .login-left img {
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

.login-left {
  background-color: #f5f5f5;
  max-width: 300px;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.login-left img {
  width: 100%;
  height: auto;
  object-fit: contain;
}

.login-right {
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

.forgot-password {
  font-size: 0.875rem;
  color: var(--color-grey-900);
  text-decoration: underline;
  text-align: center;
}

*,
*::before,
*::after {
  box-sizing: border-box;
}

.sigin-button {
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
