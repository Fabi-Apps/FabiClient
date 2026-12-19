import type { AuditIssue, DepAudit } from '../ipc/commands'

/// The stable name of one warning: the same jar or project warns the same way
/// after a rescan, so a warning the player hid stays hidden. Missing dependencies
/// carry no file name — their project and the mod that asked for it name them.
export function issueKey(it: AuditIssue): string {
  if (it.kind === 'missing') return `missing|${it.dep || it.detail}|${it.title}`
  return `${it.kind}|${it.file_name || it.title}`
}

/// Splits the audit's warnings into the ones the player still sees and the ones
/// they hid, keeping the order the audit reported them in.
export function splitIssues(issues: readonly AuditIssue[], ignored: readonly string[]): { active: AuditIssue[]; hidden: AuditIssue[] } {
  const keys = new Set(ignored)
  const active: AuditIssue[] = []
  const hidden: AuditIssue[] = []
  for (const it of issues) (keys.has(issueKey(it)) ? hidden : active).push(it)
  return { active, hidden }
}

/// The audit as the player sees it once hidden warnings are left out: what the
/// counter and the one-click fix look at.
export function visibleAudit(audit: DepAudit | null, ignored: readonly string[]): DepAudit | null {
  if (!audit) return null
  return { ...audit, issues: splitIssues(audit.issues, ignored).active }
}

/// One more hidden warning, or several, without duplicates or blanks.
export function addIgnored(ignored: readonly string[], keys: readonly string[]): string[] {
  const out = [...ignored]
  for (const k of keys) if (k && !out.includes(k)) out.push(k)
  return out
}

/// Shows a hidden warning again.
export function removeIgnored(ignored: readonly string[], key: string): string[] {
  return ignored.filter((k) => k !== key)
}
