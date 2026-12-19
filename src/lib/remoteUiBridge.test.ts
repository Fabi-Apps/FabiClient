import { describe, expect, it } from 'bun:test'
import { remoteApiAllowed, remoteApiError, sitePath } from './remoteUiRules'

describe('remote ui bridge', () => {
  it('lets website screens reach only their API sections', () => {
    expect(remoteApiAllowed('/hosting/servers/me', 'GET')).toBe(false)
    expect(remoteApiAllowed('/hosting/servers/1/start', 'POST')).toBe(false)
    expect(remoteApiAllowed('/vds/me/machines', 'GET')).toBe(false)
    expect(remoteApiAllowed('/me/money', 'GET')).toBe(false)
    expect(remoteApiAllowed('/rubies/buy', 'POST')).toBe(false)
    expect(remoteApiAllowed('/catalog/sections', 'GET')).toBe(true)
    expect(remoteApiAllowed('/rating/servers', 'GET')).toBe(true)
    expect(remoteApiAllowed('/hosting/../me', 'GET')).toBe(false)
    expect(remoteApiAllowed('/hosting/servers/me', 'TRACE')).toBe(false)
  })

  it('lets the catalog screen search Modrinth and CurseForge and post reviews, nothing more', () => {
    expect(remoteApiAllowed('/launcher/mr/v2/search?limit=20&query=jei', 'GET')).toBe(true)
    expect(remoteApiAllowed('/launcher/cf/v1/mods/search?gameId=432&searchFilter=jei', 'GET')).toBe(true)
    expect(remoteApiAllowed('/launcher/mr/v2/search?limit=20', 'POST')).toBe(false)
    expect(remoteApiAllowed('/launcher/premium/x/buy', 'POST')).toBe(true)
    expect(remoteApiAllowed('/launcher/premium/subscribe', 'POST')).toBe(true)
    expect(remoteApiAllowed('/launcher/premium/arcania', 'GET')).toBe(true)
    expect(remoteApiAllowed('/launcher/premium/arcania', 'DELETE')).toBe(false)
    expect(remoteApiAllowed('/launcher/premium/x/buy', 'GET')).toBe(false)
    expect(remoteApiAllowed('/launcher/account', 'GET')).toBe(false)
    expect(remoteApiAllowed('/forum/articles/sodium/reviews', 'GET')).toBe(true)
    expect(remoteApiAllowed('/forum/articles/sodium/review', 'POST')).toBe(true)
    expect(remoteApiAllowed('/forum/articles/9b1c-uuid/like', 'POST')).toBe(true)
    expect(remoteApiAllowed('/forum/articles/sodium', 'GET')).toBe(true)
    expect(remoteApiAllowed('/forum/articles/sodium', 'DELETE')).toBe(false)
    expect(remoteApiAllowed('/forum/articles', 'POST')).toBe(false)
  })

  it('reads the status and body out of a launcher API error', () => {
    const e = remoteApiError(new Error('http 402: {"message":"Не хватает","code":"NO_MONEY"}'))
    expect(e.status).toBe(402)
    expect((e.body as { code: string }).code).toBe('NO_MONEY')
    expect(e.message).toBe('Не хватает')
  })

  it('opens only site-relative paths on millida.net', () => {
    expect(sitePath('/rating')).toBe('https://millida.net/rating')
    expect(sitePath('//evil.example')).toBe(null)
    expect(sitePath('https://evil.example')).toBe(null)
  })
})

