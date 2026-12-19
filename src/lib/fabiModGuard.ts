const FABI_MOD = /^fabianclient-mod-.+\.jar$/i

/// FabiClient Mod's jar belongs to FabiCard: it can be disabled but never
/// deleted from the instance.
export function isFabiModFile(name: string): boolean {
  return FABI_MOD.test(name.replace(/\.disabled$/i, ''))
}
