import { beforeEach, describe, expect, it } from 'vitest'
import { clearAccessToken, getAccessToken, setAccessToken } from './tokenStore'

describe('tokenStore', () => {
  beforeEach(() => {
    clearAccessToken()
  })

  it('returns null when no token is set', () => {
    expect(getAccessToken()).toBeNull()
  })

  it('returns the token after it is set', () => {
    setAccessToken('ejy.abc.def')
    expect(getAccessToken()).toBe('ejy.abc.def')
  })

  it('returns null after the token is cleared', () => {
    setAccessToken('ejy.abc.def')
    clearAccessToken()
    expect(getAccessToken()).toBeNull()
  })
})
