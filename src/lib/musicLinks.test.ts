import { expect, test } from 'bun:test'
import { MUSIC_PLATFORMS } from './musicLinks'

test('music buttons open all selected external platforms over HTTPS', () => {
  expect(MUSIC_PLATFORMS.map((platform) => platform.name)).toEqual([
    'YouTube Music',
    'YouTube',
    'Spotify',
    'SoundCloud',
    'Apple Music',
  ])
  expect(MUSIC_PLATFORMS.map((platform) => platform.url)).toEqual([
    'https://music.youtube.com/',
    'https://www.youtube.com/music',
    'https://open.spotify.com/',
    'https://soundcloud.com/',
    'https://music.apple.com/',
  ])
  expect(MUSIC_PLATFORMS.every((platform) => platform.url.startsWith('https://'))).toBe(true)
  expect(new Set(MUSIC_PLATFORMS.map((platform) => platform.id)).size).toBe(5)
})
