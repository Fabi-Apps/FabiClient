// The "logged in to Millida" flag for the UI. It does not store the token.
// Fabi/Millida account login is removed from the launcher, so the flag is always false.
import { create } from 'zustand'
import { SECRETS_CHANGED_EVENT } from '../lib/secure'

interface AuthState {
  millida: boolean
  sync: () => void
}

export const useAuth = create<AuthState>((set) => ({
  millida: false,
  sync: () => {
    set((s) => (s.millida ? { ...s, millida: false } : s))
  },
}))

export const syncAuth = () => useAuth.getState().sync()

export const useHasMillida = () => useAuth((s) => s.millida)

if (typeof window !== 'undefined') window.addEventListener(SECRETS_CHANGED_EVENT, syncAuth)
