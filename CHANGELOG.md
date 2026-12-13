# Changelog

git-cliff writes this file from the commit messages. Do not edit it by hand.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this
project follows [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.2.5] - 2026-12-13

### Changed

- Rewrite the plugin description

### Fixed

- Wait for the ref lock of another program before a note write fails

## [1.2.3] - 2026-12-12

### Fixed

- Copy the review tasks of a file outside the workspace

## [1.2.2] - 2026-11-19

### Changed

- Share one scan result of the project between the tabs
- Show the shared scan result when a tab opens
- Fill the scan result in the background after the index is ready
- Read the preview card again from the note snapshot after a write

### Fixed

- Keep the scan stamp sure after the store cache clears

## [1.2.1] - 2026-11-18

### Changed

- Add a helper that runs store reads at the same time
- Run the diffs of the comment carry at the same time
- Read the stores and the TODO index at the same time
- Read the note ref tips from the git folder
- Patch the note snapshot after a comment write
- Start fewer git processes for a comment write
- Read the preview comment from the note snapshot
- Reload a shown tab at once after a comment write

### Fixed

- Keep the notes of a ref that a write moves during a scan

## [1.2.0] - 2026-11-18

### Added

- Show where open comments overlap
- Mark comment overlaps with an amber color and a count
- Comment on both sides of a diff and in plain folders
- Port the review channel server to TypeScript
- Serve the four review tools on the VS Code bridge
- Map a comment range through a git diff
- Store the commented lines in location.text
- Place the open comments of every commit in the working tree
- Show comments of earlier commits at their mapped lines
- Mark comment rows outdated or file removed
- Comment on the selection of the Markdown preview
- Add the store walk and the record rewrite rules
- Find the store of a file outside the project
- Write only local comments to a folder store
- Find the child stores of a repository
- Move child folder stores into the git notes with new identifiers
- Scan the open files outside the project
- Show open files outside the project in the tool window

### Fixed

- Run the vector test only in the plugin module
- Highlight only the characters of a part-of-line comment
- Show only the kind of the agent command in the report
- Keep the agent command text out of the session record
- Give the model the reason of a refused report
- Pass an id that matches no open comment to the editor
- Link the login keychain into the temporary test home on macOS
- Keep a commit refused only when git says it does not exist
- Read the rows of the newest scan after a refresh
- Run an agent command with its arguments
- Reload the review tab only for real files of a store

## [1.0.2] - 2026-11-13

### Added

- Support IntelliJ IDEA 2026.3

### Changed

- Read all review notes of a ref in two git processes

### Fixed

- Land the release changelog through a pull request
- Guard notes writes and bound every git run
- Quote comment text and split batches under the event limit
- Refuse to open a note path outside its repository
- Merge the Cursor MCP entry into the existing file
- Redact every open project and repository path before the cut
- Stop reading the TODO configuration topic that 2026.3 removed
- Read ran in the note scan
- Cancel an older task scan when a newer reload starts
- Give each TODO item an id that a line move does not change

## [1.0.1] - 2026-09-08

### Changed

- Drop the privacy paragraph from the plugin description

## [1.0.0] - 2026-09-06

### Added

- Add the git-appraise comment model and its json codec
- Read and write git notes through a runner interface
- Add the comment book and the ide git runner
- Resolve the review anchor for each diff side
- Add the editor action, the diff action, the gutter, and the tool window
- Add the review comments setting with a local and a shared value
- Push a shared comment and mark it when the push fails
- Choose the ref of a single comment in the add comment dialog
- Draw one gutter icon per comment range and resolve from it
- Resolve a comment from the tool window and refresh after a write
- Add closed, commits, and find to the comment book
- Expose the review comments as ide mcp tools
- Add the claude code channel server for review comments
- Build the review session command line
- Read the review bridge from the discovery file
- Plan a session that starts without the bridge
- Add the claude review tool window
- Serve the review bridge on the loopback address
- Write the file a session reads to find the bridge
- Run one bridge for the lifetime of a project
- Add the send all comments action to the tool window
- Add the tool window icons, the plugin logo and the intention description
- Replace the comment dialog and the gutter route
- List every review comment and TODO in one task tree
- Turn the review window into an enhanced todo view
- Read markdown in the comment box and bind a shortcut
- Mark the lines a comment covers and show a comment card
- Lay the review panel out like the todo panel and let a comment go
- Switch the channel and the session window off
- Take the launch command from the settings
- Add the changelist scope tab
- Ship the channel server inside the plugin
- Run the channel server on the jvm, in place of node
- Render a comment inside the editor, in place of a floating window
- Open the preview, trim a row, and bind the delete key
- Show a loading state in the task window
- Size the editor card to its text and add Delete
- Open a review session when the window opens
- Add a switch that hides the editor beside a maximized window
- Copy the review tasks as a prompt for any agent
- Add the comment action to the markdown preview menu
- Store review comments for a file outside a git repository
- Read the tasks again after a folder becomes a repository
- Draw the plugin its own icons
- Draw the comment icons in the diff gutter
- Build a diagnostic report a user can paste
- Wire the diagnostic report into the ide
- Let the user decide what the plugin assumed
- Address a review send to one session
- Choose which session a review send reaches
- Run many agent sessions in tabs
- Prepare the plugin to run other command line agents
- Send to a session that reads no event stream
- Choose and run any of nine command line agents
- Name each tab after the agent that runs in it
- Record which agents name their own sessions
- Let the user name a tab
- Keep two sessions of one name apart in the send picker
- Take the tab name from the window title of the agent
- Take the tab name from a running OpenCode session
- Start a session again after a lost port
- Record the characters a comment covers inside a line
- Give every task a short handle for an agent to read
- Put the yeskiy logo on the plugin icon
- Write the changelog from the commit messages

### Changed

- Breaking. Rename the plugin to y-review
- Update the toolbar off the event thread
- Delete a condition that never fires
- Name the session classes after the work, not one agent

### Fixed

- Make the agent comment tool follow the sharing setting
- Reword the status text for a missing bridge file
- Leave every session flag to the launcher
- Report the true state of the review session
- Open the review bridge when the project opens
- Follow the agent process and lay the terminal out at once
- Say that the channel is off, in place of asking the user to wait
- Wrap the comment text and clear the preview card
- Stop the endless rescan of the task window
- Start the preview editor on the first column
- Read the plugin folder without an internal api
- Add a review comment from a split editor
- Read the scope again when a tab reaches the screen
- Write a comment over the markdown preview
- Clear the preview card when its comment is gone
- Run the session terminal on the bundled engine
- Drop a preview answer that arrives out of order
- Give the comment field listener a parent
- Find the executable without a removed platform call
- Send and read the comments of a folder store
- Keep the agent configuration file after the session ends
- Count only the sessions this window started as receivers
- Stop naming one agent in text that serves nine
- Stop an unsigned build from reaching the marketplace
- Leave a review folder that git tracks alone
- Stop a note field from drawing as markup
- Drop control characters from task text on every exit
- Redact the project path in the issue form
- Let an empty token match nothing
- Close the last five security findings
- Clean both spellings of the project path
- Delete the descriptor element that has no effect
- Give each project a discovery file of its own
- Cap the output of one git command
- Register the review server with Codex on Windows
- Open both tool windows while the IDE builds the index
- Keep an unpushed comment safe from an ordinary fetch
- Refuse an append after a read that failed
- Run every plugin action while the IDE builds the index
- Bound the command that the Add button runs
- Drop the queued work of a tab that closed
- Three defects that a running IDE found
- Tell the user when a session ends
- Show the reason that a title bar button carries
- Keep the bridge token out of the IDE log
- Show every TODO item once, in any repository
- Write no phantom remote into the git configuration
- Move folder records only into the repository that holds them
- Report one clear problem when git does not start
- Keep the OpenCode password out of the IDE log
- Stop an agent from waiting with no bound on a finished TODO item
- Write a comment away from the thread that draws
- Read the session list without starting the bridge
- Keep the list of unshared comments safe across threads
- Resolve a comment away from the thread that draws
- Prepare a session away from the thread that draws
- Make the OpenCode send work and name its failure
- Correct five defects the unexercised path sweep found
- Bound and check every record the plugin does not trust
- Name every shared file by the thing that owns it
- Read text and platform rules the way a machine reads them
- Bound what outlives a close and what grows without end
- Stop the release from shipping the notes of an earlier version
- Test the unreleased section for content, not for size
- Stop the page from choosing an agent for the user
- Say what the plugin tested, and leave no dead window
- Keep the prompt off the line the user was typing
- Keep Send and Copy out of the toolbar overflow
- List the sqids library among the redistributed components
- Keep every expression out of the shell of a workflow
- Mark gradlew executable
- Stop two tests from reading the platform they run on

[Unreleased]: https://github.com/yeskiy/yreview/compare/v1.2.5...HEAD
[1.2.5]: https://github.com/yeskiy/yreview/compare/v1.2.3...v1.2.5
[1.2.3]: https://github.com/yeskiy/yreview/compare/v1.2.2...v1.2.3
[1.2.2]: https://github.com/yeskiy/yreview/compare/v1.2.1...v1.2.2
[1.2.1]: https://github.com/yeskiy/yreview/compare/v1.2.0...v1.2.1
[1.2.0]: https://github.com/yeskiy/yreview/compare/v1.0.2...v1.2.0
[1.0.2]: https://github.com/yeskiy/yreview/compare/v1.0.1...v1.0.2
[1.0.1]: https://github.com/yeskiy/yreview/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/yeskiy/yreview/commits/v1.0.0
