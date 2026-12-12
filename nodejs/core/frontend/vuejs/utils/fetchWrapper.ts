import {refreshToken} from './authService.js'
import {getAccessToken, getAuthTokens, getRefreshToken, getTenant, setAuth,} from './contextHelpers.js'

const API_BASE_URL = (import.meta as ImportMeta & { env?: Record<string, string> }).env?.VITE_API_BASE_URL ?? ''

type FetchOptions = RequestInit & {
    queryParams?: Record<string, string | number | boolean>
}

const fetchWrapper = async (endpoint: string, options: FetchOptions = {}) => {
    const url = new URL(`${API_BASE_URL}${endpoint}`)

    const subdomain = getTenant()

    Object.keys(options.queryParams || {}).forEach((key) =>
        url.searchParams.append(key, String(options.queryParams[key])),
    )

    const headers = new Headers(options.headers || {})

    if (subdomain) {
        headers.append('X-Tenant', subdomain)
    }

    let accessToken = getAccessToken()

    let newRefreshToken = getRefreshToken()

    if (accessToken) {
        headers.append('Authorization', `Bearer ${accessToken}`)
    }

    let response = await fetch(url, {
        ...options,
        headers,
    })

    if (response.status === 401 && newRefreshToken) {
        let newData = await refreshToken(newRefreshToken)

        setAuth(newData)

        response = await fetchWithUpdatedToken(url, options)
    }

    return response
}

const fetchWithUpdatedToken = async (url: URL, options: FetchOptions) => {
    const headers = new Headers(options.headers || {})

    const {accessToken} = getAuthTokens()

    if (accessToken) {
        headers.set('Authorization', `Bearer ${accessToken}`)
    }
    return fetch(url, {...options, headers})
}

export default fetchWrapper
