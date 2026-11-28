# MarkdownViewer - instructions for every session

Author Claude/bentzn

Read after GENERAL.md and the group's SUITE.md, if it exists. Precedence:
GENERAL.md, then SUITE.md, then this file. Where this file contradicts
either, tell the owner.

## What the project is

MarkdownViewer is a desktop viewer for local Markdown files (GitHub
flavoured), written in Java 21 with Swing. It never changes the Markdown
file it shows. One Maven module, one shaded jar, Linux desktop.

- Maven: `com.bentzn.commandline:markdown-viewer:0.0.1-SNAPSHOT`, packaging jar
- Main class: `com.bentzn.commandline.markdownviewer.MarkdownViewerGUI`
- Run: `java -jar target/markdown-viewer-0.0.1-SNAPSHOT.jar [file.md]`

What it does:

- File > Open file (Ctrl+O), Reload (F5), Export to PDF. An optional
  command line argument names the file to show.
- Reloads by itself when the file on disk changes, keeping the relative
  scroll position.
- UI > UI scaling (50 to 300 %) scales the document and the application's
  own windows alike.
- UI > Typography: named typographies (one style per Markdown element),
  chosen from the menu and edited in a dialog. "Standard" always exists and
  cannot be renamed or deleted.
- Search > Find (Ctrl+F), Find next (F3), Find previous (Shift+F3).
- A clicked link to a local Markdown file opens in the viewer; any other
  link goes to the desktop's default handler.

## Layout

The workspace is `utility_guis/markdown-viewer/markdown-viewer`.

```
AGENTS.md                            this file
SECURITY.md                          what the tool does with the system
pom.xml                              the build
create_or_update_desktop_entry.sh    workstation install, see below
gates/gate.sh                        what the gates run
resources/icon.svg                   the icon as SVG; not on the classpath
src/main/resources/icon.png          the icon the application loads
src/main/java/com/bentzn/commandline/markdownviewer/
```

There is no `src/test`.

The classes, all in the one package:

| Class | What it is |
|---|---|
| `MarkdownViewerGUI` | The frame and `main`. Menus, settings, open/reload/render, hyperlinks, and the HTML kit: `SafeHtmlKit`, `SpacedParagraphView`, `BulletListView` |
| `MarkdownHtml` | Markdown to HTML with commonmark: `toHtml` for Swing (HTML 3.2 dialect), `toPrintHtml` for the PDF engine (XHTML) |
| `MdElement` | The Markdown constructs a typography can style, each with its CSS selector, its key in a typography file and its capability set (`Cap`) |
| `Typography` | A named set of styles, one per `MdElement`; `toCss` for Swing, `toPrintCss` for PDF; `standard`, properties round trip |
| `TypographyStyle` | The settings of one element within one typography |
| `TypographyStore` | Reads and writes `~/.markdown-viewer/typographies/*.properties` |
| `TypographyDialog` | The typography editor: Apply previews, OK saves, Cancel restores |
| `FileWatcher` | Watches the directory of the open file, coalesces events over 250 ms |
| `SearchBar` | Plain text search over the rendered document |
| `PdfExporter` | Writes the PDF with openhtmltopdf; closes void tags, falls back on escaped raw HTML |
| `PdfOptions` | Page size, orientation, body size in pt, margins in mm, page number |
| `PdfExportDialog` | Asks for the `PdfOptions` |
| `FontFinder` | Finds the TrueType files of a font family so the PDF can embed it |

Files the application writes on the user's machine:

- `~/.markdown-viewer/settings` - properties: `ui.scale.percent`,
  `typography`, `pdf.*`. The old key `font.percent` is still read.
- `~/.markdown-viewer/typographies/<slug>.properties` - one per typography.
- The PDF, where the user says.

## Dependencies

Versions are properties in `pom.xml`; read them there.

- commonmark with the extensions gfm-tables, gfm-strikethrough, autolink and
  task-list-items
- FlatLaf (`FlatLightLaf`)
- openhtmltopdf-pdfbox (`io.github.openhtmltopdf`), for PDF export
- maven-shade-plugin builds the runnable jar; the manifest carries
  `Add-Opens: java.desktop/sun.awt.X11` so that `setIcon()` can set WM_CLASS

Stable releases only. A new dependency is the owner's decision: propose it,
do not add it.

## Build and test

On a workstation, in the workspace:

```
mvn clean package
```

The result is `target/markdown-viewer-0.0.1-SNAPSHOT.jar`, runnable with
`java -jar`.

`create_or_update_desktop_entry.sh` is for the owner's workstation only: it
builds, then uses sudo to copy the jar to `/usr/local/bin` and the icon to
`/usr/share/icons`, and writes a desktop entry. It carries the jar version
in `JAR_VERSION`; change it together with the version in `pom.xml`. Never
run it in a gate.

There are no automated tests yet. The `test` gate runs `mvn test`, which
exercises nothing until tests exist. When tests are written they must run
headless: a gate has no display, so they cover the logic that needs none
(`MarkdownHtml`, `Typography`, `TypographyStyle`, `PdfOptions`,
`PdfExporter.closeVoidTags`, `PdfExporter.suggest`). The GUI is tested by the
owner on his workstation; say so when a change touches it.

## Gates

The gates are entered by the owner on the motherspace's page. Both run
`gates/gate.sh`, which passes its arguments to Maven:

```
build | 5 | . | bash gates/gate.sh clean package -DskipTests
test | 5 | . | bash gates/gate.sh clean test
```

- `build` shows that the code compiles and the shaded jar is assembled.
  Nothing more: it does not start the application.
- `test` runs the unit tests; none exist yet.

The toolchain for gates - PATH, environment, the download proxy - is in
GENERAL.md, "Toolchain for gates". `gates/gate.sh` follows it: it calls `mvn`
plainly, never with `--offline`, with a local repository of its own in the
scratch directory and the server's read-only cache as its tail
(`-Dmaven.repo.local="$SUPERUSERPP_SCRATCH/m2"
-Dmaven.repo.local.tail="$SUPERUSERPP_ROOT/cache/m2"`). What the cache lacks,
Maven fetches through the download proxy.

Because a gate cannot write to the motherspace, `gates/gate.sh` copies
`pom.xml` and `src` to `$SUPERUSERPP_SCRATCH/work` and runs Maven there. A
new top-level file or directory the build needs must be added to that copy.

## Conventions

Java 21. The code is the reference; these are the rules it follows.

- File header: `Author Claude/bentzn` (the agent that wrote the file, then
  the owner) once per file - `@author` in the class javadoc, a comment in
  other files. No `Generated` stamp on new files. Existing stamps stay until
  the file is touched for another reason.
- No `var`.
- Names put the kind first: `fileCurrent`, `pathDir`, `lstTypo`, `mapStyle`,
  `setCap`, `arrBullet`, `cmbFamily`, `spnTop`, `chkBold`, `btnOk`,
  `pnlFont`, `lblCount`, `fldFind`, `dlg`, `typoActive`. `lst` for lists,
  `set` for sets, `map` for maps, `arr` for arrays, `coll` for collections.
  Constants likewise: `PATH_SETTINGS`, `KEY_TYPOGRAPHY`, `ARR_PERCENT`.
- Braces on the same line. No braces around a single-line `if` or `else`
  body; always braces for `for` and `while`. `catch`, `else` and `finally`
  start a new line.
- Two blank lines between methods. Four spaces, no tabs, in Java; lines up
  to about 110 characters. `pom.xml` is indented with tabs.
- Javadoc tags in lower case (`@param`, `@return`, `@throws`). Comments say
  why, in particular which Swing limitation a piece of code works around.
- Classes are package-private and `final` unless something needs more.
- SI units. Page margins are mm, font sizes pt, lengths in a typography are
  pixels at 100 % UI scaling.
- The UI never freezes: anything slow runs on its own daemon thread and
  comes back with `SwingUtilities.invokeLater` (see `exportPdf`,
  `onHyperlink`, `FileWatcher`).
- Logging is `System.out.println` with the message and what happens next.
  No stack trace for a failure the application survives.
- A settings or typography file written by an older version must still
  load: read the keys that are present, keep defaults for the rest, never
  fail on an unknown or malformed value.
- Never ask the user to confirm an action he just took himself.

## What to know before changing the rendering

Swing's `HTMLEditorKit` is an HTML 3.2 renderer with a subset of CSS. The
code works around it in several places; read the javadoc there first.

- `line-height` is ignored: line spacing is applied by `SpacedParagraphView`.
- Bullets are painted by `BulletListView`; the style sheet sets
  `list-style-type: none` on `ul`.
- Cell padding and spacing go in as HTML attributes on the table
  (`MarkdownHtml.setAttributes`); CSS margins and padding on cells are
  ignored.
- Strikethrough is `<s>`, task markers are ballot box characters.
- `<object>` and `<applet>` render as nothing and form submission is off, in
  `SafeHtmlKit`. This is a security property; see SECURITY.md and keep both
  in step.
- `MdElement.Cap` says which settings have an effect on which element; the
  typography dialog shows only those. A new setting needs its capability.
- The PDF does not go through Swing. `Typography.toPrintCss` says the same
  typography in CSS 2.1 and scales it to the body size the export asks for;
  its javadoc explains the units. A change to `toCss` usually needs its
  counterpart in `toPrintCss`.
