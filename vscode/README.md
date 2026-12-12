# Yreview

Review code on any line, diff, or Markdown preview in git notes, then send or copy tasks to your AI coding agent

Yreview stores each comment as a git note inside your repository, with no server and no account. Comments stay local by default and push to your git remote only when you share them. The same notes work with the [Yreview plugin for IntelliJ IDEA](https://plugins.jetbrains.com/plugin/34134-yreview) on matching major and minor versions. One team can mix both editors.

![Select lines, press Ctrl+Alt+G, write a comment, and save it](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/comment.gif)

## How it works

1. **Comment in place** - Mark any line, range, diff side, or Markdown preview selection in Markdown
2. **Hand tasks to an agent** - Send open tasks live to Claude Code or OpenCode, or copy them for other agents
3. **Resolve on completion** - When the agent calls `review_resolve` or appends finished task IDs to `done.txt`, Yreview marks each comment resolved

![The task views opening a task and handing tasks to the agent](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/tasks.gif)

## Agents and review tools

Send reaches a live session only for Claude Code (through the channel) and OpenCode (through its own loopback port). Every other agent uses Copy, which puts a prompt on your clipboard and writes `AGENT.md` and `tasks.json` into `<git dir>/y-review/<window>/`. The agent runs inside a VS Code terminal in the panel or editor.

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

For Claude Code, Yreview passes `--mcp-config <file>` and `--dangerously-load-development-channels server:y-review`. Without that second flag, comments never arrive in the open turn. No automated CI check covers the end-to-end Claude Code send-and-resolve loop yet.

The channel server exposes `review_resolve` plus four review tools: `review_list_comments`, `review_resolve_comment`, `review_add_comment`, and `review_open_comment`. `review_add_comment` lets an agent leave a finding for a person to read. `review_open_comment` opens the file at that line, or opens a diff for an older commit.

VS Code chat receives the four review tools as language model tools. Cursor receives them as a registered MCP server. The bridge listens on `127.0.0.1` on an OS-chosen port with a fresh bearer secret per run. If you switch `yreview.channel` off, Yreview opens no port and starts no server. Send then writes the handoff files and copies the prompt.

## Write a comment

1. Select one or more lines in an editor
2. Press `Ctrl+Alt+G` (`Cmd+Alt+G` on macOS), or pick Add Review Comment from the editor context menu
3. Write the comment in Markdown
4. Click Save Local, click Save Shared, or press `Ctrl+Enter` (`Cmd+Enter` on macOS)

Press Escape or click Discard to close a new comment box. Turn on `yreview.intellijKey` to also bind `Ctrl+Shift+G` to Add Review Comment.

![A comment on two lines](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/thread.png)

Both sides of a diff take comments. A comment on the left side goes to that revision's note, and a comment on the working tree side goes to HEAD. Diff views of other extensions take no comments.

![A comment on one side of a diff](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/diff.png)

Comments from earlier commits follow their lines. When commented lines change, the comment shows as outdated with its original text. A comment on a removed file appears in the task views as "file removed".

Text under two or more open comments turns amber with a count, or shows an outline in high contrast themes. Adjust comment colors through `workbench.colorCustomizations`. The comment box opens on the first line of the commented text, so the VS Code Comments view shows only that line for each comment.

Files outside any git repository still take comments in the nearest `.y-review` folder. Folder stores have no remote, so Yreview keeps them local and hides Save Shared there. When a git repository with a commit starts to cover that folder, Yreview moves the records into git notes. Do not open one folder outside git in two editors at once, because parallel writes can get lost.

## The review preview

Run `Yreview: Open Review Preview to the Side` to render a Markdown file with the built-in preview engine, styles, and extension preview scripts. Select text in the preview and press `Ctrl+Alt+G` to comment on its source lines. The preview marks each commented block with a count.

![A comment in the review preview of a Markdown file](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/preview.gif)

![The review preview with a marked block and its comments](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/preview.png)

The built-in Markdown preview also marks commented blocks and adds Add Review Comment to its context menu. The rich Markdown editor in VS Code 1.146 and later also takes comments.

## The task views

Open the Yreview container in the activity bar to see open review comments and TODO items across three views

| View          | Content                                                           |
| ------------- | ----------------------------------------------------------------- |
| Project       | Open comments and TODO items of the workspace                     |
| Current File  | Open comments and TODO items of the current file or its preview   |
| Local Changes | Open comments and TODO items of the files that `git status` names |

Each view provides Filter (glob), Group By, Show and Hide Resolved Comments, Previous and Next Task, Check All, Clear Checks, Resolve, and Delete. Run `Yreview: Send Review Tasks to the Agent` or `Yreview: Copy Review Tasks` to hand tasks to an agent.

![The three task views in the activity bar](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/task-views.png)

Yreview finds TODO items using `git grep` and the patterns in `yreview.todoPatterns`. A slow pattern makes the scan slow. An open tab or review preview of a file outside the workspace adds a separate branch for open files only, with no check boxes. Send skips those outside tasks, while Copy includes them with absolute paths.

## Requirements

| Item        | Requirement                                                                    |
| ----------- | ------------------------------------------------------------------------------ |
| VS Code     | 1.101 or later                                                                 |
| Git         | 2.24 or later                                                                  |
| Workspace   | Trusted workspace. Virtual workspaces are not supported                        |
| Folder      | Git repository or local folder (`.y-review` stores outside git are local only) |
| Home folder | Files directly in your home folder get no comment                              |

Install from the [VS Code Marketplace](https://marketplace.visualstudio.com/items?itemName=yeskiy.yreview) or [Open VSX](https://open-vsx.org/extension/yeskiy/yreview). In a remote window, Yreview runs on the workspace host. Git, the bridge, the agent terminal, and `~/.y-review/` all live on that remote host. Yreview declares Agents window support (`capabilities.agentsWindow.supported: true`) for VS Code 1.144 and later, though no CI run checks that window yet.

CI checks 1-3 and 6-14 pass on Local Windows, WSL, and Dev Containers (VS Code 1.146.0), plus Windsurf and VSCodium on Linux and Windows. Remote-SSH matches those checks, except check 11 failed in 4 of the first 12 CI runs. On Cursor 3.30.14 (Linux and Windows), 7 checks passed (2, 3, 8, 11, 12, 13, 14). Checks 1, 6, 7, 9, and 10 are not automated in Cursor due to a sign-in screen and a file picker. In the 2026-12-12 run, Cursor 3.34.14 on Windows did not finish its install. Cursor on Windows is not checked in the current run. Checks 4 and 5 and Codespaces are not checked yet. See the [compatibility table](https://github.com/yeskiy/yreview/blob/main/CONTRIBUTING.md#for-maintainers-the-remote-check-of-the-vs-code-extension).

## Settings

Run `Yreview: Open Settings` to inspect every setting. Run `Yreview: Choose Agent` to see which agents are on your machine and whether Send works for each one.

| Setting                    | Default                     | Effect                                                                 |
| -------------------------- | --------------------------- | ---------------------------------------------------------------------- |
| `yreview.newComments`      | `local`                     | The save button that the comment box shows first (`local` or `shared`) |
| `yreview.remote`           | `origin`                    | Git remote that receives shared comments                               |
| `yreview.writeRefspec`     | `true`                      | Ask after the first share before adding the notes fetch refspec        |
| `yreview.editorMarks`      | `true`                      | Show comment marks in the editor                                       |
| `yreview.channel`          | `true`                      | Run the loopback bridge for live Send and review tools                 |
| `yreview.intellijKey`      | `false`                     | Also bind `Ctrl+Shift+G` to Add Review Comment                         |
| `yreview.todoPatterns`     | `\btodo\b.*`, `\bfixme\b.*` | Patterns for `git grep` TODO scanning in the task views                |
| `yreview.todoFilters`      | none                        | Named TODO pattern sets for filtering task views                       |
| `yreview.agent`            | none                        | Command line agent for review sessions                                 |
| `yreview.agentCommands`    | none                        | Custom command per agent ID                                            |
| `yreview.autoStartSession` | `true`                      | Start a session when the session panel opens                           |
| `yreview.sessionLocation`  | `panel`                     | Place the session terminal in `panel` or `editor`                      |

## Storage and privacy

Local comments write to `refs/notes/y-review/local`, and Yreview never pushes that ref. Shared comments write to `refs/notes/devtools/discuss` and push to the git remote you choose. After the first share, Yreview asks before adding `refs/notes/devtools/*:refs/notes/devtools/*` to your fetch refspec.

Each record is one JSON line, and resolving appends a second record so history stays intact. Plain `git` reads every note without the extension installed. Yreview sends no telemetry and needs no server or account.

- Source code and issues: [github.com/yeskiy/yreview](https://github.com/yeskiy/yreview)
- License: Apache License 2.0
