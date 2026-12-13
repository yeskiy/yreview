<p align="center">
  <img src="docs/images/logo.png" alt="The Yreview logo" width="128">
</p>

# Yreview

Comment on any line, diff, or Markdown preview in git notes, then send or copy tasks to your AI coding agent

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

Yreview stores every comment as a git note in the git-appraise format inside your repository, with no server and no account. Your comments stay local by default and push to your remote only when you share them. The IntelliJ IDEA plugin and the VS Code extension read and write the same notes, so your team can mix editors.

## How it works

1. **Comment where you read** - Leave Markdown comments on any line, range, diff side, or Markdown preview selection
2. **Hand tasks to your agent** - Send tasks live to Claude Code or OpenCode, or copy a ready prompt for any other agent
3. **Watch comments close on finish** - When the agent calls `review_resolve` or writes to `done.txt`, Yreview marks each comment resolved

## IntelliJ IDEA

Capture every review note right in the code without switching tools. Comment on a line, a range, or either side of a diff via `Ctrl+Shift+G`, `Alt+Enter`, or the context menu. On macOS, assign your own key in Settings, Keymap. Each comment uses Markdown and sits in an editor card with Resolve and Delete buttons.

![Select a line, press Ctrl+Shift+G, type a comment, save it, and see the gutter icon](docs/images/jetbrains/comment.gif)

![The open comment write box in IntelliJ IDEA](docs/images/jetbrains/comment-box.png)

Spot overlapping feedback at a glance. Text under two or more open comments turns amber with a count, or shows an outline in high contrast themes.

![A second teammate comments on the same line, and the card shows both comments with Resolve and Delete](docs/images/jetbrains/thread.gif)

Keep your review notes useful while the branch moves. Comments from earlier commits follow their lines and flag changed code as outdated with the original text. Comments on deleted files stay visible in the task views as "file removed". Outside any git repository, comments stay local in a `.y-review` folder and move into git notes once a git repository with a commit covers them. With the Markdown plugin installed, you can also comment on a Markdown preview selection.

![Write a comment on a selection in the Markdown preview](docs/images/jetbrains/preview.gif)

Work through every comment and IDE TODO item from one tool window. When the project index is ready, the plugin reads your review tasks in the background, so the first open of the tool window finds them ready. Save a comment, and it shows in the task list right away. Switch across Project, Current File, Scope Based, and Changelist tabs beside a preview pane. Open files outside the project appear in their own branch.

![The Yreview tool window with Project, Current File, Scope Based, and Changelist tabs, the task tree, and the preview pane](docs/images/jetbrains/tool-window.gif)

Hand checked items, selected rows, or the whole tab to your agent in one action. Send pushes tasks into a running Claude Code or OpenCode session in the IDE session tool window. Copy prepares a prompt for any other agent. The plugin also adds four review tools to the built-in IDE MCP server.

![Select tasks and use Copy Selected or Send Selected to hand them to an agent](docs/images/jetbrains/send.gif)

Reference: [docs/reference.md](docs/reference.md#where-the-comments-are-stored) and [jetbrains/README.md](jetbrains/README.md)

## VS Code

Leave pull-request-style comments right inside VS Code. Select lines and press `Ctrl+Alt+G` (`Cmd+Alt+G` on macOS), or pick Add Review Comment from the context menu. Save with Save Local, Save Shared, or `Ctrl+Enter` (`Cmd+Enter` on macOS). Press Escape or Discard to close an open box, and set `yreview.intellijKey` if you want `Ctrl+Shift+G` too.

![Select lines, press Ctrl+Alt+G, write a comment, and save it](docs/images/vscode/comment.gif)

Comment directly on either side of a diff. The left side writes to that revision's note, and the working tree side writes to HEAD. Earlier-commit comments follow their lines, flag changed lines as outdated with the original text, and label deleted files as "file removed". Overlapping open comments turn amber with a count, or show an outline in high contrast themes.

![A comment on one side of a diff](docs/images/vscode/diff.png)

Review Markdown specs in rendered view while saving comments straight to their source lines. Open `Yreview: Open Review Preview to the Side` to render Markdown with built-in preview styles and extension preview scripts. Select text and press `Ctrl+Alt+G` to comment on its source lines, with block counts marked in the preview. The built-in Markdown preview and the rich Markdown editor in VS Code 1.146 and later take comments too.

![A comment in the review preview of a Markdown file](docs/images/vscode/preview.gif)

Keep every open comment and `git grep` TODO in one activity bar container. Switch across Project, Current File, and Local Changes (`git status` files) with glob filtering, grouping, resolved toggles, navigation, Resolve, and Delete. Open tabs outside the workspace appear in a branch without check boxes. Copy includes those tasks with absolute paths, and Send skips them.

![The task views opening a task and handing tasks to the agent](docs/images/vscode/tasks.gif)

![The three task views in the activity bar](docs/images/vscode/task-views.png)

Run your agent right inside a VS Code terminal in the panel or editor. VS Code chat gets the four review tools as language model tools, and Cursor gets them as a registered MCP server. In remote windows, the extension runs on the workspace host alongside git, the bridge, and the agent terminal.

Extension guide: [vscode/README.md](vscode/README.md)

## Feature comparison

Share one review workflow across IntelliJ IDEA and VS Code. Matching major and minor versions read and write the exact same git notes.

| Feature             | IntelliJ IDEA                                                                                   | VS Code                                                                                         |
| ------------------- | ----------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------- |
| Comment shortcut    | `Ctrl+Shift+G`, context menu, `Alt+Enter` (macOS: set in Settings, Keymap)                      | `Ctrl+Alt+G` (`Cmd+Alt+G` on macOS), context menu, optional `Ctrl+Shift+G`                      |
| Diff comments       | Both sides of a diff                                                                            | Both sides of a diff                                                                            |
| Markdown preview    | Markdown preview (with the Markdown plugin)                                                     | Review preview, built-in preview, rich Markdown editor (1.146+)                                 |
| Storage             | Git notes (`refs/notes/y-review/local`, `refs/notes/devtools/discuss`), `.y-review` outside git | Git notes (`refs/notes/y-review/local`, `refs/notes/devtools/discuss`), `.y-review` outside git |
| Cross-editor notes  | Shared with VS Code on matching major and minor versions                                        | Shared with IntelliJ IDEA on matching major and minor versions                                  |
| Edits and overlaps  | Follows lines, flags outdated and removed files, amber overlap highlight                        | Follows lines, flags outdated and removed files, amber overlap highlight                        |
| Task views          | Project, Current File, Scope Based, Changelist tabs with preview pane                           | Project, Current File, Local Changes views with glob filter and grouping                        |
| TODO items          | IDE TODO patterns                                                                               | `git grep` with `yreview.todoPatterns`                                                          |
| Agent terminal      | Session tool window                                                                             | Terminal in panel or editor                                                                     |
| Live Send           | Claude Code and OpenCode                                                                        | Claude Code and OpenCode                                                                        |
| Copy handoff        | Clipboard prompt plus `AGENT.md` and `tasks.json`                                               | Clipboard prompt plus `AGENT.md` and `tasks.json`                                               |
| Review MCP tools    | `review_resolve` on the channel server, four review tools on IDE MCP server                     | `review_resolve` and four review tools on channel server, VS Code chat, Cursor MCP              |
| Color customization | Settings, Editor, Color Scheme                                                                  | `workbench.colorCustomizations`                                                                 |

## Agents

Turn review comments into finished code without writing prompts by hand. Send goes straight into a running Claude Code or OpenCode session. Every other agent gets a ready prompt through Copy, plus `AGENT.md` and `tasks.json` in `<git dir>/y-review/<window>/`. Run `Yreview: Choose Agent` in VS Code, or open Settings, Tools, Yreview in IntelliJ IDEA, to see which installed agents support Send.

| Agent                                    | Send to a live session | How the review tools reach it              |
| ---------------------------------------- | ---------------------- | ------------------------------------------ |
| Claude Code (`claude`)                   | Yes, channel           | Flag `--mcp-config`                        |
| OpenCode (`opencode`)                    | Yes, local HTTP port   | Variable `OPENCODE_CONFIG`                 |
| OpenAI Codex CLI (`codex`)               | No, Copy only          | Config keys on the command line            |
| Antigravity CLI (`agy`)                  | No, Copy only          | `agy mcp add`, after you press Add         |
| Gemini CLI (`gemini`)                    | No, Copy only          | Variable `GEMINI_CLI_SYSTEM_DEFAULTS_PATH` |
| GitHub Copilot CLI (`copilot`)           | No, Copy only          | Flag `--additional-mcp-config @<file>`     |
| Cursor CLI (`cursor-agent` or `agent`)   | No, Copy only          | `.cursor/mcp.json`, after you press Add    |
| Aider (`aider`), Amp (`amp`)             | No, Copy only          | None                                       |
| Another agent (custom command), No agent | No, Copy only          | None                                       |

Give your agent direct access to review comments through four MCP tools: `review_list_comments`, `review_resolve_comment`, `review_add_comment`, and `review_open_comment`. An agent can leave findings for you with `review_add_comment`, or open a file line or diff with `review_open_comment`. If you do not want a local server, switch the channel off in the settings. Send then writes the handoff files and copies the prompt.

Exact commands and flags: [docs/reference.md](docs/reference.md#what-the-plugin-runs)

## Requirements

### IntelliJ IDEA

| Item               | Requirement                                         |
| ------------------ | --------------------------------------------------- |
| IDE                | IntelliJ IDEA 2026.2 or 2026.3, builds 262 to 263.* |
| Git                | The git that the IDE Git settings name              |
| Node.js            | Not needed                                          |
| Command line agent | Optional                                            |

### VS Code

| Item      | Requirement                                                                              |
| --------- | ---------------------------------------------------------------------------------------- |
| Editor    | VS Code 1.101 or later                                                                   |
| Git       | 2.24 or later                                                                            |
| Workspace | Trusted workspace. Virtual workspaces are not supported                                  |
| Folder    | Git repository or local folder outside git, excluding files directly in your home folder |

The [compatibility table](https://github.com/yeskiy/yreview/blob/main/CONTRIBUTING.md#for-maintainers-the-remote-check-of-the-vs-code-extension) lists the setups that CI checks: VS Code on Windows, Remote-SSH, WSL, Dev Containers, Windsurf, VSCodium, and Cursor.

## Install

- **JetBrains Marketplace** - Install `com.yeskiy.yreview` (ID 34134) from the [JetBrains Marketplace page](https://plugins.jetbrains.com/plugin/34134-yreview)
- **GitHub release archive** - Download the IntelliJ plugin zip from the [GitHub releases page](https://github.com/yeskiy/yreview/releases)
- **VS Code Marketplace** - Install `yeskiy.yreview` from the [VS Code Marketplace page](https://marketplace.visualstudio.com/items?itemName=yeskiy.yreview)
- **Open VSX** - Install `yeskiy/yreview` from [Open VSX](https://open-vsx.org/extension/yeskiy/yreview) for Windsurf, VSCodium, or Cursor
- **From source** - Follow [jetbrains/README.md](jetbrains/README.md) or [CONTRIBUTING.md](CONTRIBUTING.md)

## Settings

Configure Yreview inside your editor: Settings, Tools, Yreview in IntelliJ IDEA, or `Yreview: Open Settings` in VS Code. Adjust highlight colors in Settings, Editor, Color Scheme (IntelliJ IDEA) or `workbench.colorCustomizations` (VS Code).

- Full IntelliJ and shared settings reference: [docs/reference.md](docs/reference.md#settings-reference)
- VS Code settings table: [vscode/README.md](vscode/README.md#settings)

## Privacy

Your review notes stay on your machine until you share them. Yreview does not need a server or an account, and it sends no telemetry. Local comments live in `refs/notes/y-review/local`, and Yreview never pushes that ref. Only shared comments (`refs/notes/devtools/discuss`) reach the network, pushed to the git remote you pick. After your first share, Yreview asks before adding `refs/notes/devtools/*:refs/notes/devtools/*` to your fetch refspec.

You keep full access to your notes in plain git. Each comment record is one JSON line, and resolving appends a second record so history stays intact. Plain `git` reads every note without Yreview installed. The local bridge listens only on `127.0.0.1` on an OS-chosen port and requires a secret token that is new for each run.

Security reporting: [SECURITY.md](SECURITY.md)

## License

Apache License 2.0

- License text: [LICENSE](LICENSE)
- Third-party notices: [NOTICE](NOTICE)
- Contributing guide: [CONTRIBUTING.md](CONTRIBUTING.md)
- Issue tracker: [github.com/yeskiy/yreview/issues](https://github.com/yeskiy/yreview/issues)
