<template>
  <div class="admin-config-page">
    <LoadingOverlay :visible="isLoading" />

    <Sidebar />

    <div class="main-content">
      <Header :organizacaoOptions="modal.options.organizacao" :pageTitle="pageTitle" />

      <div class="table-wrapper">
        <Table :columns="columns" :data="formattedConfigs">
          <template #actions="{ row, closeMenu }">
            <li
              @click="
                () => {
                  openEditModal(row)
                  closeMenu()
                }
              "
            >
              Editar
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

        <div class="button-wrapper"></div>
      </div>
    </div>

    <transition name="modal-fade">
      <div v-if="modal.isVisible" class="modal-overlay" @click.self="closeModal">
        <div class="modal-container">
          <div class="modal-header">
            <Title :title="'Editar Configuração'" />
            <button class="modal-close" @click="closeModal">&times;</button>
          </div>

          <div class="modal-body">
            <InputField
              id="agenda-facil-url"
              v-model="modal.form.agendaFacilUrl"
              placeholder="Agenda Fácil URL"
              required
            />

            <InputField
              id="quarkus-base-url"
              v-model="modal.form.quarkusBaseUrl"
              placeholder="Quarkus Base URL"
              required
            />

            <InputField
              id="whatsapp-base-url"
              v-model="modal.form.whatsappBaseUrl"
              placeholder="WhatsApp Base URL"
              required
            />

            <InputField
              id="telegram-base-url"
              v-model="modal.form.telegramBaseUrl"
              placeholder="Telegram Base URL"
              required
            />

            <InputField
              id="redis-base-url"
              v-model="modal.form.redisBaseUrl"
              placeholder="Redis Base URL"
              required
            />

            <InputField
              id="email-user"
              v-model="modal.form.emailUser"
              placeholder="Email"
              required
              type="email"
            />

            <InputField
              id="email-password"
              v-model="modal.form.emailPassword"
              placeholder="Senha do Email"
              type="password"
            />

            <Select
              id="profile"
              v-model="modal.form.profile"
              :options="modal.options.profile"
              placeholder="Profile"
              required
            />

            <SwitchButton
              v-model="modal.form.scheduleEnabled"
              label-off="Envio de Lembretes inativo"
              label-on="Envio de Lembretes ativo"
            />

            <SwitchButton
              v-model="modal.form.traceMethods"
              label-off="Trace Methods inativo"
              label-on="Trace Methods ativo"
            />
          </div>

          <div class="modal-footer">
            <Button class="btn--secondary" @click="closeModal">Cancelar</Button>
            <Button :disabled="canSave()" class="btn--success" @click="save"> Salvar </Button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script src="./AdminConfigPage.ts"></script>

<style scoped>
.admin-config-page {
  display: flex;
  width: 100%;
  min-height: 100vh;
}
</style>
