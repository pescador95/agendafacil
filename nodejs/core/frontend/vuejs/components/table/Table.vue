<template>
  <table class="table">
    <thead>
    <tr>
      <th v-for="(column, index) in columns" :key="index">{{ column }}</th>
      <th v-if="$slots.actions">Ações</th>
    </tr>
    </thead>
    <tbody>
    <tr v-for="(row, rowIndex) in data" :key="rowIndex">
      <td v-for="(column, colIndex) in columns" :key="colIndex">{{ row[column] }}</td>
      <td v-if="$slots.actions" class="actions-cell">
        <div class="dropdown" @click.stop>
          <button class="dots-btn" @click="toggleMenu(rowIndex)">⋮</button>
          <ul :class="['dropdown-menu', { show: openMenu === rowIndex }]">
            <slot :closeMenu="closeMenu" :index="rowIndex" :row="row" name="actions"></slot>
          </ul>
        </div>
      </td>
    </tr>
    </tbody>
  </table>
</template>

<script lang="ts">
import {defineComponent, onBeforeUnmount, onMounted, ref} from 'vue'

export default defineComponent({
  name: 'Table',
  props: {
    columns: {
      type: Array as () => string[],
      required: true,
    },
    data: {
      type: Array as () => Record<string, any>[],
      required: true,
    },
  },
  setup() {
    const openMenu = ref<number | null>(null)

    const toggleMenu = (index: number) => {
      openMenu.value = openMenu.value === index ? null : index
    }

    const handleClickOutside = () => {
      openMenu.value = null
    }

    onMounted(() => {
      document.addEventListener('click', handleClickOutside)
    })

    onBeforeUnmount(() => {
      document.removeEventListener('click', handleClickOutside)
    })

    const closeMenu = () => {
      openMenu.value = null
    }

    return {
      openMenu,
      toggleMenu,
      closeMenu,
    }
  },
})
</script>
<style scoped>
.table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0 var(--spacing-xs);
  margin-top: var(--spacing-xs);
  table-layout: fixed;
}

.table th,
.table td {
  background-color: var(--color-white);
  box-shadow: 0 2px 5px var(--shadow-light);
  padding: var(--spacing-sm);
  text-align: left;
}

.table tr:hover {
  background-color: var(--table-row-hover);
}
</style>
