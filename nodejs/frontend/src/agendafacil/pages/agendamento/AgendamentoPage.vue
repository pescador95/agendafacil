<template>
  <div class="agendamento-page">
    <LoadingOverlay :visible="isLoading" />
    <Sidebar />
    <div class="main-content">
      <Header
        :organizacaoOptions="modal.options.organizacao"
        :pageTitle="pageTitle"
        @change="fetchTipoAgendamentoFilter"
      />

      <div class="filter-content">
        <InputField
          id="nomePessoa"
          v-model="filter.nomeCliente"
          class="filter-field"
          placeholder="Nome do Cliente"
          type="text"
        />
        <InputField
          id="dataAgendamento"
          v-model="filter.dataAgendamento"
          class="filter-field"
          placeholder="Data da Consulta"
          type="date"
        />
        <Select
          id="idStatus"
          ref="statusSelect"
          :options="filter.options.status"
          class="filter-field"
          placeholder="Status"
          @change="handleStatusChange"
        />
        <Select
          id="tipoAgendamentoId"
          ref="tipoAgendamentoSelect"
          :options="filter.options.tipoAgendamento"
          class="filter-field"
          placeholder="Tipo de Agendamento"
          @change="handleTipoAgendamentoChange"
        />
      </div>

      <Filter
        :isClearDisabled="canClear()"
        :isSearchDisabled="canSearch()"
        @reset="reset"
        @search="search"
      />

      <div class="table-wrapper">
        <Table :columns="columns" :data="formattedAppointments">
          <template #actions="{ row, closeMenu }">
            <li
              :class="[{ disabled: DISABLE_REMARCAR(row) }]"
              @click="
                () => {
                  remarcarAgendamentoRow(row)
                  closeMenu()
                }
              "
            >
              Remarcar
            </li>
            <li
              :class="['success', { disabled: DISABLE_CONFIRMAR(row) }]"
              @click="
                () => {
                  confirmarAgendamentoRow(row)
                  closeMenu()
                }
              "
            >
              Confirmar atendimento
            </li>
            <li
              :class="['danger', { disabled: DISABLE_CANCELAR(row) }]"
              @click="
                () => {
                  cancelarAgendamentoRow(row)
                  closeMenu()
                }
              "
            >
              Cancelar
            </li>
          </template>
        </Table>
      </div>

      <div class="pagination-action-container">
        <div class="pagination-wrapper">
          <Pagination
            :currentPage="currentPage"
            :pageSize="pageSize"
            :rows="rows"
            @page-change="handlePageChange"
          />
        </div>
        <div class="button-wrapper">
          <Button class="btn btn--primary" @click="openModal">Cadastrar</Button>
        </div>
      </div>
    </div>

    <transition name="modal-fade">
      <div v-if="modal.isVisible" class="modal-overlay" @click.self="closeModal">
        <div class="modal-container">
          <div class="modal-header">
            <Title :title="pageTitle" />
            <button class="modal-close" @click="closeModal">&times;</button>
          </div>

          <div class="modal-body">
            <Select
              id="modalCliente"
              ref="clienteOptions"
              v-model="modal.cliente"
              :disabled="modal.isRemarcar"
              :options="modal.options.cliente"
              placeholder="Cliente"
              required
              @change="onChangeClienteOptions"
            />
            <Select
              id="modalOrganizacao"
              ref="organizacaoOptions"
              v-model="modal.organizacao"
              :options="modal.options.organizacao"
              placeholder="Organização"
              required
              @change="onChangeOrganizacaoOptions"
            />

            <Select
              id="modalTipoAgendamento"
              ref="tipoAgendamentoOptions"
              v-model="modal.tipoAgendamento"
              :options="modal.options.tipoAgendamento"
              placeholder="Tipo de Agendamento"
              required
              @change="onChangeTipoAgendamentoOptions"
            />
            <Select
              id="modalProfissional"
              ref="profissionalOptions"
              :options="modal.options.profissional"
              placeholder="Profissional"
              required
              @change="onChangeProfissionalOptions"
            />

            <InputField
              id="modalData"
              ref="dataOptions"
              v-model="modal.dataAgendamento"
              placeholder="Data da Consulta"
              required
              type="date"
              @change="onChangeDataOptions"
            />
            <Select
              id="modalHorario"
              ref="horarioOptions"
              v-model="modal.horarioAgendamento"
              :options="modal.options.horario"
              placeholder="Selecione um Horário"
              required
              @change="onChangeHorarioOptions"
              @click="onClickFetchHorarioOptions"
            />

            <div class="modal-content-unique">
              <Select
                v-show="!modal.isRemarcar"
                id="modalStatus"
                ref="statusOptions"
                v-model="modal.statusAgendamento"
                :options="modal.options.status"
                placeholder="Status"
                required
                @change="onChangeStatusOptions"
              />
            </div>

            <Select
              v-if="modal.isRemarcar"
              id="modalAgendamentoRemarcar"
              ref="agendamentosOptions"
              v-model="modal.agendamentoOld"
              :disabled="true"
              :options="modal.options.agendamentos"
              placeholder="Agendamento a remarcar"
              required
              @change="onChangeAgendamentoOptions"
            />
            <Select
              v-if="modal.isRemarcar"
              id="modalStatusRemarcar"
              ref="statusOptions"
              v-model="modal.statusAgendamento"
              :disabled="true"
              :options="modal.options.status"
              placeholder="Status"
              required
              @change="onChangeStatusOptions"
            />
          </div>

          <div class="modal-footer">
            <Button class="btn--secondary" @click="closeModal">Cancelar</Button>
            <Button
              v-show="!modal.isRemarcar"
              :disabled="canSchedule()"
              class="btn--success"
              delay="3000"
              @click="handleMarcarAgendamento"
            >
              Agendar
            </Button>
            <Button
              v-show="modal.isRemarcar"
              :disabled="canReschedule()"
              class="btn--success"
              delay="3000"
              @click="handleRemarcarAgendamento"
            >
              Reagendar
            </Button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script src="./AgendamentoPage.ts"></script>

<style scoped>
.agendamento-page {
  display: flex;
  width: 100%;
  min-height: 100vh;
  overflow-x: hidden;
}
</style>
