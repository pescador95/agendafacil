<template></template>

<script lang="ts">
import {defineComponent} from 'vue'
import Toastify from 'toastify-js'

let errorQueue: (string | string[])[] = []
let errorTimeout: number | null = null

type ToastType = 'success' | 'error' | 'info'

export default defineComponent({
  name: 'Toast',
  methods: {
    showToast(messages: string | string[], type: ToastType = 'info') {
      const colorMap: Record<ToastType, string> = {
        success: 'var(--toast-success)',
        error: 'var(--toast-error)',
        info: 'var(--toast-info)',
      }

      const msgs = Array.isArray(messages) ? messages : [messages]

      msgs.forEach((msg) => {
        Toastify({
          text: msg,
          duration: 3000,
          close: true,
          gravity: 'top',
          position: 'right',
          style: {background: colorMap[type]},
          stopOnFocus: true,
        }).showToast()
      })
    },

    success(response: string | string[]) {
      this.showToast(response, 'success')
    },

    error(response: any) {
      if (response?.name === 'TypeError') {
        response = 'Servidor indisponível. Por favor, tente mais tarde.'
      } else if (Array.isArray(response)) {
        response = response.map((e) => e?.message || e)
      } else if (response?.message) {
        response = response.message
      } else {
        response = 'Ocorreu um erro inesperado.'
      }

      errorQueue.push(response)

      if (!errorTimeout) {
        errorTimeout = window.setTimeout(() => {
          const uniqueErrors = [...new Set(errorQueue.flat() as string[])]
          this.showToast(uniqueErrors, 'error')

          errorQueue = []
          errorTimeout = null
        }, 200)
      }
    },

    info(response: string | string[]) {
      this.showToast(response, 'info')
    },
  },
})
</script>

<style>
@import '../../../../node_modules/toastify-js/src/toastify.css';
</style>
