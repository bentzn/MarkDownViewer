# MarkdownViewer

Author Claude/bentzn

A desktop viewer for local Markdown files (GitHub flavoured), written in
Java 21 with Swing. It shows a Markdown file and never changes it.

## Features

- File > Open file (Ctrl+O), Reload (F5), Export to PDF. A file can also be
  named on the command line.
- Reloads by itself when the file on disk changes, keeping the relative
  scroll position.
- GitHub flavoured Markdown: tables, strikethrough, autolinks and task
  lists.
- UI > UI scaling, 50 to 300 %, scales the document and the application's
  own windows alike.
- UI > Typography: named typographies with one style per Markdown element,
  chosen from the menu and edited in a dialog (Apply previews, OK saves,
  Cancel restores). "Standard" always exists.
- Search > Find (Ctrl+F), Find next (F3), Find previous (Shift+F3).
- Export to PDF with page size, orientation, body size, margins and page
  number; the fonts of the typography are embedded.
- A clicked link to a local Markdown file opens in the viewer; any other
  link goes to the desktop's default handler.

## Requirements

- Java 21
- Maven 3.9 or later
- A Linux desktop

## Build

```
mvn clean package
```

The result is `target/markdown-viewer-0.0.1-SNAPSHOT.jar`, a runnable jar
with every dependency included.

## Run

```
java -jar target/markdown-viewer-0.0.1-SNAPSHOT.jar [file.md]
```

## Install as a desktop application

```
./create_or_update_desktop_entry.sh
```

Run it as your own user, not as root. It builds the jar, then uses `sudo` to
copy the jar to `/usr/local/bin` and the icon to
`/usr/share/icons/hicolor/64x64/apps`, and writes the desktop entry
`~/.local/share/applications/MarkdownViewer.desktop`, registered for
`text/markdown` and `text/x-markdown`. If `update-desktop-database` is
missing it installs `desktop-file-utils` with `apt`, so that step assumes a
Debian-based distribution.

## Files it writes

- `~/.markdown-viewer/settings` - UI scaling, the chosen typography and the
  PDF settings.
- `~/.markdown-viewer/typographies/*.properties` - one file per typography.
- The PDF, where you choose to save it.

What it reads, writes and switches off in Swing's HTML renderer is in
[SECURITY.md](SECURITY.md). Note that images in a Markdown file load from
wherever they point, so opening a file can make network requests.

## Built with

- [commonmark-java](https://github.com/commonmark/commonmark-java) - Markdown parsing
- [FlatLaf](https://github.com/JFormDesigner/FlatLaf) - look and feel
- [openhtmltopdf](https://github.com/openhtmltopdf/openhtmltopdf) - PDF export

## Licence

Apache License 2.0, see [LICENSE](LICENSE).
