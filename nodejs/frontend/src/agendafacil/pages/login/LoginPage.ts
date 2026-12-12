import { defineComponent, ref } from 'vue'
import InputField from '@agendafacil/frontend/components/inputField/InputField.vue'
import Button from '@agendafacil/frontend/components/button/Button.vue'
import Select from '@agendafacil/frontend/components/select/Select.vue'
import { login } from '@agendafacil/frontend/utils/authService.js'
import Toast from '@agendafacil/frontend/components/toast/Toast.vue'
import router from '@/agendafacil/router/index.js'
import { isValidLogin, verifyMinLengthPass } from '@agendafacil/frontend/utils/validators.js'
import {
  MSG_ERROR_MIN_LENGHT_PASS,
  MSG_ERROR_MIN_LENGHT_USERNAME,
} from '@agendafacil/frontend/utils/enums/enums.js'
import { endpoints } from '@agendafacil/core/endpoints/endpoints.js'

const user = ref('')
const password = ref('')

const handleLogin = async () => {
  if (!isValidLogin(user.value)) {
    const response = [MSG_ERROR_MIN_LENGHT_USERNAME]
    Toast.methods?.error(response)
    return
  }

  if (verifyMinLengthPass(password.value)) {
    const response = [MSG_ERROR_MIN_LENGHT_PASS]
    Toast.methods?.error(response)
    return
  }

  try {
    let response = await login(user.value, password.value)
    Toast.methods?.info(response.messages)
    router.push(endpoints.agendafacil.agendamento.base)
  } catch (error) {
    Toast.methods?.error(error)
  }
}

function passwordVisibility() {
  const passwordInput = document.getElementById('password') as HTMLInputElement | null
  if (passwordInput) {
    passwordInput.type = passwordInput.type === 'password' ? 'text' : 'password'
  }
}

export default defineComponent({
  components: {
    InputField,
    Button,
    Select,
  },
  setup() {
    return {
      user,
      password,
      handleLogin,
      passwordVisibility,
    }
  },
})
