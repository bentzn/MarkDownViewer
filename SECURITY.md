# Security

Author Claude/bentzn

## Scope

MarkdownViewer is a read-only desktop viewer for local Markdown files. It is a
developer tool for the operator's own workstation.

## What the tool does with the system

- Reads the one file named on the command line or chosen in the file dialog,
  as UTF-8. It never writes a file.
- Raw HTML in the Markdown is passed through to Swing's HTML renderer, as
  GitHub does. Two Swing behaviours are switched off:
  - `<object>` and `<applet>` render as nothing. Swing's own ObjectView would
    instantiate any Java class the tag names.
  - Form submission is disabled; a submit button in raw HTML does nothing.
- Images load from wherever `src` points, including remote `http(s)` URLs.
  Opening a file can therefore make network requests.
- A clicked link to a local `.md` file opens in the viewer. Any other link is
  handed to the desktop's default handler (`java.awt.Desktop.browse`).
