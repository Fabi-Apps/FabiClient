import { expect, test } from 'bun:test'
import { parseLevel } from './notifyPrefs'

test('присутствие друзей по умолчанию показывается молча', () => {
  expect(parseLevel('play', null)).toBe('silent')
  expect(parseLevel('online', null)).toBe('silent')
})

test('сообщения и заявки по умолчанию звучат', () => {
  expect(parseLevel('msg', null)).toBe('sound')
  expect(parseLevel('room', null)).toBe('sound')
  expect(parseLevel('request', null)).toBe('sound')
  expect(parseLevel('gift', null)).toBe('sound')
})

test('сохранённый уровень выигрывает у значения по умолчанию', () => {
  expect(parseLevel('msg', 'off')).toBe('off')
  expect(parseLevel('play', 'sound')).toBe('sound')
})

test('мусор в настройке читается как значение по умолчанию', () => {
  expect(parseLevel('play', 'loud')).toBe('silent')
  expect(parseLevel('msg', '')).toBe('sound')
})

test('уведомления лаунчера имеют корректные значения по умолчанию', () => {
  expect(parseLevel('update', null)).toBe('sound')
  expect(parseLevel('mods', null)).toBe('silent')
  expect(parseLevel('install', null)).toBe('sound')
})
