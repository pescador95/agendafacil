import { beforeEach, describe, expect, it } from 'vitest'

import { getAuthData, setAuthData } from '@agendafacil/frontend/utils/contextHelpers.js'

describe('context helpers', () => {
  beforeEach(() => {
    localStorage.clear()
  })

  it('stores and restores authentication context', async () => {
    await setAuthData({ accessToken: 'token', login: 'usuario' })

    expect(getAuthData()).toEqual({ accessToken: 'token', login: 'usuario' })
  })
})
