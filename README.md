<p align="center">
  <img src="docs/images/logo.png" alt="The Yreview logo" width="128">
</p>

# Yreview

Review code on any line, diff, or Markdown preview in git notes, then send or copy tasks to your AI coding agent

[![Install from the JetBrains Marketplace](https://img.shields.io/badge/JetBrains_Marketplace-Install-000000?style=for-the-badge&logo=jetbrains&logoColor=white)](https://plugins.jetbrains.com/plugin/34134-yreview)
[![Install from the VS Code Marketplace](https://img.shields.io/badge/VS_Code_Marketplace-Install-007ACC?style=for-the-badge)](https://marketplace.visualstudio.com/items?itemName=yeskiy.yreview)
[![Install from Open VSX](https://img.shields.io/badge/Open_VSX-Install-C160EF?style=for-the-badge&logo=eclipseide&logoColor=white)](https://open-vsx.org/extension/yeskiy/yreview)

[![License](https://img.shields.io/github/license/yeskiy/yreview)](https://github.com/yeskiy/yreview/blob/main/LICENSE)
[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/com.yeskiy.yreview)](https://plugins.jetbrains.com/plugin/34134-yreview)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/com.yeskiy.yreview)](https://plugins.jetbrains.com/plugin/34134-yreview)
[![VS Code Marketplace](https://vsmarketplacebadges.dev/version-short/yeskiy.yreview.svg)](https://marketplace.visualstudio.com/items?itemName=yeskiy.yreview)
[![VS Code installs](https://vsmarketplacebadges.dev/installs-short/yeskiy.yreview.svg)](https://marketplace.visualstudio.com/items?itemName=yeskiy.yreview)
[![Open VSX](https://img.shields.io/open-vsx/v/yeskiy/yreview)](https://open-vsx.org/extension/yeskiy/yreview)
[![Open VSX downloads](https://img.shields.io/open-vsx/dt/yeskiy/yreview)](https://open-vsx.org/extension/yeskiy/yreview)
[![Build](https://img.shields.io/github/actions/workflow/status/yeskiy/yreview/build.yml?branch=main)](https://github.com/yeskiy/yreview/actions/workflows/build.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=yeskiy_yreview&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=yeskiy_yreview)
[![Known Vulnerabilities](https://snyk.io/test/github/yeskiy/yreview/badge.svg)](https://snyk.io/test/github/yeskiy/yreview)

Yreview stores each comment as a git note in the git-appraise format inside your repository, with no server and no account. Comments stay local by default and push to your git remote only when you share them. The IntelliJ IDEA plugin and the VS Code extension read and write the same notes, so one team can mix both editors.

## How it works

1. **Comment in place** - Mark any line, range, diff side, or Markdown preview selection with a Markdown comment
2. **Hand tasks to an agent** - Send open comments and TODO tasks live to Claude Code or OpenCode, or copy them for other agents
3. **Resolve on completion** - When the agent calls `review_resolve` or appends finished task IDs to `done.txt`, Yreview marks each comment resolved

## IntelliJ IDEA

Write a comment on one line, a range of lines, or either side of a diff from the context menu, Alt+Enter, or Ctrl+Shift+G. On macOS, the plugin removes the default key, so assign a shortcut in Settings, Keymap. Each comment uses Markdown and opens inside an editor card with Resolve and Delete buttons.

![Select a line, press Ctrl+Shift+G, type a comment, save it, and see the gutter icon](docs/images/jetbrains/comment.gif)

![The open comment write box in IntelliJ IDEA](docs/images/jetbrains/comment-box.png)

Two teammates can comment on the same line, and the card displays both comments with Resolve and Delete buttons. Text under two or more open comments turns amber with a count, or shows an outline in high contrast themes.

![A second teammate comments on the same line, and the card shows both comments with Resolve and Delete](docs/images/jetbrains/thread.gif)

Earlier-commit comments follow their lines, show as outdated with their original text after edits, and appear as "file removed" when a file disappears. Files outside any git repository store local comments in a `.y-review` folder until a git repository with a commit covers them. With the Markdown plugin present, you can also comment on a selection in the Markdown preview.

![Write a comment on a selection in the Markdown preview](docs/images/jetbrains/preview.gif)

The Yreview tool window holds four tabs (Project, Current File, Scope Based, and Changelist) beside a preview pane. It lists open comments and IDE TODO items, plus a separate branch for open files outside the project, whose rows take no check. From any tab, you can send the checked tasks, the selected rows, or all tasks to the agent in a session tool window, or copy them for any agent.

![The Yreview tool window with Project, Current File, Scope Based, and Changelist tabs, the task tree, and the preview pane](docs/images/jetbrains/tool-window.gif)

![Select tasks and use Copy Selected or Send Selected to hand them to an agent](docs/images/jetbrains/send.gif)

The plugin registers four review tools on the built-in IDE MCP server. Benchmark numbers come from a Windows 11 fixture with 3,000 text files, 300 TODO lines, and 400 comments. First open after project start shows rows in 13 ms with 0 git processes. After plugin 1.2.1, a comment write starts 5 git processes (down from 11) and renders new rows in 69 ms (down from 763 ms). Switching from Project to Changelist shows rows in 80 ms (down from 126 ms). A comment write plus reload with the preview on starts 5 git processes (down from 8).

Reference: [docs/reference.md](docs/reference.md#where-the-comments-are-stored) and [jetbrains/README.md](jetbrains/README.md)

## VS Code

Select one or more lines and press Ctrl+Alt+G (Cmd+Alt+G on macOS), or pick Add Review Comment from the editor context menu. Save with Save Local, Save Shared, or Ctrl+Enter (Cmd+Enter on macOS), or press Escape or Discard to close a new box. Enable `yreview.intellijKey` if you also want Ctrl+Shift+G.

![Select lines, press Ctrl+Alt+G, write a comment, and save it](docs/images/vscode/comment.gif)

Both sides of a diff take comments: the left side writes to that revision's note and the working tree side writes to HEAD. Earlier-commit comments follow their lines, flag changed lines as outdated with their original text, and list removed files as "file removed". Text under two or more open comments gets an amber highlight and a count, or an outline in high contrast themes.

![A comment on one side of a diff](docs/images/vscode/diff.png)

Open `Yreview: Open Review Preview to the Side` to render Markdown with built-in preview styles and extension preview scripts. Select text and press Ctrl+Alt+G to comment on its source lines, and the preview marks each commented block with a count. The built-in Markdown preview also marks commented blocks and adds Add Review Comment to its context menu. The rich Markdown editor in VS Code 1.146 and later takes comments too.

![A comment in the review preview of a Markdown file](docs/images/vscode/preview.gif)

The Yreview activity bar container holds three views: Project, Current File, and Local Changes (files from `git status`). Each view lists open comments and `git grep` TODO items with glob filtering, grouping, resolved toggles, navigation, check controls, Resolve, and Delete. Open files outside the workspace add an unchecked branch that Send skips while Copy includes them with absolute paths.

![The task views opening a task and handing tasks to the agent](docs/images/vscode/tasks.gif)

![The three task views in the activity bar](docs/images/vscode/task-views.png)

The agent runs in a VS Code terminal in the panel or editor. The extension gives VS Code chat the four review tools as language model tools and registers them as an MCP server for Cursor. In remote windows, the extension runs on the workspace host. It declares Agents window support for VS Code 1.144 and later, though no CI run checks that window yet.

Extension guide: [vscode/README.md](vscode/README.md)

## Feature comparison

| Feature | IntelliJ IDEA | VS Code |
|---|---|---|
| Comment shortcut | `Ctrl+Shift+G`, context menu, `Alt+Enter` (macOS: assign in Settings, Keymap) | `Ctrl+Alt+G` (`Cmd+Alt+G` on macOS), context menu, optional `Ctrl+Shift+G` |
| Diff comments | Both sides of a diff | Both sides of a diff |
| Markdown preview | Markdown preview (requires the Markdown plugin) | Review preview, built-in Markdown preview, rich Markdown editor (1.146+) |
| Storage | Git notes (`refs/notes/y-review/local`, `refs/notes/devtools/discuss`), `.y-review` outside git | Git notes (`refs/notes/y-review/local`, `refs/notes/devtools/discuss`), `.y-review` outside git |
| Cross-editor notes | Shared with VS Code on the same major and minor version | Shared with IntelliJ IDEA on the same major and minor version |
| Outdated and overlaps | Follows lines, marks outdated and removed files, amber overlap highlight | Follows lines, marks outdated and removed files, amber overlap highlight |
| Replies | Not offered | Not offered |
| Task views | Tool window with Project, Current File, Scope Based, Changelist tabs and preview pane | Activity bar with Project, Current File, Local Changes views, glob filter, grouping |
| TODO items | Uses IDE TODO patterns | Scans with `git grep` and `yreview.todoPatterns` |
| Agent terminal | Session tool window | Terminal in panel or editor |
| Live Send | Claude Code and OpenCode only | Claude Code and OpenCode only |
| Copy handoff | Clipboard prompt plus `AGENT.md` and `tasks.json` | Clipboard prompt plus `AGENT.md` and `tasks.json` |
| Review MCP tools | `review_resolve` on the channel server, plus four tools on the built-in IDE MCP server | `review_resolve` plus four tools on the channel server, VS Code chat tools, Cursor MCP |
| Color customization | Settings, Editor, Color Scheme | `workbench.colorCustomizations` |
| Maximize editor switch | Hide editor beside maximized tool window (off by default) | Not available |
| Remote windows | Not checked in CI | Runs on workspace host (Remote-SSH, WSL, Dev Containers) |

## Agents

Send delivers tasks to a live session only for Claude Code (through the channel) and OpenCode (through its own loopback port). Every other agent uses Copy, which places a prompt on the clipboard and writes `AGENT.md` and `tasks.json` into `<git dir>/y-review/<window>/`. In VS Code, run `Yreview: Choose Agent` to see which agents are on your machine and whether Send works for each one. In IntelliJ IDEA, the agent box in Settings, Tools, Yreview shows the same.

| Agent | Send to a live session | How the review tools reach it |
|---|---|---|
| Claude Code (`claude`) | Yes, channel | Flag `--mcp-config` |
| OpenCode (`opencode`) | Yes, local HTTP port | Variable `OPENCODE_CONFIG` |
| OpenAI Codex CLI (`codex`) | No, Copy only | Config keys on the command line |
| Antigravity CLI (`agy`) | No, Copy only | `agy mcp add`, after you press Add |
| Gemini CLI (`gemini`) | No, Copy only | Variable `GEMINI_CLI_SYSTEM_DEFAULTS_PATH` |
| GitHub Copilot CLI (`copilot`) | No, Copy only | Flag `--additional-mcp-config @<file>` |
| Cursor CLI (`cursor-agent` or `agent`) | No, Copy only | `.cursor/mcp.json`, after you press Add |
| Aider (`aider`), Amp (`amp`) | No, Copy only | None |
| Another agent (custom command), No agent | No, Copy only | None |

Both products expose four MCP review tools: `review_list_comments`, `review_resolve_comment`, `review_add_comment`, and `review_open_comment`. `review_add_comment` lets an agent record a finding for a person to read. `review_open_comment` opens the file at that line, or opens a diff for an older commit. For Claude Code, Yreview passes `--mcp-config <file>` and `--dangerously-load-development-channels server:y-review`. Without that second flag, comments never arrive in the open turn.

You can switch the channel off in settings. Yreview then opens no port and starts no server, and Send writes the handoff files and copies the prompt. No automated CI check covers the end-to-end Claude Code send-and-resolve loop yet. See [docs/reference.md](docs/reference.md#what-the-plugin-runs) for the exact commands and flags.

## Requirements

### IntelliJ IDEA

| Item | Requirement |
|---|---|
| IDE | IntelliJ IDEA 2026.2 or 2026.3, builds 262 to 263.* (the Plugin Verifier checks 2026.2.2 and 2026.3) |
| Git | Installed. The plugin runs the git program that the IDE Git settings name |
| Node.js | Not needed |
| Command line agent | Optional (comment features work without one) |

### VS Code

| Item | Requirement |
|---|---|
| Editor | VS Code 1.101 or later (also tested in Windsurf, VSCodium, and Cursor) |
| Git | 2.24 or later |
| Workspace | Trusted workspace. Virtual workspaces are not supported |
| Home folder | Files directly in your home folder get no comment |
| Folder outside git | Local comments only. Do not open the same folder in two editors at once |

CI checks 1-3 and 6-14 pass on Local Windows, WSL, and Dev Containers (VS Code 1.146.0), plus Windsurf and VSCodium on Linux and Windows. Remote-SSH matches those results, except check 11 failed in 4 of the first 12 CI runs. On Cursor 3.30.14 (Linux and Windows), 7 checks passed (2, 3, 8, 11, 12, 13, 14). Checks 1, 6, 7, 9, and 10 are not automated in Cursor due to a sign-in screen and a file picker. In the 2026-12-12 compatibility run, Cursor 3.34.14 on Windows did not finish its install. Cursor on Windows is not checked in the current run. Checks 4 and 5 and Codespaces are not checked yet. See the [compatibility table](CONTRIBUTING.md#for-maintainers-the-remote-check-of-the-vs-code-extension).

## Install

- **JetBrains Marketplace** - Install plugin `com.yeskiy.yreview` (ID 34134) from the [JetBrains Marketplace page](https://plugins.jetbrains.com/plugin/34134-yreview)
- **GitHub release archive** - Download the IntelliJ plugin zip from the [GitHub releases page](https://github.com/yeskiy/yreview/releases)
- **VS Code Marketplace** - Install `yeskiy.yreview` from the [VS Code Marketplace page](https://marketplace.visualstudio.com/items?itemName=yeskiy.yreview)
- **Open VSX** - Install `yeskiy/yreview` from [Open VSX](https://open-vsx.org/extension/yeskiy/yreview) for Windsurf, VSCodium, or Cursor
- **From source** - Follow [jetbrains/README.md](jetbrains/README.md) or [CONTRIBUTING.md](CONTRIBUTING.md)

## Settings

In IntelliJ IDEA, open Settings, Tools, Yreview (and Settings, Editor, Color Scheme for highlight colors). In VS Code, run `Yreview: Open Settings`, and use `workbench.colorCustomizations` for highlight colors.

- Full IntelliJ and shared settings reference: [docs/reference.md](docs/reference.md#settings-reference)
- VS Code settings table: [vscode/README.md](vscode/README.md#settings)

## Privacy

Yreview needs no server, needs no account, and sends no telemetry. Local comments stay in `refs/notes/y-review/local`, and Yreview never pushes that ref. Only a shared comment (`refs/notes/devtools/discuss`) reaches the network, pushed to the git remote you choose. After your first share, Yreview asks before adding `refs/notes/devtools/*:refs/notes/devtools/*` to your fetch refspec.

Each comment record is one JSON line, and resolving appends a second record so history stays intact. Plain `git` reads every note without Yreview installed. The review bridge listens only on `127.0.0.1` on an OS-chosen port and requires a fresh bearer secret per run. Read [SECURITY.md](SECURITY.md) for security reporting details.

## License

Apache License 2.0

- License text: [LICENSE](LICENSE)
- Third-party notices: [NOTICE](NOTICE)
- Contributing guide: [CONTRIBUTING.md](CONTRIBUTING.md)
- Issue tracker: [github.com/yeskiy/yreview/issues](https://github.com/yeskiy/yreview/issues)
