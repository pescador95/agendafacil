import { defineComponent, ref } from 'vue'
import InputField from '@agendafacil/frontend/components/inputField/InputField.vue'
import Button from '@agendafacil/frontend/components/button/Button.vue'
import Select from '@agendafacil/frontend/components/select/Select.vue'
import { recovery } from '@agendafacil/frontend/utils/authService.js'
import { getPathParam } from '@agendafacil/frontend/utils/contextHelpers.js'
import {
  MSG_ERROR_COMPARE_PASS,
  MSG_ERROR_MIN_LENGHT_PASS,
  TOKEN,
} from '@agendafacil/frontend/utils/enums/enums.js'
import Toast from '@agendafacil/frontend/components/toast/Toast.vue'
import { comparePasswords, verifyMinLengthPass } from '@agendafacil/frontend/utils/validators.js'
import router from '@/agendafacil/router/index.js'
import { endpoints } from '@agendafacil/core/endpoints/endpoints.js'

const confirmpassword = ref('')
const password = ref('')

const handleSubmmit = async () => {
  if (verifyMinLengthPass(password.value)) {
    const response = {
      message: MSG_ERROR_MIN_LENGHT_PASS,
    }

    Toast.methods?.error(response)
    return
  }

  if (comparePasswords(password.value, confirmpassword.value)) {
    const response = {
      message: MSG_ERROR_COMPARE_PASS,
    }

    Toast.methods?.error(response)
    return
  }

  let token = getPathParam(TOKEN)
  let response = await recovery(token, password.value)
  const data = await response.json()
  if (!response.ok) {
    Toast.methods?.error(data)
    return
  }
  Toast.methods?.success(data)
  router.push(endpoints.agendafacil.login.auth)
}

export default defineComponent({
  components: {
    InputField,
    Button,
    Select,
  },
  setup() {
    return {
      password,
      confirmpassword,
      handleSubmmit,
    }
  },
})
