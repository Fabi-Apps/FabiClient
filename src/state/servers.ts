import { create } from 'zustand'
import type { SnapshotServer } from '../lib/snapshot'

/** Retained only as an empty compatibility store for local server-name enrichment. */
interface ServersState {
  list: SnapshotServer[]
  setList: (list: SnapshotServer[]) => void
}

export const useServers = create<ServersState>((set) => ({
  list: [],
  setList: (list) => set({ list }),
}))

/** A missing license marker never blocks a manually-added server. */
export const licenseRequired = (lic: string | null | undefined): boolean => lic === 'LICENSE'

/** Kept for the existing startup call site; server rankings are no longer loaded. */
export async function loadLiveRating(): Promise<void> {}
