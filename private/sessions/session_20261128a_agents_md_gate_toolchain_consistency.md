# Session - utility_guis/markdown-viewer - AGENTS.md gate toolchain consistency

Author Claude/bentzn

- Session id: d2450eaf-d375-43dd-9422-54a5f6a8344d
- Started: 2026-11-28T09:50:42Z (start_session)
- Base commit: 70cc8fc8747c5a8c2029902a5e05469e05dc2fc6, worktree clean, 0 out-of-session changes

## Instruction files read

- GENERAL.md, sha256 a592ef63bdbf9d0d7a4ac2e8b406766b41d94edc88ee5535a9709f7fd26b9c68
- utility_guis/markdown-viewer/markdown-viewer/AGENTS.md, sha256 f141c7e70057f161471a727e2f3eb99fcbe3118d8ff8c7af90000d594ac9980f
- No SUITE.md was named by start_session for this group.

## What was asked

1. The agent reported a contradiction: GENERAL.md says gates call `mvn` plainly, never with `--offline`;
   AGENTS.md said Maven must run with `--offline`.
2. The owner set the order of precedence: GENERAL.md, then SUITE.md (if it exists), then AGENTS.md.
   AGENTS.md may be changed by the agent; changes to GENERAL.md or SUITE.md are to be put to the owner.
   Fix the inconsistency.

## What was changed

- Commit 921419eab79cfa0cd05a7d169383904144fcd1c5, one file:
  `utility_guis/markdown-viewer/markdown-viewer/AGENTS.md`, sha256 after
  49043aba7e16dd1545690001322703758185976231605768ac196759fb33b3e8.
  - The precedence line now reads GENERAL.md, then SUITE.md, then AGENTS.md; contradictions go to the owner.
  - The duplicated "Toolchain for gates" block, with the `--offline` rule, is replaced by a pointer to
    GENERAL.md and a description of what `gates/gate.sh` does (plain `mvn`, scratch local repository,
    server cache as tail, download proxy for what the cache lacks).
- `gates/gate.sh` (sha256 f1a3802b48f707778d9eb2fc845ed28ce93f9e602290cb511cf2a7329cff1dcc) was read and
  already followed GENERAL.md; not changed.

## Gates

- None run. The change is to AGENTS.md only, which neither gate covers (gates/gate.sh copies only pom.xml
  and src).

## Proposed and declined

- The agent proposed rewording GENERAL.md's "Authority" clause ("Where SUITE.md or AGENTS.md is more
  specific than this file, it wins"). The owner decided it stays as is.

## Left open

- Tickets: none open in utility_guis/markdown-viewer at 2026-11-28T09:52:44Z, none created.
