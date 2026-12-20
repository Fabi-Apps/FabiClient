import { expect, test } from 'bun:test'
import { parseLevel } from './notifyPrefs'

test('уведомления лаунчера имеют корректные значения по умолчанию', () => {
  expect(parseLevel('update', null)).toBe('sound')
  expect(parseLevel('mods', null)).toBe('silent')
  expect(parseLevel('install', null)).toBe('sound')
})

test('сохранённый уровень выигрывает у значения по умолчанию', () => {
  expect(parseLevel('update', 'off')).toBe('off')
  expect(parseLevel('mods', 'sound')).toBe('sound')
  expect(parseLevel('install', 'silent')).toBe('silent')
})

test('мусор в настройке читается как значение по умолчанию', () => {
  expect(parseLevel('mods', 'loud')).toBe('silent')
  expect(parseLevel('update', '')).toBe('sound')
  expect(parseLevel('install', 'unknown')).toBe('sound')
})
