import Sidebar from '@agendafacil/frontend/components/sidebar/Sidebar.vue'
import Header from '@/agendafacil/components/header/Header.vue'
import Button from '@agendafacil/frontend/components/button/Button.vue'
import Table from '@agendafacil/frontend/components/table/Table.vue'
import InputField from '@agendafacil/frontend/components/inputField/InputField.vue'
import Select from '@agendafacil/frontend/components/select/Select.vue'
import Pagination from '@agendafacil/frontend/components/pagination/Pagination.vue'
import Title from '@agendafacil/frontend/components/title/Title.vue'
import LoadingOverlay from '@agendafacil/frontend/components/loading/LoadingOverlay.vue'
import Toast from '@agendafacil/frontend/components/toast/Toast.vue'
import { endpoints } from '@agendafacil/core/endpoints/endpoints.js'
import fetchWrapper from '@agendafacil/frontend/utils/fetchWrapper.js'
import { useRateLimit } from '@agendafacil/frontend/utils/composables/useRateLimit.js'
import SwitchButton from '@agendafacil/frontend/components/button/SwitchButton.vue'
import { defineComponent } from 'vue'

export default defineComponent({
  name: 'AdminConfigPage',
  components: {
    Sidebar,
    Header,
    Button,
    Table,
    InputField,
    Select,
    Pagination,
    Title,
    LoadingOverlay,
    SwitchButton,
    Toast,
  },
  data(): Record<string, any> {
    return {
      pageTitle: 'Configurações da Aplicação',
      configs: [],
      columns: ['id', 'Agenda Fácil URL', 'Profile', 'Schedule', 'traceMethods'],
      modal: {
        isVisible: false,
        isEdit: false,
        form: {},
        options: {
          profile: [
            { value: 'dev', title: 'Dev' },
            { value: 'prod', title: 'Prod' },
          ],
          boolean: [
            { value: true, title: 'Sim' },
            { value: false, title: 'Não' },
          ],
          organizacao: [],
        },
      },
      pageSize: 10,
      currentPage: 1,
      rows: 0,
      rateLimit: useRateLimit(800),
      isLoading: false,
    }
  },
  computed: {
    formattedConfigs() {
      return this.configs.map((c) => ({
        id: c.id,
        'Agenda Fácil URL': c.agendaFacilUrl,
        Profile: c.profile,
        Schedule: c.scheduleEnabled ? 'Ativo' : 'Inativo',
        traceMethods: c.traceMethods ? 'Sim' : 'Não',
      }))
    },
  },
  methods: {
    emptyForm() {
      return {
        id: null,
        agendaFacilUrl: '',
        scheduleEnabled: true,
        quarkusBaseUrl: '',
        whatsappBaseUrl: '',
        telegramBaseUrl: '',
        redisBaseUrl: '',
        emailUser: '',
        emailPassword: '',
        profile: 'dev',
        traceMethods: false,
      }
    },

    async fetchConfigs() {
      this.isLoading = true
      try {
        const response = await fetchWrapper(endpoints.admin.applicationConfig.base, {
          method: 'GET',
        })
        const data = await response.json()
        if (!response.ok) throw data
        this.configs = data
        this.rows = data.length
      } catch (e) {
        Toast.methods?.error(e)
      } finally {
        this.isLoading = false
      }
    },

    openCreateModal() {
      this.modal.form = this.emptyForm()
      this.modal.isEdit = false
      this.modal.isVisible = true
    },

    openEditModal(row) {
      const config = this.configs.find((c) => c.id === row.id)
      this.modal.form = { ...config, emailPassword: '' }
      this.modal.isEdit = true
      this.modal.isVisible = true
    },

    closeModal() {
      this.modal.isVisible = false
    },

    canSave() {
      const f = this.modal.form
      return !(
        f.agendaFacilUrl &&
        f.quarkusBaseUrl &&
        f.whatsappBaseUrl &&
        f.telegramBaseUrl &&
        f.redisBaseUrl &&
        f.emailUser &&
        f.profile !== null
      )
    },

    async save() {
      const payload = { ...this.modal.form }
      if (!payload.emailPassword) delete payload.emailPassword

      const response = await fetchWrapper(endpoints.admin.applicationConfig.update, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      })

      if (response.ok) {
        Toast.methods?.success('Configuração salva com sucesso!')
        this.closeModal()
        this.fetchConfigs()
      } else {
        const data = await response.json()
        Toast.methods?.error(data)
      }
    },

    handlePageChange(page) {
      this.currentPage = page
      this.fetchConfigs()
    },
  },
  async mounted() {
    await this.fetchConfigs()
  },
})
