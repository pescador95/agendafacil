<template>
  <div class="filter">
    <div class="filter__actions">
      <Button
          :disabled="clearDisabled()"
          class="btn--secondary"
          delay="800"
          variant="secondary"
          @click="handleReset"
      >
        LIMPAR
      </Button>

      <Button
          :disabled="searchDisabled()"
          delay="800"
          variant="primary"
          @click="handleSearch"
      >
        BUSCAR
      </Button>
    </div>
  </div>
</template>

<script lang="ts">
import {defineComponent, type PropType} from 'vue'
import InputField from '@agendafacil/frontend/components/inputField/InputField.vue'
import Select from '@agendafacil/frontend/components/select/Select.vue'
import Button from '@agendafacil/frontend/components/button/Button.vue'

export default defineComponent({
  name: 'Filter',
  components: {
    Select,
    InputField,
    Button,
  },
  props: {
    onSearch: {
      type: Function as PropType<() => void>,
      required: true,
    },
    onReset: {
      type: Function as PropType<() => void>,
      required: true,
    },
    isSearchDisabled: {
      type: Boolean,
      default: false,
    },
    isClearDisabled: {
      type: Boolean,
      default: false,
    },
  },
  emits: ['search', 'reset'],
  methods: {
    handleSearch(): void {
      this.onSearch?.()
      this.$emit('search')
    },
    handleReset(): void {
      this.onReset?.()
      this.$emit('reset')
    },
    clearDisabled(): boolean {
      return this.isClearDisabled
    },
    searchDisabled(): boolean {
      return this.isSearchDisabled
    },
  },
})
</script>

<style scoped>
.filter {
  display: flex;
  justify-content: flex-end;
  width: 100%;
  margin-top: 0.5rem;
  padding-top: 8px;
}

.filter__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  width: 100%;
  max-width: 400px;
}

.filter__actions > * {
  flex: 1 1 48%;
}
</style>
