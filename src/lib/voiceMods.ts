// Modos de chat de voz de la build: el jugador puede apagarlos con un interruptor. Se reconocen por el
// nombre del archivo y el título: las mismas marcas que launch.rs busca en el log (VOICE_MOD_MARKS), más addons.
import type { ModFile } from '../ipc/commands'

const MARKS = ['voicechat', 'voice-chat', 'voice_chat', 'plasmovoice', 'plasmo-voice', 'plasmo_voice']

export function isVoiceMod(m: Pick<ModFile, 'name' | 'title'>): boolean {
  const hay = `${m.name} ${m.title ?? ''}`.toLowerCase().replace(/\s+/g, '-')
  return MARKS.some((x) => hay.includes(x))
}

/** Archivos de chat de voz y si están encendidos: «encendido» si lo está al menos uno. */
export function voiceState(mods: ModFile[]): { files: string[]; on: boolean } | null {
  const voice = mods.filter(isVoiceMod)
  if (!voice.length) return null
  return { files: voice.map((m) => m.name), on: voice.some((m) => m.enabled) }
}
