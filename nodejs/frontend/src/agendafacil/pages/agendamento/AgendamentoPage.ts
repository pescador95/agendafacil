import Sidebar from '@agendafacil/frontend/components/sidebar/Sidebar.vue'
import Header from '@/agendafacil/components/header/Header.vue'
import Filter from '@agendafacil/frontend/components/filter/Filter.vue'
import Select from '@agendafacil/frontend/components/select/Select.vue'
import Button from '@agendafacil/frontend/components/button/Button.vue'
import Table from '@agendafacil/frontend/components/table/Table.vue'
import InputField from '@agendafacil/frontend/components/inputField/InputField.vue'
import Modal from '@agendafacil/frontend/components/modal/Modal.vue'
import { endpoints } from '@agendafacil/core/endpoints/endpoints.js'
import fetchWrapper from '@agendafacil/frontend/utils/fetchWrapper.js'
import { getOrganizacaoContexto } from '@agendafacil/frontend/utils/contextHelpers.js'
import {
  formatDate,
  formatPhoneNumber,
  formatTime,
} from '@agendafacil/frontend/utils/formatters.js'
import Pagination from '@agendafacil/frontend/components/pagination/Pagination.vue'
import Title from '@agendafacil/frontend/components/title/Title.vue'
import Toast from '@agendafacil/frontend/components/toast/Toast.vue'
import { useRateLimit } from '@agendafacil/frontend/utils/composables/useRateLimit.js'
import LoadingOverlay from '@agendafacil/frontend/components/loading/LoadingOverlay.vue'
import {
  STATUS_ATENDIDO,
  STATUS_CANCELADO,
  STATUS_REMARCADO,
} from '@agendafacil/frontend/utils/enums/enums.js'
import { defineComponent } from 'vue'

export default defineComponent({
  name: 'AgendamentoPage',
  components: {
    Sidebar,
    Header,
    Filter,
    Button,
    Table,
    Modal,
    Select,
    InputField,
    Pagination,
    Title,
    LoadingOverlay,
  },
  data(): Record<string, any> {
    return {
      pageTitle: 'Agendamentos',
      appointments: [],
      columns: [
        'Data',
        'Horário',
        'Nome Completo',
        'Status',
        'Celular',
        'Profissional',
        'Tipo de Atendimento',
        'Organização',
      ],
      filter: {
        nomeCliente: '',
        dataAgendamento: '',
        tipoAgendamento: null,
        statusAgendamento: null,
        options: {
          status: [],
          tipoAgendamento: [],
        },
      },
      modal: {
        disabled: true,
        isVisible: false,
        isRemarcar: false,
        cliente: null,
        organizacoes: [],
        organizacao: null,
        tipoAgendamento: null,
        comPreferencia: false,
        profissional: null,
        dataAgendamento: '',
        horarioAgendamento: null,
        statusAgendamento: null,
        agendamentoOld: null,
        options: {
          organizacao: [],
          status: [],
          cliente: [],
          tipoAgendamento: [],
          profissional: [],
          horario: [],
          agendamentos: [],
        },
      },
      pageSize: 10,
      currentPage: 1,
      totalPages: 1,
      rows: 0,
      paginationOptions: [],
      rateLimit: useRateLimit(800),
      isLoading: false,
    }
  },
  computed: {
    formattedAppointments() {
      return this.appointments.map((appointment) => ({
        id: appointment.id,
        Data: appointment.dataAgendamento,
        Horário: formatTime(appointment.horarioAgendamento),
        'Nome Completo': appointment.nomePessoa,
        Status: appointment.statusAgendamento,
        Celular: formatPhoneNumber(appointment.celularPessoa),
        Profissional: appointment.nomeProfissional,
        'Tipo de Atendimento': appointment.tipoAgendamento,
        Organização: appointment.nomeOrganizacao,
        agendamentoOld: appointment.agendamentoOld,
        statusAgendamento: appointment.statusAgendamento,
        statusAgendamentoId: appointment.statusAgendamentoId,
        pessoaAgendamento: appointment.nomePessoa,
        pessoaAgendamentoId: appointment.pessoaAgendamentoId,
      }))
    },
  },
  methods: {
    DISABLE_CANCELAR(row) {
      return (
        row.statusAgendamentoId === STATUS_CANCELADO || row.statusAgendamentoId === STATUS_REMARCADO
      )
    },
    DISABLE_REMARCAR(row) {
      return row.statusAgendamentoId === STATUS_REMARCADO || row.agendamentoOld !== null
    },
    DISABLE_CONFIRMAR(row) {
      return row.statusAgendamentoId === STATUS_ATENDIDO || this.DISABLE_CANCELAR(row)
    },

    remarcarAgendamentoRow(row) {
      this.modal.isRemarcar = true
      this.modal.agendamentoOld = row.id
      this.modal.cliente = row.pessoaAgendamentoId
      this.openModal()
    },
    confirmarAgendamentoRow(row) {
      const payload = {
        id: row.id,
        statusAgendamento: {
          id: STATUS_ATENDIDO,
        },
      }
      this.updateStatusAgendamentoByAction(payload, 'Agendamento atualizado para atendido.')
      this.search()
    },
    cancelarAgendamentoRow(row) {
      const payload = {
        id: row.id,
        statusAgendamento: {
          id: STATUS_CANCELADO,
        },
      }
      this.updateStatusAgendamentoByAction(payload, 'Agendamento cancelado com sucesso.')
      this.search()
    },
    async search() {
      this.isLoading = true
      try {
        await Promise.all([this.fetchAppointments(), this.fetchPagination()])
      } finally {
        setTimeout(() => {
          this.isLoading = false
        }, 200)
      }
    },
    async clear() {
      this.filter.nomeCliente = ''
      this.filter.dataAgendamento = ''
      this.filter.statusAgendamento = null
      this.filter.tipoAgendamento = null
      this.modal.isVisible = false
      this.modal.isRemarcar = false
      this.modal.comPreferencia = false
      this.resetAgendamentoOldOptions()
      this.resetStatusAgendamentoOptions()
      this.resetClienteOptions()
      this.resetOrganizacaoOptions()
      this.resetTipoAgendamentoOptions()
      this.resetProfissionalOptions()
      this.resetHorarioOptions()
      this.resetDataOptions()
    },

    async reset() {
      this.clear()
      this.search()
    },

    async fetchAppointments() {
      const queryParams = await this.makeQueryParams()

      const response = await fetchWrapper(endpoints.agendafacil.agendamento.base, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
          view: 'table',
        },
        queryParams,
      })

      const data = await response.json()

      if (!response.ok) {
        Toast.methods?.error(data)
        throw new Error(data)
      }

      let agendamentos = data
        .filter(
          (agendamento) =>
            agendamento.statusAgendamentoId === 1 || agendamento.statusAgendamentoId === 4,
        )
        .map((agendamento) => ({
          value: agendamento.id,
          title: agendamento.nomePessoa,
          subtitle:
            agendamento.dataAgendamento +
            ' - ' +
            formatTime(agendamento.horarioAgendamento) +
            ' ' +
            agendamento.nomeOrganizacao,
        }))

      this.appointments = data
      this.modal.options.agendamentos = agendamentos
    },

    async fetchStatusOptions() {
      const queryParams = this.makeQueryParams()

      const response = await fetchWrapper(endpoints.agendafacil.statusAgendamento.base, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
        queryParams,
      })
      const data = await response.json()
      if (!response.ok) {
        Toast.methods?.error(data)
        throw new Error(data)
      }
      let statusAgendamento = data.map((status) => ({ value: status.id, title: status.status }))
      this.options = this.filter.options.status
      this.filter.options.status = statusAgendamento
      this.modal.options.status = statusAgendamento
    },

    async fetchTipoAgendamentoOptions() {
      const response = await fetchWrapper(
        endpoints.agendafacil.tipoAgendamentos.listarTipoAgendamentos(this.modal.organizacoes),
        {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            view: 'select',
          },
        },
      )
      const data = await response.json()
      if (!response.ok) {
        Toast.methods?.error(data)
        throw new Error(data)
      }
      let tipoAgendamentos = data
      this.modal.options.tipoAgendamento = tipoAgendamentos
      this.filter.options.tipoAgendamento = tipoAgendamentos
      this.options = tipoAgendamentos
    },

    async fetchTipoAgendamentoFilter() {
      const response = await fetchWrapper(
        endpoints.agendafacil.tipoAgendamentos.listarTipoAgendamentos(getOrganizacaoContexto()),
        {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            view: 'select',
          },
        },
      )
      const data = await response.json()
      if (!response.ok) {
        Toast.methods?.error(data)
        throw new Error(data)
      }
      let tipoAgendamentos = data
      this.filter.options.tipoAgendamento = tipoAgendamentos
      this.options = tipoAgendamentos
    },

    async fetchOrganizacaoOptions() {
      const response = await fetchWrapper(endpoints.agendafacil.organizacao.base, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
          view: 'select',
        },
      })
      const data = await response.json()
      if (!response.ok) {
        throw new Error(data)
      }
      this.modal.options.organizacao = data
      this.options = this.modal.options.organizacao
    },

    async fetchClienteOptions() {
      const response = await fetchWrapper(endpoints.agendafacil.pessoa.base, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
          view: 'select',
        },
      })
      const data = await response.json()
      if (!response.ok) {
        Toast.methods?.error(data)
        throw new Error(data)
      }
      this.modal.options.cliente = data
      this.options = this.modal.options.cliente
    },

    async fetchProfissionalOptions() {
      const response = await fetchWrapper(
        endpoints.agendafacil.profissional.listaProfissionais(
          this.modal.organizacao,
          this.modal.dataAgendamento,
          this.modal.tipoAgendamento,
          this.modal.comPreferencia,
        ),
        {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            view: 'select',
          },
        },
      )
      const data = await response.json()
      if (!response.ok) {
        Toast.methods?.error(data)
        throw new Error(data)
      }
      let profissionais = data
      this.modal.options.profissional = profissionais
      this.options = profissionais
    },

    payloadFromModal() {
      return {
        dataAgendamento: this.modal.dataAgendamento,
        horarioAgendamento: this.modal.horarioAgendamento,
        pessoaAgendamento: {
          id: this.modal.cliente,
        },
        organizacaoAgendamento: {
          id: this.modal.organizacao,
        },
        profissionalAgendamento: {
          id: this.modal.profissional,
        },
        tipoAgendamento: {
          id: this.modal.tipoAgendamento,
        },
      }
    },

    reschedulePayload() {
      return [
        {
          id: this.modal.agendamentoOld,
        },
        this.payloadFromModal(),
      ]
    },

    async marcarAgendamento(payload) {
      const response = await fetchWrapper(endpoints.agendafacil.agendamento.marcarAgendamento, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
      })

      if (response.status === 201) {
        Toast.methods?.success('Agendamento criado com sucesso!')
        this.closeModal()
      } else {
        const data = await response.json()
        Toast.methods?.error(data)
      }
    },

    async remarcarAgendamento(payload) {
      const response = await fetchWrapper(endpoints.agendafacil.agendamento.remarcarAgendamento, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
      })

      if (response.status === 201) {
        Toast.methods?.success('Agendamento remarcado com sucesso!')
        this.closeModal()
      } else {
        const data = await response.json()
        Toast.methods?.error(data)
      }
    },

    async updateStatusAgendamentoByAction(payload, message) {
      const response = await fetchWrapper(endpoints.agendafacil.agendamento.update, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
      })

      if (response.status === 200) {
        Toast.methods?.success(message)
      } else {
        const data = await response.json()
        Toast.methods?.error(data)
      }
    },

    async fetchHorarioOptions() {
      try {
        const payload = this.payloadFromModal()

        const response = await fetchWrapper(
          endpoints.agendafacil.agendamento.listarAgendamentos(false),
          {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
            },
            body: JSON.stringify(payload),
          },
        )
        const data = await response.json()
        if (!response.ok) {
          Toast.methods?.error(data)
          this.modal.dataAgendamento = ''
          this.modal.options.horario = []
          throw new Error(data)
        }
        let horarios: Array<{ value: any; title: any }> = []
        if (data && data.profissionaisDisponiveis) {
          data.profissionaisDisponiveis.forEach((profissional) => {
            profissional.horarios.forEach((horario) => {
              horarios.push({
                value: horario.horario,
                title: horario.horario,
              })
            })
          })
        }

        horarios = Array.from(new Map(horarios.map((h) => [h.value, h])).values())

        this.modal.options.horario = horarios
        this.options = horarios
      } catch (error) {
        this.modal.options.horario = []
      }
    },

    handleStatusChange(selectedValue) {
      if (selectedValue) {
        this.filter.statusAgendamento = selectedValue
      }
    },
    handleTipoAgendamentoChange(selectedValue) {
      if (selectedValue) {
        this.filter.tipoAgendamento = selectedValue
      }
    },

    onClickFetchHorarioOptions() {
      if (this.validModalOptions()) {
        this.fetchHorarioOptions()
      }
    },

    validModalOptions() {
      return (
        this.modal.organizacao &&
        this.modal.tipoAgendamento &&
        this.modal.profissional &&
        this.modal.dataAgendamento &&
        this.modal.options.horario.length === 0
      )
    },

    onChangeClienteOptions(selectedValue) {
      if (selectedValue) {
        this.modal.cliente = selectedValue
      }
    },

    onChangeOrganizacaoOptions(selectedValue) {
      this.resetTipoAgendamentoOptions()
      this.resetProfissionalOptions()
      this.resetHorarioOptions()
      if (selectedValue) {
        this.modal.organizacoes = [selectedValue]
        this.modal.organizacao = selectedValue
        if (this.modal.organizacao) {
          this.fetchTipoAgendamentoOptions()
        }
      }
    },

    onChangeTipoAgendamentoOptions(selectedValue) {
      this.resetProfissionalOptions()
      this.resetHorarioOptions()
      if (selectedValue) {
        this.modal.tipoAgendamento = selectedValue
        this.fetchProfissionalOptions()
      }
    },
    onChangeProfissionalOptions(selectedValue) {
      this.resetHorarioOptions()
      if (selectedValue) {
        this.modal.profissional = selectedValue
        this.onClickFetchHorarioOptions()
      }
    },

    onChangeDataOptions(selectedValue) {
      if (selectedValue) {
        let data = formatDate(selectedValue, null)
        let dataCompare = formatDate(new Date(), null)
        if (new Date(data) < new Date(dataCompare)) {
          let error = ['A data selecionada não pode ser anterior à data atual.']
          Toast.methods?.error(error)
          this.resetHorarioOptions()
          this.resetDataOptions()
          return
        }
        this.modal.dataAgendamento = selectedValue

        if (this.validFetchHorario()) {
          this.fetchHorarioOptions()
        }
      }
    },

    onChangeHorarioOptions(selectedValue) {
      if (selectedValue) {
        this.modal.horarioAgendamento = selectedValue
      }
    },

    onChangeStatusOptions(selectedValue) {
      if (selectedValue) {
        this.modal.statusAgendamento = selectedValue
      }
    },

    onChangeAgendamentoOptions(selectValue) {
      if (selectValue) {
        this.modal.agendamentoOld = selectValue
      }
    },

    resetAgendamentoOldOptions() {
      this.resetSelect('agendamentosOptions')
      this.modal.agendamentoOld = null
    },

    resetStatusAgendamentoOptions() {
      this.resetSelect('statusOptions')
      this.modal.statusAgendamento = null
    },

    resetClienteOptions() {
      this.resetSelect('clienteOptions')
      this.modal.cliente = null
    },

    resetOrganizacaoOptions() {
      this.resetSelect('organizacaoOptions')
      this.modal.organizacao = null
      this.modal.organizacoes = null
    },

    resetTipoAgendamentoOptions() {
      this.resetSelect('tipoAgendamentoOptions')
      this.modal.options.tipoAgendamento = []
      this.modal.tipoAgendamento = null
    },

    resetProfissionalOptions() {
      this.resetSelect('profissionalOptions')
      this.modal.options.profissional = []
      this.modal.profissional = null
    },

    resetHorarioOptions() {
      this.resetSelect('horarioOptions')
      this.modal.options.horario = []
      this.modal.horarioAgendamento = null
    },

    resetDataOptions() {
      this.modal.dataAgendamento = ''
    },

    resetSelect(refName: string) {
      const ref = (this.$refs as Record<string, { resetSelect?: () => void }>)[refName]
      ref?.resetSelect?.()
    },

    makeQueryParams() {
      const queryParams: Record<string, string | number | boolean> = {
        organizacaoId: getOrganizacaoContexto(),
        page: this.currentPage,
        size: this.pageSize,
      }

      if (this.filter.nomeCliente) {
        queryParams.nomePessoa = this.filter.nomeCliente
      }
      if (this.filter.dataAgendamento) {
        queryParams.dataAgendamento = this.filter.dataAgendamento
      }
      if (this.filter.statusAgendamento) {
        queryParams.idStatus = this.filter.statusAgendamento
      }
      if (this.filter.tipoAgendamento) {
        queryParams.tipoAgendamentoId = this.filter.tipoAgendamento
      }

      return queryParams
    },

    handlePageChange(newPage) {
      this.currentPage = newPage
      this.search()
    },

    async fetchPagination() {
      const queryParams = await this.makeQueryParams()

      const response = await fetchWrapper(endpoints.agendafacil.agendamento.count, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
        queryParams,
      })

      const data = await response.json()
      if (!response.ok) {
        throw new Error(data)
      }

      this.rows = data
      this.totalPages = Math.ceil(this.rows / this.pageSize)
    },

    async fetchPage() {
      this.isLoading = true
      try {
        await Promise.all([
          this.fetchAppointments(),
          this.fetchPagination(),
          this.fetchOrganizacaoOptions(),
          this.fetchClienteOptions(),
          this.fetchStatusOptions(),
        ])
      } finally {
        setTimeout(() => {
          this.isLoading = false
        }, 200)
      }
    },
    openModal() {
      this.modal.isVisible = true
      const defaultStatus = this.modal.options.status.find((x) => x.value === 1)
      if (defaultStatus) {
        this.modal.statusAgendamento = String(defaultStatus.value)
      }
    },
    closeModal() {
      this.clear()
    },

    validFetchHorario() {
      return (
        this.modal.organizacao &&
        this.modal.tipoAgendamento &&
        this.modal.profissional &&
        this.modal.dataAgendamento
      )
    },

    validMarcarAgendamento() {
      return (
        this.modal.organizacao &&
        this.modal.tipoAgendamento &&
        this.modal.profissional &&
        this.modal.dataAgendamento &&
        this.modal.horarioAgendamento
      )
    },

    validRemarcarAgendamento() {
      return this.validMarcarAgendamento() && this.modal.agendamentoOld
    },
    handleMarcarAgendamento() {
      if (this.validMarcarAgendamento()) {
        this.marcarAgendamento(this.payloadFromModal())
      }
    },
    handleRemarcarAgendamento() {
      if (this.validRemarcarAgendamento()) {
        this.remarcarAgendamento(this.reschedulePayload())
      }
    },

    canSchedule() {
      if (!(
        this.modal?.cliente !== null &&
        this.modal?.tipoAgendamento !== null &&
        this.modal?.profissional !== null &&
        this.modal?.dataAgendamento !== '' &&
        this.modal?.horarioAgendamento !== null &&
        this.modal?.statusAgendamento !== null
      ))
        return true
      return false
    },

    canReschedule() {
      if (this.modal?.agendamentoOld && this.canSchedule()) return true
      return false
    },

    canSearch() {
      if (!(
        this.filter.nomeCliente !== '' ||
        this.filter.dataAgendamento !== '' ||
        this.filter.tipoAgendamento !== null ||
        this.filter.statusAgendamento !== null
      ))
        return true
      return false
    },

    canClear() {
      if (this.canSearch()) return true
      return false
    },
  },
  async mounted() {
    await this.fetchPage()
  },
})
