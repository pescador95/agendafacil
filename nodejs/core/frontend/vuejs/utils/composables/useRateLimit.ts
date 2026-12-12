import {ref} from 'vue'

export function useRateLimit(delay = 800) {
    const isDisabled = ref(false)
    let lastClick = 0

    const limit = async (fn) => {
        if (isDisabled.value) return
        isDisabled.value = true
        try {
            await fn()
        } finally {
            setTimeout(() => {
                isDisabled.value = false
            }, delay)
        }
    }

    const throttle = (time = 1000) => {
        const now = Date.now()
        if (now - lastClick < time) return false
        lastClick = now
        return true
    }

    return {isDisabled, limit, throttle}
}
