# NoteFlow · Advanced Notepad

NoteFlow is an upgraded Java Swing notepad clone focused on a calm, fast, and polished writing workflow. It keeps the original dependency-free desktop approach while adding a modern three-panel workspace and practical power-user features.

## What changed

The original one-text-area sample has been rebuilt into a complete note workspace with a library sidebar, searchable note collection, rich editor toolbar, markdown preview mode, note intelligence panel, autosave state, focus mode, and a local-vault visual system. The application ships with a custom NoteFlow icon generated for the project and uses a dark indigo/cyan/violet visual language.

### Advanced features

- Multi-note library with pinned notes, collections, timestamps, and instant full-text search.
- Autosave indicator with live updated timestamps.
- Markdown-aware writing experience with headings, emphasis, bullets, inline code, preview mode, and a reference note with table syntax.
- Live word count, character count, reading-time estimate, UTF-8 status, and note intelligence panel.
- Line numbers, adjustable editor type size, focus mode, and one-click preview toggle.
- Command palette via `Ctrl + K` and keyboard shortcuts for new, open, save, find, preview, and focus mode.
- Export the current note to HTML or Markdown.
- Import Markdown files, including automatic extraction of a leading H1 title.
- Delete notes with confirmation and create new notes without leaving the workspace.
- Offline-first behavior: sample notes are in memory and no external services or network access are required.

## Build and run

The project targets Java 17 and uses only the standard library and Swing. If Maven is available:

```bash
mvn clean package
mvn exec:java
```

The main class is:

```text
com.mycompany.advancenotepad.AdvanceNotepad
```

A direct JDK build is also possible:

```bash
mkdir -p target/classes
javac -encoding UTF-8 -d target/classes src/main/java/com/mycompany/advancenotepad/AdvanceNotepad.java
cp -R src/main/resources/. target/classes/
java -cp target/classes com.mycompany.advancenotepad.AdvanceNotepad
```

## Shortcuts

| Action | Shortcut |
| --- | --- |
| New note | `Ctrl + N` |
| Open Markdown | `Ctrl + O` |
| Save Markdown | `Ctrl + S` |
| Command palette | `Ctrl + K` |
| Find in note | `Ctrl + F` |
| Toggle Markdown preview | `Ctrl + Shift + P` |
| Toggle focus mode | `Ctrl + Shift + F` |

## Project layout

```text
src/main/java/com/mycompany/advancenotepad/AdvanceNotepad.java
src/main/resources/noteflow-icon.png
pom.xml
README.md
```
