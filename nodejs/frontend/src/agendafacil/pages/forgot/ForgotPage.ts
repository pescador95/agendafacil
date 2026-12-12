import { defineComponent, ref } from 'vue'
import InputField from '@agendafacil/frontend/components/inputField/InputField.vue'
import Button from '@agendafacil/frontend/components/button/Button.vue'
import Select from '@agendafacil/frontend/components/select/Select.vue'
import { forgot } from '@agendafacil/frontend/utils/authService.js'
import Toast from '@agendafacil/frontend/components/toast/Toast.vue'
import router from '@/agendafacil/router/index.js'
import { isValidEmail } from '@agendafacil/frontend/utils/validators.js'
import { MSG_ERROR_INVALID_EMAIL } from '@agendafacil/frontend/utils/enums/enums.js'
import { endpoints } from '@agendafacil/core/endpoints/endpoints.js'

const email = ref('')

const handleSubmmit = async () => {
  if (!isValidEmail(email.value)) {
    const response = {
      message: MSG_ERROR_INVALID_EMAIL,
    }

    Toast.methods?.error(response)
    return
  }

  let response = await forgot(email.value)
  const data = await response.json()
  if (!response.ok) {
    Toast.methods?.error(data)
    return
  }
  Toast.methods?.success(data)
  await router.push(endpoints.agendafacil.login.auth)
}
export default defineComponent({
  components: {
    InputField,
    Button,
    Select,
  },
  setup() {
    return {
      email,
      handleSubmmit,
    }
  },
})
