# Session record - motherspace setup

Author Claude/bentzn

Session id 4e3d6d5a-509e-4e93-a68c-9c08c14d0ffd, started 2026-11-21T17:19:03Z.
Write motherspace utility_guis/markdown-viewer, base commit
9647f745a36d4ac3f7bcef3b876897fae0dd847e. First session on this motherspace.

## What was asked

- Read the project and ask what the code does not tell.
- Write markdown-viewer/AGENTS.md: what the project is, its layout, how it is
  built and tested, its conventions.
- Propose the gates (build, test) as lines for the owner to enter; write any
  script a gate needs; run each gate once entered and report.

## What the owner decided in the session

- Gate toolchain: stated by the owner (restricted account, no network, no
  write to the motherspace, SUPERUSERPP_ROOT, SUPERUSERPP_SCRATCH, PATH with
  toolchain/jdk/bin and toolchain/maven/bin, Maven offline against cache/m2
  with a scratch local repository). Recorded in AGENTS.md.
- Tests: both gates now, tests later.
- File header: author only, no Generated stamp on new files; existing stamps
  stay until the file is touched.
- SECURITY.md: correct it in this session.

## What was changed

Commit 22eacfc752c86c53c949865b06de92a077b0102c
- AGENTS.md (new), sha256 f141c7e70057f161471a727e2f3eb99fcbe3118d8ff8c7af90000d594ac9980f
- gates/gate.sh (new), sha256 52f568c3be70d1ec5945eb94b7463b3d7e5c518bfaa6683c2fb6b1a9fa7957fb

Commit 3b5ee949cdb4270f01f97f5784cdb54f45546f14
- SECURITY.md (edit), sha256 ab46b101cd6b98d5d60939e9770989d007bae4a0c0604585bc8dc24700bb6b4e.
  It said the tool never writes a file; it now states what is read and
  written, as the code does it.

Read before writing: GENERAL.md (sha256
cad9c4e56cd3bcfa4e935f7a1cbece7fcb74fad39098bcef427fd9554f138dde) and every
text file in the workspace. src/main/resources/icon.png is binary and was
not read.

Gate lines proposed, for the owner to enter:

```
build | 5 | . | bash gates/gate.sh clean package -DskipTests
test | 5 | . | bash gates/gate.sh clean test
```

## What the gates said

| Started (UTC) | Gate | State | Exit | Log |
|---|---|---|---|---|
| 17:33:12 | build | EXITED | 126 | bash: gates/gate.sh: Permission denied |
| 17:33:26 | test | EXITED | 126 | bash: gates/gate.sh: Permission denied |
| 17:37:15 | build | EXITED | 1 | maven-clean-plugin:3.2.0 not in the offline cache |
| 17:37:31 | test | EXITED | 1 | maven-clean-plugin:3.2.0 not in the offline cache |
| 18:42:02 | build | EXITED | 0 | 13 source files compiled, shaded jar built, BUILD SUCCESS |
| 18:42:12 | test | EXITED | 0 | 13 source files compiled, "No tests to run.", BUILD SUCCESS |

The owner fixed both failures on the server between the runs.

Not exercised: build does not start the application; nothing of the GUI,
the rendering or the PDF export is checked. test ran zero tests.

## Left open

- No tests exist. The test gate passes on zero tests.
- Whether to record an ASCII-only source rule: MarkdownHtml.java holds the
  two ballot box characters as literals.
- Whether to drop the redundant `clean` from the gate lines; gates/gate.sh
  recreates its work directory on every run.
- How src/main/resources/icon.png is produced from resources/icon.svg is not
  recorded anywhere.
- Not confirmed from inside the session: that markdown-viewer/AGENTS.md is
  listed under "Instruction files" (start_session named only GENERAL.md),
  and the gate lines exactly as entered.
