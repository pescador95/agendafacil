import { createRouter, createWebHistory } from 'vue-router'
import { getAuthData } from '@agendafacil/frontend/utils/contextHelpers.js'
import {
  applyAdminTheme,
  applyAgendaFacilTheme,
  removeAgendaFacilTheme,
} from '@/agendafacil/config/theme.ts'
import { endpoints, Modules } from '@agendafacil/core/endpoints/endpoints.js'
import LoginPage from '@/agendafacil/pages/login/LoginPage.vue'
import ForgotPage from '@/agendafacil/pages/forgot/ForgotPage.vue'
import RecoveryPage from '@/agendafacil/pages/recovery/RecoveryPage.vue'
import AgendamentoPage from '@/agendafacil/pages/agendamento/AgendamentoPage.vue'
import AdminConfigPage from '@/agendafacil/pages/adminConfig/AdminConfigPage.vue'
import ContratoPage from '@/agendafacil/pages/contrato/ContratoPage.vue'

const routes = [
  {
    path: endpoints.agendafacil.login.auth,
    name: 'Auth',
    component: LoginPage,
    meta: { requiresAuth: false, module: Modules.AGENDA_FACIL },
  },
  {
    path: endpoints.agendafacil.login.forgot,
    name: 'Forgot',
    component: ForgotPage,
    meta: { requiresAuth: false, module: Modules.AGENDA_FACIL },
  },
  {
    path: endpoints.agendafacil.login.recovery,
    name: 'Recovery',
    component: RecoveryPage,
    meta: { requiresAuth: false, module: Modules.AGENDA_FACIL },
  },
  {
    path: endpoints.agendafacil.agendamento.base,
    name: 'Agendamento',
    component: AgendamentoPage,
    meta: {
      requiresAuth: true,
      roles: ['usuario', 'admin'],
      module: Modules.AGENDA_FACIL,
    },
  },

  {
    path: endpoints.admin.applicationConfig.base,
    name: 'Admin Config',
    component: AdminConfigPage,
    meta: {
      requiresAuth: true,
      roles: ['usuario', 'admin'],
      module: Modules.ADMIN,
    },
  },

  {
    path: endpoints.admin.contrato.base,
    name: 'Contrato',
    component: ContratoPage,
    meta: {
      requiresAuth: true,
      roles: ['usuario', 'admin'],
      module: Modules.ADMIN,
    },
  },

  {
    path: `/:catchAll(.*)`,
    redirect: () => {
      const authData = getAuthData()
      if (authData && authData?.accessToken) {
        return endpoints.agendafacil.agendamento.base
      }
      return endpoints.agendafacil.login.auth
    },
  },

  {
    path: `/${Modules.AGENDA_FACIL}:catchAll(.*)`,
    redirect: () => {
      const authData = getAuthData()
      if (authData && authData?.accessToken) {
        return endpoints.agendafacil.agendamento.base
      }
      return endpoints.agendafacil.login.auth
    },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  const authData = getAuthData()
  const token = authData.accessToken
  const module = to.meta.module

  switch (module) {
    case 'agendafacil':
      applyAgendaFacilTheme()
      break
    case 'admin':
      applyAdminTheme()
      break
    default:
      removeAgendaFacilTheme()
  }

  if (token && to.name === 'Auth') {
    return { path: endpoints.agendafacil.agendamento.base }
  }

  if (to.matched.some((record) => record.meta.requiresAuth)) {
    if (!token) {
      return { path: endpoints.agendafacil.login.auth }
    }

    if (to.matched.some((record) => !record.meta.roles)) {
      return authData?.accessToken
        ? { path: endpoints.agendafacil.agendamento.base }
        : { path: endpoints.agendafacil.login.auth }
    }
  }

  return true
})

export default router
