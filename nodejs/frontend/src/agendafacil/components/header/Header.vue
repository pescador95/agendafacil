<template>
  <header class="header-container">
    <div class="header-content">
      <Title :title="pageTitle" />
      <div class="header-actions">
        <Select
          v-if="organizacaoOptions && organizacaoOptions.length > 0"
          id="organizacaoId"
          ref="organizacaoSelect"
          :options="organizacaoOptions"
          class="organizacao-select"
          placeholder="Selecione a Empresa"
          @change="handleOrganizacaoChange"
        />

        <button
          :class="isHovered ? 'btn--danger' : 'btn--secondary'"
          class="btn--logout"
          @click="handleLogout"
          @mouseenter="isHovered = true"
          @mouseleave="isHovered = false"
        >
          {{ isHovered ? 'SAIR?' : userLogin }}
        </button>
      </div>
    </div>
  </header>
</template>
<script>
import Title from '@agendafacil/frontend/components/title/Title.vue'
import Select from '@agendafacil/frontend/components/select/Select.vue'
import { endpoints } from '@agendafacil/core/endpoints/endpoints.js'
import {
  getLogin,
  getOrganizacaoContexto,
  setOrganizacaoContexto,
} from '@agendafacil/frontend/utils/contextHelpers.js'
import Button from '@agendafacil/frontend/components/button/Button.vue'
import Toast from '@agendafacil/frontend/components/toast/Toast.vue'
import { logout } from '@agendafacil/frontend/utils/authService.js'
import router from '@/agendafacil/router/index.ts'

export default {
  name: 'Header',
  components: { Button, Title, Select },
  data() {
    return {
      filterFields: [
        { id: 'organizacaoId', type: 'select', value: this.organizacaoId, options: [] },
      ],
      isHovered: false,
      userLogin: '',
    }
  },
  props: {
    pageTitle: { type: String, required: true },
    organizacaoOptions: { type: Array, required: true },
  },
  mounted() {
    getLogin().then((login) => {
      this.userLogin = login
    })
    this.updateTitleUnderline()
  },
  methods: {
    updateTitleUnderline() {
      const titleElement = this.$el.querySelector('.title h1')
      const underlineElement = this.$el.querySelector('title-underline')
      if (titleElement && underlineElement) {
        const firstWord = titleElement.innerText.split(' ')[0]
        const firstWordWidth = this.getTextWidth(firstWord, getComputedStyle(titleElement).font)
        underlineElement.style.width = $
        {
          firstWordWidth / 2
        }
        px
      }
    },
    getTextWidth(text, font) {
      const canvas = document.createElement('canvas')
      const context = canvas.getContext('2d')
      context.font = font
      return context.measureText(text).width
    },
    handleOrganizacaoChange(selectedValue) {
      this.filterFields.find((field) => field.id === 'organizacaoId').value = selectedValue
      setOrganizacaoContexto(selectedValue)
      this.$emit('change', selectedValue)
    },
    fetchHeader() {
      this.$refs.organizacaoSelect.setSelect(getOrganizacaoContexto())
    },
    async handleLogout() {
      try {
        const response = await logout()
        Toast.methods.info(response)
        router.push(endpoints.agendafacil.login.auth)
      } catch (error) {
        Toast.methods.error(error)
      }
    },
  },
  watch: {
    organizacaoOptions: {
      immediate: true,
      handler(newOptions) {
        if (!newOptions || newOptions.length === 0) return

        this.$nextTick(() => {
          if (this.$refs.organizacaoSelect) {
            this.$refs.organizacaoSelect.setSelect(getOrganizacaoContexto())
          }
        })
      },
    },
  },
}
</script>
<style scoped>
.header-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: var(--color-surface);
  border-radius: var(--radius-md);
  padding: 0 var(--spacing-lg);
  box-shadow: var(--shadow-md);
  width: 100%;
  box-sizing: border-box;
  min-height: 88px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.header-actions {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-md);
}

.organizacao-select {
  flex: 1 1 auto;
  min-width: 200px;
  max-width: 400px;
}

.btn--logout {
  flex: 0 0 auto;
  min-width: 120px;
  max-width: 220px;
  height: 3rem;
  border: none;
  border-radius: var(--radius-md);
  font-weight: var(--font-weight-medium);
  font-size: var(--font-size-base);
  text-transform: uppercase;
  cursor: pointer;
  transition:
    background-color 0.2s ease,
    box-shadow 0.2s ease,
    transform 0.2s ease;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: var(--shadow-md);
}
</style>
