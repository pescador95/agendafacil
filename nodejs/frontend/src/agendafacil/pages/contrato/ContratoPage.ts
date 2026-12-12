import Sidebar from '@agendafacil/frontend/components/sidebar/Sidebar.vue'
import Header from '@/agendafacil/components/header/Header.vue'
import Filter from '@agendafacil/frontend/components/filter/Filter.vue'
import Table from '@agendafacil/frontend/components/table/Table.vue'
import InputField from '@agendafacil/frontend/components/inputField/InputField.vue'
import Select from '@agendafacil/frontend/components/select/Select.vue'
import Button from '@agendafacil/frontend/components/button/Button.vue'
import Pagination from '@agendafacil/frontend/components/pagination/Pagination.vue'
import Title from '@agendafacil/frontend/components/title/Title.vue'
import LoadingOverlay from '@agendafacil/frontend/components/loading/LoadingOverlay.vue'
import Toast from '@agendafacil/frontend/components/toast/Toast.vue'
import { APPLICATIONS, TIPOCONTRATO } from '@agendafacil/frontend/utils/enums/enums.js'
import { endpoints } from '@agendafacil/core/endpoints/endpoints.js'
import fetchWrapper from '@agendafacil/frontend/utils/fetchWrapper.js'
import { defineComponent } from 'vue'

export default defineComponent({
  name: 'ContratosPage',

  components: {
    Sidebar,
    Header,
    Filter,
    Table,
    InputField,
    Select,
    Button,
    Pagination,
    Title,
    LoadingOverlay,
  },

  data(): Record<string, any> {
    return {
      pageTitle: 'Contratos',
      contratos: [],
      columns: ['ID', 'Tenant', 'Application', 'Sessões', 'Tipo', 'Início', 'Término', 'Ativo'],

      filter: {
        tenant: '',
        ativo: null,
        options: {
          ativo: [
            { value: true, title: 'Ativo' },
            { value: false, title: 'Inativo' },
          ],
        },
      },

      modal: {
        isVisible: false,
        id: null,
        tenant: '',
        application: '',
        numeroMaximoSessoes: null,
        tipoContrato: null,
        dataContrato: '',
        dataTerminoContrato: '',
        ativo: true,
        options: {
          organizacao: [],
        },
      },

      tipoContratoOptions: Object.values(TIPOCONTRATO).map((t) => ({
        value: t.value,
        title: t.title,
      })),

      applicationOptions: Object.values(APPLICATIONS).map((app) => ({
        value: app.value,
        title: app.title,
      })),

      pageSize: 10,
      currentPage: 1,
      rows: 0,
      isLoading: false,
    }
  },

  computed: {
    formattedContratos() {
      return this.contratos.map((c) => ({
        id: c.id,
        ID: c.id,
        Tenant: c.tenant,
        tenant: c.tenant,
        Application: c.application,
        application: c.application,
        Sessões: c.numeroMaximoSessoes,
        numeroMaximoSessoes: c.numeroMaximoSessoes,
        Tipo: Object.values(TIPOCONTRATO).find((t) => t.value === c.tipoContrato)?.title ?? '-',
        tipoContrato: c.tipoContrato,
        Início: c.dataContrato,
        dataContrato: c.dataContrato,
        Término: c.dataTerminoContrato,
        dataTerminoContrato: c.dataTerminoContrato,
        Ativo: c.ativo ? 'Sim' : 'Não',
        ativo: c.ativo,
      }))
    },
  },

  methods: {
    async fetchContratos() {
      this.isLoading = true
      try {
        const response = await fetchWrapper(endpoints.admin.contrato.base, {
          method: 'GET',
          headers: { 'Content-Type': 'application/json' },
          queryParams: {
            page: this.currentPage,
            size: this.pageSize,
            tenant: this.filter.tenant || '',
            ativo: this.filter.ativo ?? true,
          },
        })

        const data = await response.json()
        if (!response.ok) throw data

        this.contratos = data
      } catch (e) {
        Toast.methods?.error(e)
      } finally {
        this.isLoading = false
      }
    },

    async fetchCount() {
      const response = await fetchWrapper(endpoints.admin.contrato.count, {
        method: 'GET',
      })
      this.rows = await response.json()
    },

    search() {
      this.fetchContratos()
      this.fetchCount()
    },

    reset() {
      this.filter.tenant = ''
      this.filter.ativo = null
      this.search()
    },

    handlePageChange(page) {
      this.currentPage = page
      this.search()
    },

    handleAtivoChange(value) {
      this.filter.ativo = value
    },

    openModal() {
      this.modal = {
        isVisible: true,
        id: null,
        tenant: '',
        application: '',
        numeroMaximoSessoes: null,
        tipoContrato: null,
        dataContrato: '',
        dataTerminoContrato: '',
        ativo: true,
        options: {
          organizacao: [],
        },
      }
    },

    editContrato(row) {
      this.modal = {
        id: row.id,
        tenant: row.tenant,
        application: row.application,
        numeroMaximoSessoes: row.numeroMaximoSessoes,
        tipoContrato: row.tipoContrato,
        dataContrato: row.dataContrato,
        dataTerminoContrato: row.dataTerminoContrato,
        isVisible: true,
        ativo: row.ativo,
        options: {
          organizacao: [],
        },
      }
    },

    closeModal() {
      this.modal.isVisible = false
    },

    canSave() {
      return (
        this.modal.tenant &&
        this.modal.application &&
        this.modal.numeroMaximoSessoes &&
        this.modal.tipoContrato &&
        this.modal.dataContrato &&
        this.modal.dataTerminoContrato
      )
    },

    async saveContrato() {
      const payload = {
        tenant: this.modal.tenant,
        application: this.modal.application,
        numeroMaximoSessoes: this.modal.numeroMaximoSessoes,
        tipoContrato: this.modal.tipoContrato,
        dataContrato: this.modal.dataContrato,
        dataTerminoContrato: this.modal.dataTerminoContrato,
        ativo: this.modal.ativo,
      }

      const response = await fetchWrapper(endpoints.admin.contrato.base, {
        method: this.modal.id ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(this.modal.id ? { id: this.modal.id, ...payload } : payload),
      })

      if (response.ok) {
        Toast.methods?.success('Contrato salvo com sucesso!')
        this.closeModal()
        this.search()
      } else {
        Toast.methods?.error(await response.json())
      }
    },

    async toggleContrato(row) {
      row.ativo ? await this.deleteContrato(row) : await this.reactiveContrato(row)
    },

    async reactiveContrato(row) {
      const response = await fetchWrapper(endpoints.admin.contrato.reactive, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify([row.id]),
      })

      if (response.ok) {
        Toast.methods?.success('Contrato reativado com sucesso!')
        this.search()
      } else {
        Toast.methods?.error(await response.json())
      }
    },

    async deleteContrato(row) {
      const response = await fetchWrapper(endpoints.admin.contrato.base, {
        method: 'DELETE',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify([row.id]),
      })
      if (response.ok) {
        Toast.methods?.success('Contrato desativado com sucesso!')
        this.search()
      } else {
        Toast.methods?.error(await response.json())
      }
    },

    canSearch() {
      return !this.filter.tenant && this.filter.ativo === null
    },

    canClear() {
      return this.canSearch()
    },
  },

  mounted() {
    this.search()
  },
})
