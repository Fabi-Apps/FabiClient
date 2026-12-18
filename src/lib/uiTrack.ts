export type LaunchSource =
  | 'lobby_play'
  | 'hub_card'
  | 'foryou'
  | 'catalog'
  | 'mode'
  | 'server_search'
  | 'recommend'
  | 'today'
  | 'my_servers'
  | 'friend'
  | 'pack_page'
  | 'deeplink'
  | 'other'

/** Legacy analytics hook. Kept as a no-op while callers are removed. */
export function noteIntent(_src: string, _extra?: { id?: string; kind?: string; mode?: string }): void {}
export function actionSource(_fallback: LaunchSource | string = 'other'): { source: string; mode?: string; srcId?: string } {
  return { source: '' }
}
export function rememberLobbyOrigin(): void {}
export function lobbyOrigin(): { src: string; mode?: string; id?: string } | null {
  return null
}
export function launchAttribution(_fallback: LaunchSource = 'other'): Record<string, string> {
  return {}
}
export function trackImpression(_section: string, _ids: (string | null | undefined)[], _screen?: string): void {}
export function initUiTracking(_getScreen: () => string, _subscribeScreen?: (cb: (s: string, prev: string) => void) => () => void): void {}
