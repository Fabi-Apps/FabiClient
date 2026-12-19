import { create } from 'zustand'
import { openModal } from './ui'

export type AccountAddKind = 'microsoft' | 'offline'

export const useAccountAdd = create<{ kind: AccountAddKind | null }>(() => ({ kind: null }))

/// Without a kind the window offers Microsoft/offline; with one it opens straight
/// on that launcher account path (for example from Settings).
export function openAccountAdd(kind?: AccountAddKind) {
  useAccountAdd.setState({ kind: kind ?? null })
  openModal('accModal')
}
