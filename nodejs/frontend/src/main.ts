import '@agendafacil/frontend/assets/styles/main.css'
import '@/agendafacil/assets/styles/theme.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from '@/App.vue'
import router from '@/agendafacil/router'

const app = createApp(App)

app.use(createPinia())
app.use(router)

app.mount('#app')
