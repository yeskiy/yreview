# Yreview for IntelliJ IDEA

This folder holds the IntelliJ IDEA plugin (`com.yeskiy.yreview`, builds 262 to 263.*) and its `:channel-server` module. The plugin compiles against IntelliJ IDEA Ultimate 2026.2.1 and bundles the channel server jar inside its `channel` folder.

Product features, install links, and agent setup: [root README](../README.md)

## Requirements

- JDK 25 toolchain (Gradle resolves it through Foojay, and JDK 17 or newer starts the daemon)
- Git on PATH (tests start real git repositories)
- No Node.js or local IntelliJ installation required

## Build and test

Run every Gradle command from the `jetbrains` folder. Use `gradlew.bat` instead of `./gradlew` on Windows outside a POSIX shell.

```bash
# Build the plugin archive at build/distributions/y-review-<version>.zip
./gradlew buildPlugin

# Run plugin tests and channel server tests
./gradlew test :channel-server:test

# Launch a sandbox IntelliJ IDEA under .intellijPlatform/sandbox
./gradlew runIde

# Run configuration, structure, and Plugin Verifier checks (IntelliJ IDEA 2026.2.2 and 2026.3)
./gradlew verifyPluginProjectConfiguration verifyPluginStructure verifyPlugin
```

Test conventions and release rules: [CONTRIBUTING.md](../CONTRIBUTING.md)
