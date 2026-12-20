import { expect, test } from 'bun:test'
import { readFileSync } from 'node:fs'
import { join } from 'node:path'
import { CORE_CRASH_FIXES, coreCrashFixes } from './crashFixKinds'

const crashfix = readFileSync(join(import.meta.dir, '../../src-tauri/src/engine/game/crashfix.rs'), 'utf8')

test('la lista coincide con lo que apply_crash_fix del núcleo ejecuta', () => {
  const body = crashfix.slice(crashfix.indexOf('async fn apply_step('))
  const arms = body.slice(0, body.indexOf('Это действие лаунчер не выполняет'))
  const kinds = [...arms.matchAll(/^\s{8}"([a-z-]+)" =>/gm)].map((m) => m[1])
  expect(kinds.length, 'no se encontraron los brazos de apply_step: el pin de abajo no comprobaría nada').toBeGreaterThan(5)
  expect([...CORE_CRASH_FIXES].sort(), 'un tipo que el núcleo no ejecuta falla en la tarjeta Milli como «el launcher no hace esto»').toEqual(['fix-plan', ...kinds].sort())
})

test('las acciones que solo hace la ventana de crash nunca llegan a la tarjeta Milli', () => {
  const cases: Array<[kind: string, kept: boolean, why: string]> = [
    ['open-url', false, 'la ventana abre el enlace ella misma; el núcleo lo rechaza'],
    ['repair', false, 'la reparación general es runRepair, no una reparación de crash'],
    ['share-log', false, 'compartir el log es un botón de la ventana'],
    ['open-folder', false, 'abrir la carpeta es un botón de la ventana'],
    ['disable-mod', true, 'el núcleo apaga el mod'],
    ['fix-plan', true, 'el núcleo ejecuta todo el plan'],
  ]
  for (const [kind, kept, why] of cases) expect(coreCrashFixes([{ kind, label: kind }]).length === 1, why).toBe(kept)
})
