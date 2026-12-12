<template>
  <div>
    <div class="title">
      <h1>{{ title }}</h1>
      <div class="title-underline"></div>
    </div>
  </div>
</template>

<script lang="ts">
import {defineComponent} from 'vue'

export default defineComponent({
  name: 'Title',
  props: {
    title: {
      type: String,
      required: true,
    },
  },
})
</script>
<style scoped>
.title {
  position: relative;
  text-align: left;
  margin: var(--spacing-sm) 0;
  padding: var(--spacing-sm);
  border-radius: var(--radius-md);
  flex-grow: 1;
}

.title h1 {
  font-family: var(--font-family-base);
  font-weight: 700;
  font-size: var(--font-size-xl);
  line-height: 160%;
  letter-spacing: 0.15px;
  color: var(--text-default);
}

.title-underline {
  width: 83px;
  height: 3px;
  background-color: var(--color-primary);
  border-radius: var(--radius-sm);
  margin-top: -5px;
}
</style>
