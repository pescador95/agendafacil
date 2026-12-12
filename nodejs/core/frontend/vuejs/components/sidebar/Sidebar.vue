<template>
  <section class="sidebar">
    <div class="logo">
      <div class="logo-container">
        <img alt="Logo" src="@/agendafacil/assets/logo/logo.png"/>
      </div>
    </div>

    <ul>
      <li
          v-for="item in menuItems"
          :key="item.path"
          :class="[isRouteActive(item.path) ? 'active-li' : 'default-li']"
          @click="navigate(item.path)"
      >
        {{ item.label }}
      </li>
    </ul>
  </section>
</template>

<script lang="ts">
import {defineComponent} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {endpoints} from '../../../../endpoints/endpoints.js';
import {isAdmin} from '../../utils/contextHelpers.js';

interface MenuItem {
  label: string
  path: string
}

export default defineComponent({
  name: 'Sidebar',
  setup() {
    const router = useRouter()
    const route = useRoute()

    const admin = isAdmin();

    const menuItems: MenuItem[] = []

    if (admin) {
      menuItems.push({label: 'Painel de Administrador', path: endpoints.admin.applicationConfig.base})
      menuItems.push({label: 'Contratos', path: endpoints.admin.contrato.base})
      menuItems.push({label: 'Sessões', path: endpoints.admin.session.base})
    }

    menuItems.push({label: 'Agendamentos', path: endpoints.agendafacil.agendamento.base})
    menuItems.push({label: 'Clientes', path: endpoints.agendafacil.pessoa.base})
    menuItems.push({label: 'Organizações', path: endpoints.agendafacil.organizacao.base})

    const navigate = (path: string) => {
      if (route.path !== path) {
        router.push(path)
      }
    }

    const isRouteActive = (path: string): boolean => {
      return route?.path.startsWith(path)
    }

    return {
      menuItems,
      navigate,
      isRouteActive,
    }
  },
})
</script>

<style scoped>
.sidebar {
  display: flex;
  flex-direction: column;
  width: 280px;
  min-height: 100vh;
  background-color: var(--color-white);
  box-shadow: 2px 0 5px var(--modal-box-shadow);
  overflow-y: auto;
  overflow-x: hidden;
}

.logo {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: var(--spacing-md) 0;
}

.logo-container img {
  max-width: 100%;
  height: auto;
}

.sidebar ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.sidebar ul li {
  cursor: pointer;
  font-size: var(--font-size-base);
  font-weight: 700;
  padding: var(--spacing-sm) var(--spacing-md);
  border-radius: var(--radius-md) 0 0 var(--radius-md);
  transition: background-color 0.3s ease;
}

.default-li {
  background-color: var(--color-white);
  color: var(--text-default);
}

.default-li:hover {
  background-color: var(--sidebar-hover);
  color: var(--sidebar-hover-text);
}

.active-li {
  background-color: var(--sidebar-active);
  color: var(--color-white);
  border-left: 4px solid var(--color-primary-hover);
  border-radius: var(--radius-md) 0 0 var(--radius-md);
  font-weight: 800;
}
</style>
