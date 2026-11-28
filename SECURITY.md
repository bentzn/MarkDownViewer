# Security

Author Claude/bentzn

## Scope

MarkdownViewer is a desktop viewer for local Markdown files. It never changes
the Markdown file it shows. It is a developer tool for the operator's own
workstation.

## What the tool does with the system

- Reads the file named on the command line, chosen in the file dialog or
  reached through a clicked link to a local Markdown file, as UTF-8. It
  watches that file's directory and reads the file again when it changes.
- Writes only these:
  - `~/.markdown-viewer/settings`, its own settings.
  - `~/.markdown-viewer/typographies/*.properties`, one file per typography.
    Saving from the typography editor rewrites them and deletes the
    `.properties` files in that directory that no longer belong to a
    typography.
  - On File > Export to PDF, the PDF at the path chosen in the save dialog,
    by way of a temporary file in the system's temporary directory. An
    existing file is replaced only after the user confirms it.
- For a PDF export it reads TrueType files from `~/.fonts`,
  `~/.local/share/fonts`, `/usr/share/fonts`, `/usr/local/share/fonts` and the
  Java runtime's `lib/fonts`, to embed the fonts the typography names.
- Raw HTML in the Markdown is passed through to Swing's HTML renderer, as
  GitHub does. Two Swing behaviours are switched off:
  - `<object>` and `<applet>` render as nothing. Swing's own ObjectView would
    instantiate any Java class the tag names.
  - Form submission is disabled; a submit button in raw HTML does nothing.
- Images load from wherever `src` points, including remote `http(s)` URLs.
  Opening a file can therefore make network requests.
- A clicked link to a local `.md` file opens in the viewer. Any other link is
  handed to the desktop's default handler (`java.awt.Desktop.browse`).
