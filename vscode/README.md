# Yreview

Comment on any line, diff, or Markdown preview in git notes, then send or copy tasks to your AI coding agent

Review code like a pull request right inside VS Code, with no server and no account. Yreview stores every comment as a git note in the git-appraise format inside your repository. Your comments stay local by default and push to your remote only when you share them. The same notes work with the [Yreview plugin for IntelliJ IDEA](https://plugins.jetbrains.com/plugin/34134-yreview) on matching major and minor versions, so your team can mix editors.

![Select lines, press Ctrl+Alt+G, write a comment, and save it](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/comment.gif)

## How it works

1. **Comment where you read** - Leave Markdown comments on any line, range, diff side, or Markdown preview selection
2. **Hand tasks to your agent** - Send tasks live to Claude Code or OpenCode, or copy a ready prompt for any other agent
3. **Watch comments close on finish** - When the agent calls `review_resolve` or writes to `done.txt`, Yreview marks each comment resolved

![The task views opening a task and handing tasks to the agent](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/tasks.gif)

## Write a comment

Capture review feedback on exact lines without leaving the file

1. Select one or more lines in an editor
2. Press `Ctrl+Alt+G` (`Cmd+Alt+G` on macOS), or pick Add Review Comment from the context menu
3. Write your comment in Markdown
4. Click Save Local, click Save Shared, or press `Ctrl+Enter` (`Cmd+Enter` on macOS)

Press Escape or click Discard to close an open comment box. Set `yreview.intellijKey` to bind `Ctrl+Shift+G` as well.

![A comment on two lines](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/thread.png)

Comment directly on either side of a diff. A comment on the left side goes to that revision's note, and a comment on the working tree side goes to HEAD.

![A comment on one side of a diff](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/diff.png)

Keep your comments useful while the branch moves. Earlier-commit comments follow their lines, flag changed code as outdated with the original text, and label deleted files as "file removed". Text under two or more open comments turns amber with a count, or shows an outline in high contrast themes. Adjust highlight colors in `workbench.colorCustomizations`.

Files outside any git repository still take local comments in the nearest `.y-review` folder. Folder stores do not have a remote, so Yreview keeps them local and hides Save Shared there. Once a git repository with a commit covers that folder, Yreview moves those records into git notes.

## The review preview

Review Markdown docs in rendered view while saving comments straight to their source lines. Run `Yreview: Open Review Preview to the Side` to render Markdown with built-in preview styles and extension preview scripts. Select text and press `Ctrl+Alt+G` to comment on its source lines. The preview marks each commented block with a count.

![A comment in the review preview of a Markdown file](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/preview.gif)

![The review preview with a marked block and its comments](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/preview.png)

The built-in Markdown preview also marks commented blocks and puts Add Review Comment in its context menu. The rich Markdown editor in VS Code 1.146 and later takes comments too.

## The task views

Track every open review comment and TODO item in one activity bar container

| View          | Content                                                          |
| ------------- | ---------------------------------------------------------------- |
| Project       | Open comments and TODO items across the workspace                |
| Current File  | Open comments and TODO items for the current file or its preview |
| Local Changes | Open comments and TODO items in files that `git status` names    |

Each view gives you glob filtering, grouping, resolved toggles, Previous and Next Task, Check All, Clear Checks, Resolve, and Delete. Run `Yreview: Send Review Tasks to the Agent` or `Yreview: Copy Review Tasks` to hand tasks to an agent.

![The three task views in the activity bar](https://raw.githubusercontent.com/yeskiy/yreview/main/docs/images/vscode/task-views.png)

Yreview finds TODO items with `git grep` and your `yreview.todoPatterns` setting. Open tabs outside the workspace appear in a branch without check boxes. Copy includes those outside tasks with absolute paths, while Send skips them.

## Agents and review tools

Turn review comments into finished code without writing prompts by hand. Send goes straight into a running Claude Code or OpenCode session. Every other agent gets a ready prompt through Copy, plus `AGENT.md` and `tasks.json` in `<git dir>/y-review/<window>/`. Your agent runs in a VS Code terminal in the panel or editor.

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

Give your agent direct access to review notes through the channel server. It exposes `review_resolve` alongside four review tools: `review_list_comments`, `review_resolve_comment`, `review_add_comment`, and `review_open_comment`. An agent can leave findings for you with `review_add_comment`, or open a file line or diff with `review_open_comment`.

VS Code chat gets the four review tools as language model tools, and Cursor gets them as a registered MCP server. The bridge listens only on `127.0.0.1` on an OS-chosen port with a secret token that is new for each run. If you do not want a local server, switch `yreview.channel` off. Send then writes the handoff files and copies the prompt.

## Requirements

| Item      | Requirement                                                                              |
| --------- | ---------------------------------------------------------------------------------------- |
| VS Code   | 1.101 or later                                                                           |
| Git       | 2.24 or later                                                                            |
| Workspace | Trusted workspace. Virtual workspaces are not supported                                  |
| Folder    | Git repository or local folder outside git, excluding files directly in your home folder |

Install from the [VS Code Marketplace](https://marketplace.visualstudio.com/items?itemName=yeskiy.yreview) or [Open VSX](https://open-vsx.org/extension/yeskiy/yreview). In a remote window, Yreview runs on the workspace host alongside git, the bridge, the agent terminal, and `~/.y-review/`. The [compatibility table](https://github.com/yeskiy/yreview/blob/main/CONTRIBUTING.md#for-maintainers-the-remote-check-of-the-vs-code-extension) lists the setups that CI checks: VS Code on Windows, Remote-SSH, WSL, Dev Containers, Windsurf, VSCodium, and Cursor.

## Settings

Run `Yreview: Open Settings` to adjust every option, or `Yreview: Choose Agent` to see which installed agents support Send

| Setting                    | Default                     | Effect                                                           |
| -------------------------- | --------------------------- | ---------------------------------------------------------------- |
| `yreview.newComments`      | `local`                     | Save button shown first in the comment box (`local` or `shared`) |
| `yreview.remote`           | `origin`                    | Git remote that receives shared comments                         |
| `yreview.writeRefspec`     | `true`                      | Ask after your first share before adding the notes fetch refspec |
| `yreview.editorMarks`      | `true`                      | Show open comments in the editor and color the lines they cover  |
| `yreview.channel`          | `true`                      | Run the loopback bridge for live Send and review tools           |
| `yreview.intellijKey`      | `false`                     | Also bind `Ctrl+Shift+G` to Add Review Comment                   |
| `yreview.todoPatterns`     | `\btodo\b.*`, `\bfixme\b.*` | Patterns for `git grep` TODO scanning in the task views          |
| `yreview.todoFilters`      | none                        | Named TODO pattern sets for filtering task views                 |
| `yreview.agent`            | none                        | Command line agent for review sessions                           |
| `yreview.agentCommands`    | none                        | Custom command per agent ID                                      |
| `yreview.autoStartSession` | `true`                      | Start a session when the session panel opens                     |
| `yreview.sessionLocation`  | `panel`                     | Place the session terminal in `panel` or `editor`                |

## Storage and privacy

Your review notes stay on your machine until you share them. Yreview does not need a server or an account, and it sends no telemetry. Local comments live in `refs/notes/y-review/local`, and Yreview never pushes that ref. Shared comments live in `refs/notes/devtools/discuss` and push only to the git remote you pick. After your first share, Yreview asks before adding `refs/notes/devtools/*:refs/notes/devtools/*` to your fetch refspec.

You keep full access to your notes in plain git. Each record is one JSON line, and resolving appends a second record so history stays intact. Plain `git` reads every note without the extension installed.

- Source code and issues: [github.com/yeskiy/yreview](https://github.com/yeskiy/yreview)
- License: Apache License 2.0
