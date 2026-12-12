import fetchWrapper from './fetchWrapper.js'

import {endpoints} from '../../../endpoints/endpoints.js'
import {clearAuth, clearAuthToken, refreshAuth, setAuth} from './contextHelpers.js'

export const login = async (username, password) => {
    const response = await fetchWrapper(endpoints.agendafacil.login.auth, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({login: username, password}),
    })

    const data = await response.json()

    if (!response.ok) {
        throw new Error(data)
    }

    setAuth(data)

    return data
}

export const refreshToken = async (refreshToken) => {
    clearAuthToken()

    const response = await fetchWrapper(endpoints.agendafacil.login.refresh, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({refreshToken}),
    })

    const data = await response.json()

    if (!response.ok) {
        throw new Error(data)
    }

    refreshAuth(data)
    return data
}

export const logout = async () => {
    const response = await fetchWrapper(endpoints.agendafacil.login.logout, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
    })

    const data = await response.json()

    if (!response.ok) {
        throw new Error(data)
    }
    clearAuth()
    return data
}

export const forgot = async (user) => {
    const response = await fetchWrapper(endpoints.agendafacil.recoveryPassword.recoveryPassword(user), {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
    })

    return response
}

export const recovery = async (token, password) => {
    const response = await fetchWrapper(endpoints.agendafacil.recoveryPassword.base, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({token, password}),
    })

    clearAuth()
    return response
}
