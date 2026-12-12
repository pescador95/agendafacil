<template>
  <div class="pagination">
    <template v-if="type === 'buttons'">
      <button
          :disabled="currentPage === 1"
          class="pagination__button"
          @click="changePage(currentPage - 1)"
      >
        Anterior
      </button>

      <button
          v-for="page in totalPages"
          :key="page"
          :class="{ 'pagination__button--active': page === currentPage }"
          class="pagination__button"
          @click="changePage(page)"
      >
        {{ page }}
      </button>

      <button
          :disabled="currentPage === totalPages"
          class="pagination__button"
          @click="changePage(currentPage + 1)"
      >
        Próxima
      </button>
    </template>

    <template v-else-if="type === 'select'">
      <select
          :value="currentPage"
          class="pagination__select"
          @change="onSelectChange"
      >
        <option v-for="page in totalPages" :key="page" :value="page">
          Página {{ page }} de {{ totalPages }}
        </option>
      </select>
    </template>
  </div>
</template>

<script lang="ts">
import {computed, defineComponent} from 'vue'
import Select from '@agendafacil/frontend/components/select/Select.vue'

export default defineComponent({
  name: 'AppPagination',
  components: {Select},
  props: {
    currentPage: {
      type: Number,
      required: true,
      validator: (value: number) => value > 0,
    },
    pageSize: {
      type: Number,
      default: 10,
      validator: (value: number) => value > 0,
    },
    rows: {
      type: Number,
      default: 0,
    },
    type: {
      type: String as () => 'buttons' | 'select',
      default: 'buttons',
      validator: (value: string) => ['buttons', 'select'].includes(value),
    },
  },
  emits: ['page-change', 'update:currentPage'],
  setup(props, {emit}) {
    const totalPages = computed<number>(() => {
      return Math.ceil(props.rows / props.pageSize)
    })

    const paginationOptions = computed(() => {
      return Array.from({length: totalPages.value}, (_, i) => ({
        value: i + 1,
        title: `Página ${i + 1}`,
      }))
    })

    const changePage = (page: number): void => {
      if (page >= 1 && page <= totalPages.value) {
        emit('page-change', page)
        emit('update:currentPage', page)
      }
    }

    const onSelectChange = (event: Event): void => {
      const target = event.target as HTMLSelectElement
      const page = Number(target.value)
      changePage(page)
    }

    return {
      totalPages,
      paginationOptions,
      changePage,
      onSelectChange,
    }
  },
})
</script>

<style scoped>
.pagination {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  align-items: center;
  gap: 8px;
  margin-top: 1rem;
}

.pagination__button {
  padding: 8px 16px;
  border: 1px solid var(--color-grey-500);
  border-radius: 4px;
  background-color: var(--color-white-off);
  color: var(--color-grey-900);
  cursor: pointer;
  transition: all 0.2s;
}

.pagination__button:not(.pagination__button--active):hover:not(:disabled) {
  background-color: var(--color-grey-100);
  border-color: var(--color-grey-700);
}

.pagination__button--active:hover {
  background-color: var(--color-primary-dark);
  border-color: var(--color-primary-dark);
}

.pagination__button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination__button--active {
  background-color: var(--color-primary);
  color: var(--color-white-off);
  border-color: var(--color-primary-hover);
}

.pagination__button--active:hover {
  background-color: var(--color-primary-dark);
  border-color: var(--color-primary-dark);
}

.pagination__select {
  padding: 8px 12px;
  border: 1px solid var(--color-grey-500);
  border-radius: 4px;
  background-color: var(--color-white-off);
  color: var(--color-grey-900);
  cursor: pointer;
  transition: all 0.2s;
  appearance: none;
  -webkit-appearance: none;
  -moz-appearance: none;
  background-image: url("data:image/svg+xml;charset=UTF-8,%3Csvg xmlns='http://www.w3.org/2000/svg' width='10' height='6'%3E%3Cpath fill='none' stroke='%23666' stroke-width='1.5' d='M1 1l4 4 4-4'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 12px center;
  background-size: 10px;
}

.pagination__select:hover,
.pagination__select:focus {
  background-color: var(--color-grey-100);
  border-color: var(--color-grey-700);
  outline: none;
}
</style>
