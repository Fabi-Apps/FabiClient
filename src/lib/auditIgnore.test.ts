import { describe, expect, test } from 'bun:test'
import type { AuditIssue, DepAudit } from '../ipc/commands'
import { addIgnored, issueKey, removeIgnored, splitIssues, visibleAudit } from './auditIgnore'

const issue = (over: Partial<AuditIssue>): AuditIssue => ({
  kind: 'loader',
  title: '',
  detail: '',
  file_name: '',
  fix: null,
  ...over,
})

const loader = issue({ kind: 'loader', title: 'Better ModList', file_name: 'better-modlist.jar', detail: 'NeoForge' })
const missing = issue({
  kind: 'missing',
  title: 'Sohatuy\'s Medieval Structures',
  file_name: '',
  detail: 'нужен мод «mcwfurnitures», в сборке его нет',
  dep: 'mcwfurnitures',
  dep_kind: 'mod',
  fix: { source: 'modrinth', project_id: 'mcwfurnitures', version_id: 'abc' },
})
const conflict = issue({ kind: 'conflict', title: 'Tide', file_name: 'tide.jar', detail: 'clashes with X' })

describe('the key of a warning matches its mod and its kind', () => {
  test('a file based warning is named by its kind and jar', () => {
    expect(issueKey(loader)).toBe('loader|better-modlist.jar')
    expect(issueKey(conflict)).toBe('conflict|tide.jar')
  })
  test('the same mod with another kind is another warning', () => {
    expect(issueKey(issue({ kind: 'version', file_name: 'tide.jar' }))).not.toBe(issueKey(conflict))
  })
  test('a missing dependency is named by its project and the mod that asked for it', () => {
    expect(issueKey(missing)).toBe('missing|mcwfurnitures|Sohatuy\'s Medieval Structures')
  })
  test('a missing dependency without a project falls back to its text', () => {
    const bare = issue({ kind: 'missing', title: 'Mod A', detail: 'нужен мод «x»', dep: '' })
    expect(issueKey(bare)).toBe('missing|нужен мод «x»|Mod A')
  })
  test('a file based warning with no jar falls back to its title', () => {
    expect(issueKey(issue({ kind: 'loader', title: 'Tide', file_name: '' }))).toBe('loader|Tide')
  })
})

describe('hiding warnings leaves the rest as the audit reported them', () => {
  test('no hidden keys shows everything', () => {
    const { active, hidden } = splitIssues([loader, missing, conflict], [])
    expect(active).toEqual([loader, missing, conflict])
    expect(hidden).toEqual([])
  })
  test('a hidden warning leaves the active list and the counter drops', () => {
    const ignored = [issueKey(loader), issueKey(missing)]
    const { active, hidden } = splitIssues([loader, missing, conflict], ignored)
    expect(active.map(issueKey)).toEqual([issueKey(conflict)])
    expect(hidden.map(issueKey)).toEqual([issueKey(loader), issueKey(missing)])
  })
  test('an unknown hidden key hides nothing', () => {
    const { active, hidden } = splitIssues([loader], ['loader|other.jar'])
    expect(active).toHaveLength(1)
    expect(hidden).toHaveLength(0)
  })
  test('the visible audit is what the counter and one-click fix see', () => {
    const audit: DepAudit = { checked: 10, issues: [loader, missing] }
    expect(visibleAudit(audit, [])).toEqual(audit)
    expect(visibleAudit(audit, [issueKey(missing)])?.issues).toEqual([loader])
    expect(visibleAudit(audit, [issueKey(missing), issueKey(loader)])?.issues).toEqual([])
    expect(visibleAudit(audit, [issueKey(missing)])?.checked).toBe(10)
  })
  test('visibleAudit keeps a null audit null', () => {
    expect(visibleAudit(null, ['x'])).toBeNull()
  })
})

describe('changing the hidden list', () => {
  test('adding new keys keeps the old ones and drops duplicates and blanks', () => {
    expect(addIgnored(['a'], ['a', 'b', '', 'b', 'c'])).toEqual(['a', 'b', 'c'])
  })
  test('ignoring all adds every active key once', () => {
    expect(addIgnored([], [issueKey(loader), issueKey(loader), issueKey(missing)])).toEqual([issueKey(loader), issueKey(missing)])
  })
  test('restoring removes only the chosen key', () => {
    expect(removeIgnored(['a', 'b', 'c'], 'b')).toEqual(['a', 'c'])
    expect(removeIgnored(['a'], 'x')).toEqual(['a'])
  })
})
