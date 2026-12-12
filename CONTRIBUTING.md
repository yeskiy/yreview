# How to contribute

Thank you for reading this. This project takes bug reports, feature requests, and pull
requests through the GitHub issue tracker at
https://github.com/yeskiy/yreview/issues .

Read the [Code of Conduct](CODE_OF_CONDUCT.md) first. It applies to every space of this
project.

Do not report a security weakness in a public issue. The [security policy](SECURITY.md)
holds the private route.

## Before you write code

Open an issue first for anything larger than a small fix. A short agreement about the shape
of the change saves both sides a rewrite. A pull request that arrives with no issue is
still welcome, but it may need more rounds.

## What you need

| Item | Version | Note |
|---|---|---|
| A Java Development Kit | 25 | Gradle resolves the toolchain on its own through the Foojay resolver. A JDK 17 or newer starts the Gradle daemon. |
| Git | Any current version | The plugin runs the `git` program of the machine, and the tests start real repositories. |
| An IDE | Optional | IntelliJ IDEA 2026.2 or newer opens the Gradle project in the folder `jetbrains`. |

You need no Node.js and no local IntelliJ installation. The Gradle build downloads the
IntelliJ IDEA distribution it compiles against, about 1.6 GB on the first run.

## Build

The plugin build lives in the folder `jetbrains`. Run each Gradle command below from that folder.

```bash
./gradlew buildPlugin
```

The archive lands in `jetbrains/build/distributions/y-review-<version>.zip`.

Use `gradlew.bat` in place of `./gradlew` on Windows outside a POSIX shell.

## Test

The project holds two test sets. The plugin tests run against the IntelliJ Platform. The
channel server tests run in a plain JVM.

```bash
./gradlew test :channel-server:test
```

Both sets must pass with zero failures. The JUnit reports land in
`jetbrains/build/test-results/test` and in `jetbrains/channel-server/build/test-results/test`.

Run one class while you work on it.

```bash
./gradlew test --tests "com.yeskiy.yreview.store.NotesSharingTest"
```

## Start a sandbox IDE

```bash
./gradlew runIde
```

The task starts a second IntelliJ IDEA with the plugin installed. That IDE keeps its own
settings under `jetbrains/.intellijPlatform/sandbox`, so it never touches your daily IDE. Open any
git repository in it and try the change by hand.

## Check the plugin before you open a pull request

```bash
./gradlew verifyPluginProjectConfiguration verifyPluginStructure verifyPlugin
```

`verifyPlugin` runs the JetBrains Plugin Verifier against the supported IDE. It fails on a
compatibility problem, on a call to an internal platform method, and on a call to an
override-only method. The JetBrains Marketplace review team runs the same tool, so a red
verifier blocks a release. The run takes about three minutes and needs about 2 GB of free
disk space.

The verifier reports a call to an experimental platform method as a warning and not as a
failure. This plugin makes 22 such calls, mostly to the component inlay API, and the plugin
cannot draw a comment card inside the editor without them.

## The VS Code extension

The extension lives in the folder `vscode`. Run these commands from that folder. They are
the checks of the workflow `build-vscode.yml`.

```bash
npm ci
npm run typecheck
npm run lint
npm run format:check
npm run prose
npm run test:unit
npm run test:integration
```

The integration tests open VS Code windows.

## The tests come first

Write the failing test, then write the code that makes it pass. Every behavior in this
repository arrived that way, and the review asks for it.

- A pure function gets a plain unit test.
- Anything that touches git gets a test that starts a real repository in a temporary
  folder. See `jetbrains/src/test/kotlin/com/yeskiy/yreview/store/NotesSharingTest.kt`.
- A test must name no real person, no real machine, and no real path. Use
  `reviewer@example.com` and a path such as `E:/work/demo-repo`.

## Code style

The project carries no linter configuration. Match the code that is already there.

| Rule           | Value                                                                              |
|----------------|------------------------------------------------------------------------------------|
| Language       | Kotlin, with the Kotlin coding conventions                                         |
| Indent         | Four spaces                                                                        |
| Line width     | 120 characters. A few lines pass it, and none passes 140.                          |
| Trailing comma | Yes, in a multi-line argument list                                                 |
| Visibility     | The smallest one that works. A value is public only when another package reads it. |
| Files          | One idea per file. A file that holds two unrelated classes gets split.             |

Write a KDoc block over a class and over any function whose reason is not plain from its
name. Say why the code does what it does, not what the next line does. Do not write a
comment that explains an edit, for example "changed X because Y". That reasoning belongs in
the commit message.

## Prose style

Every word a person reads follows Simplified Technical English, the standard ASD-STE100.
This covers code comments, string literals, documentation, commit messages, and pull
request text. It does not cover code, identifiers, command syntax, or file paths.

| Rule        | Do                                                                    | Do not                                                                             |
|-------------|-----------------------------------------------------------------------|------------------------------------------------------------------------------------|
| Voice       | Active. "The plugin writes the file."                                 | Passive with a known actor. "The file is written."                                 |
| Tense       | Simple. "The task starts the server."                                 | "The task will have started the server."                                           |
| Sentence    | One instruction per sentence, 20 words at most                        | Two instructions joined by "and"                                                   |
| Words       | The short common word: use, help, make sure, before, about, get, show | utilize, facilitate, ensure, prior to, regarding, obtain, demonstrate              |
| Names       | One name for one thing, kept to the end                               | Two names for the same thing                                                       |
| Punctuation | A period. A comma.                                                    | A semicolon. An em dash. A curly quote.                                            |
| Forms       | The full form, "do not" and "it is"                                   | Any short form that drops a letter                                                 |
| Adjectives  | A measured fact                                                       | A marketing word, for example the ones that mean smooth, strong, or without effort |

Write no marketing sentence, and open no paragraph the way a chat reply opens. Text that a
reader cannot decode gets a definition or a plainer word.

## Commit messages

The project follows [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).

```
<type>: <description>

<body>
```

| Type       | Use it for                                            |
|------------|-------------------------------------------------------|
| `feat`     | A new behavior a user can see                         |
| `fix`      | A defect that a user can hit                          |
| `docs`     | Documentation only                                    |
| `test`     | A test only                                           |
| `refactor` | A change that keeps every behavior                    |
| `chore`    | Build files, dependencies, repository files           |
| `ci`       | The GitHub workflows                                  |
| `merge`    | A merge of a feature branch back into the main branch |

Add `!` after the type for a breaking change, for example `refactor!:`. A breaking change
is one that drops a setting, a stored value, or a field of the note format.

Rules for the description line.

1. Write it in the imperative, and start it with a lower case letter.
2. Keep it under 72 characters.
3. Write no period at the end.
4. Say what the commit does, not what file it touches.

Rules for the body.

1. Wrap it at 72 characters.
2. Start with the reason. Say what was wrong before this commit.
3. List the parts of the change as a bullet list, when there is more than one.
4. Write no attribution line of any kind, and name no tool that helped you write the code.

An example from the history of this repository.

```
feat: add a switch that hides the editor beside a maximized window

A maximized tool window always left a strip of editor, because the IDE
holds a minimum size for the splitter that the editor shares with every
tool window.

- add an application level switch, off by default
- write the registry key only for the step that moves the switch
- write the earlier size again after the user clears the box
```

## Pull requests

1. Fork the repository and branch from `main`.
2. Name the branch after the work, for example `fix/gutter-icon-on-empty-file`.
3. Keep one purpose per pull request.
4. Run `./gradlew test :channel-server:test verifyPlugin` in `jetbrains` before you open it.
5. Fill the pull request template.
6. Do not edit `CHANGELOG.md` or `vscode/CHANGELOG.md`. The release writes them from the
   commit messages.

The GitHub workflow builds, tests, and verifies every pull request. A red run blocks the
merge.

## Versions

The repository holds two products: the IntelliJ plugin and the VS Code extension. Each one
has a version of the form `major.minor.patch`.

| Part | Rule |
|---|---|
| Major and minor | The same in both products. Two versions with the same major and minor read and write the same notes and use the same bridge protocol. |
| Patch | Each product counts its own patches. A fix in one product does not change the version of the other. |

| Change | Release |
|---|---|
| A fix or a feature that the other product does not have to read, also a route that only one bridge serves | A patch release of the product that changed |
| A change to the notes or the bridge protocol that the other product must read | The minor goes up, and both products release `x.y.0` together |
| A change that an older version cannot read | The major goes up, and both products release `x.0.0` together |

| Product | Tag | Version file |
|---|---|---|
| IntelliJ plugin | `v1.2.3` | `pluginVersion` in `jetbrains/gradle.properties` |
| VS Code extension | `vscode/v1.2.3` | `version` in `vscode/package.json` |

Each release workflow stops when the major and minor of its tag differ from those of the
other product in the same commit.

## For maintainers: the remote check of the VS Code extension

The workflow `compat.yml` runs each check below in each setup of the VS Code extension. The
maintainer runs checks 4 and 5 and the Codespaces column by hand. Each cell records the result.
In CI, Remote-SSH connects to an SSH server on the same runner. Check 10 also records which
command holds the Yreview log:
Developer: Export Logs or Developer: Open Logs Folder.

| Check                                         | Local Windows   | Remote-SSH      | WSL             | Dev Containers  | Codespaces      | Cursor          | Windsurf        | VSCodium        |
| --------------------------------------------- | --------------- | --------------- | --------------- | --------------- | --------------- | --------------- | --------------- | --------------- |
| 1. Show Log shows the start and the host | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | not checked yet | not automated: a new profile shows a sign-in screen over the window, and CI has no account | passed (CI, 2026-11-16, Devin 3.12.59, Linux and Windows) | passed (CI, 2026-11-16, VSCodium 1.143.17232, Linux and Windows) |
| 2. A shared comment reaches a second clone | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | not checked yet | passed (CI, 2026-11-16, Cursor 3.30.14, Linux and Windows) | passed (CI, 2026-11-16, Devin 3.12.59, Linux and Windows) | passed (CI, 2026-11-16, VSCodium 1.143.17232, Linux and Windows) |
| 3. A resolved comment stays resolved | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | not checked yet | passed (CI, 2026-11-16, Cursor 3.30.14, Linux and Windows) | passed (CI, 2026-11-16, Devin 3.12.59, Linux and Windows) | passed (CI, 2026-11-16, VSCodium 1.143.17232, Linux and Windows) |
| 4. A sent task reaches Claude Code | not checked yet | not checked yet | not checked yet | not checked yet | not checked yet | not checked yet | not checked yet | not checked yet |
| 5. The agent resolves the task | not checked yet | not checked yet | not checked yet | not checked yet | not checked yet | not checked yet | not checked yet | not checked yet |
| 6. The context menu of the Markdown preview | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | not checked yet | not automated: a new profile shows a sign-in screen over the window, and CI has no account | passed (CI, 2026-11-16, Devin 3.12.59, Linux and Windows) | passed (CI, 2026-11-16, VSCodium 1.143.17232, Linux and Windows) |
| 7. The Add button of the Markdown preview | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | not checked yet | not automated: a new profile shows a sign-in screen over the window, and CI has no account | passed (CI, 2026-11-16, Devin 3.12.59, Linux and Windows) | passed (CI, 2026-11-16, VSCodium 1.143.17232, Linux and Windows) |
| 8. The diagnostic report holds no remote path | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | not checked yet | passed (CI, 2026-11-16, Cursor 3.30.14, Linux and Windows) | passed (CI, 2026-11-16, Devin 3.12.59, Linux and Windows) | passed (CI, 2026-11-16, VSCodium 1.143.17232, Linux and Windows) |
| 9. The Report button opens the issue form | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | not checked yet | not automated: a new profile shows a sign-in screen over the window, and CI has no account | passed (CI, 2026-11-16, Devin 3.12.59, Linux and Windows) | passed (CI, 2026-11-16, VSCodium 1.143.17232, Linux and Windows) |
| 10. The log export holds the Yreview log | passed (CI, 2026-11-16, VS Code 1.146.0, Export Logs) | passed (CI, 2026-11-16, VS Code 1.146.0, Export Logs) | passed (CI, 2026-11-16, VS Code 1.146.0, Export Logs) | passed (CI, 2026-11-16, VS Code 1.146.0, Export Logs) | not checked yet | not automated: Export Logs of Cursor 1.128.0 takes no target, it asks for a pick and a file | passed (CI, 2026-11-16, Devin 3.12.59, Linux and Windows, Export Logs) | passed (CI, 2026-11-16, VSCodium 1.143.17232, Linux and Windows, Export Logs) |
| 11. The bridge file goes when the window goes | passed (CI, 2026-11-16, VS Code 1.146.0) | failed: in 4 of the first 12 CI runs the remote extension host runs on after the window closes, and the file stays | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | not checked yet | passed (CI, 2026-11-16, Cursor 3.30.14, Linux and Windows) | passed (CI, 2026-11-16, Devin 3.12.59, Linux and Windows) | passed (CI, 2026-11-16, VSCodium 1.143.17232, Linux and Windows) |
| 12. The review preview opens and renders | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | not checked yet | passed (CI, 2026-11-16, Cursor 3.30.14, Linux and Windows) | passed (CI, 2026-11-16, Devin 3.12.59, Linux and Windows) | passed (CI, 2026-11-16, VSCodium 1.143.17232, Linux and Windows) |
| 13. The key in the review preview saves lines | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | passed (CI, 2026-11-16, VS Code 1.146.0) | not checked yet | passed (CI, 2026-11-16, Cursor 3.30.14, Linux and Windows) | passed (CI, 2026-11-16, Devin 3.12.59, Linux and Windows) | passed (CI, 2026-11-16, VSCodium 1.143.17232, Linux and Windows) |
| 14. A comment on a loose file in an empty window | passed (CI, 2026-11-18, VS Code 1.146.0) | passed (CI, 2026-11-18, VS Code 1.146.0) | passed (CI, 2026-11-18, VS Code 1.146.0) | passed (CI, 2026-11-18, VS Code 1.146.0) | not checked yet | passed (CI, 2026-11-18, Cursor 3.30.14, Linux and Windows) | passed (CI, 2026-11-18, Devin 3.14.30819, Linux and Windows) | passed (CI, 2026-11-18, VSCodium 1.143.17232, Linux and Windows) |

To run the checks again, start the workflow "Check the VS Code extension in each setup" (`.github/workflows/compat.yml`) from the Actions tab, or push a branch `ci/<name>`. Its job summary and the artifact `compat-table` hold the new table.

## The license of your contribution

This project uses the Apache License 2.0. When you open a pull request, you agree that your
contribution goes out under that license. See [LICENSE](LICENSE).
