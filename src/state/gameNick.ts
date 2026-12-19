import { create } from 'zustand'
import { GAME_NICK_KEY, PROFILE_SLUG_KEY } from './accounts'

interface GameNickState {
  name: string
  accountNick: string
  conflict: boolean
  load: () => Promise<void>
}

export const useGameNick = create<GameNickState>((set) => ({
  name: '',
  accountNick: '',
  conflict: false,
  load: async () => {
    // The Fabi game profile is gone: drop any cached name/slug from older versions.
    localStorage.removeItem(GAME_NICK_KEY)
    localStorage.removeItem(PROFILE_SLUG_KEY)
    set({ name: '', accountNick: '', conflict: false })
  },
}))

export const refreshGameNick = () => useGameNick.getState().load()

/// A cached nick and slug belong to the account that was signed in; showing them
/// under the next one would name the wrong player until the server answers.
export function resetGameNick() {
  localStorage.removeItem(GAME_NICK_KEY)
  localStorage.removeItem(PROFILE_SLUG_KEY)
  useGameNick.setState({ name: '', accountNick: '', conflict: false })
}
