<template>
  <div class="contratos-page">
    <LoadingOverlay :visible="isLoading" />
    <Sidebar />

    <div class="main-content">
      <Header :organizacaoOptions="modal.options.organizacao" :pageTitle="pageTitle" />

      <div class="filter-content">
        <InputField id="tenant" v-model="filter.tenant" class="filter-field" placeholder="Tenant" />

        <Select
          id="ativo"
          :options="filter.options.ativo"
          class="filter-field"
          placeholder="Status"
          @change="handleAtivoChange"
        />
      </div>

      <Filter
        :isClearDisabled="canClear()"
        :isSearchDisabled="canSearch()"
        @reset="reset"
        @search="search"
      />

      <div class="table-wrapper">
        <Table :columns="columns" :data="formattedContratos">
          <template #actions="{ row, closeMenu }">
            <li
              class="success"
              @click="
                () => {
                  editContrato(row)
                  closeMenu()
                }
              "
            >
              Editar
            </li>

            <li
              :class="['danger']"
              @click="
                () => {
                  toggleContrato(row)
                  closeMenu()
                }
              "
            >
              {{ row.ativo ? 'Desativar' : 'Ativar' }}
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
          <Button class="btn--primary" @click="openModal"> Cadastrar </Button>
        </div>
      </div>
    </div>

    <transition name="modal-fade">
      <div v-if="modal.isVisible" class="modal-overlay" @click.self="closeModal">
        <div class="modal-container">
          <div class="modal-header">
            <Title :title="modal.id ? 'Editar Contrato' : 'Novo Contrato'" />
            <button class="modal-close" @click="closeModal">&times;</button>
          </div>

          <div class="modal-body">
            <InputField
              v-model="modal.tenant"
              :disabled="!!modal.id"
              placeholder="Tenant"
              required
            />

            <Select
              v-model="modal.application"
              :disabled="!!modal.id"
              :options="applicationOptions"
              placeholder="Application"
              required
            />
            <InputField
              v-model="modal.numeroMaximoSessoes"
              placeholder="Número máximo de sessões"
              required
              type="number"
            />
            <Select
              v-model="modal.tipoContrato"
              :options="tipoContratoOptions"
              placeholder="Tipo do contrato"
              required
            />
            <InputField
              v-model="modal.dataContrato"
              placeholder="Data do contrato"
              required
              type="date"
            />
            <InputField
              v-model="modal.dataTerminoContrato"
              placeholder="Data término"
              required
              type="date"
            />
          </div>

          <div class="modal-footer">
            <Button class="btn--secondary" @click="closeModal"> Cancelar </Button>
            <Button :disabled="!canSave()" class="btn--success" @click="saveContrato">
              Salvar
            </Button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script src="./ContratoPage.ts"></script>

<style scoped>
.contratos-page {
  display: flex;
  width: 100%;
  min-height: 100vh;
}
</style>
