# APCodingLogger

[![PR Verify](https://github.com/AmOL-PiNGALE/apcoding-logger/actions/workflows/pr_verify.yml/badge.svg)](https://github.com/AmOL-PiNGALE/apcoding-logger/actions/workflows/pr_verify.yml)
[![Release](https://github.com/AmOL-PiNGALE/apcoding-logger/actions/workflows/release.yml/badge.svg)](https://github.com/AmOL-PiNGALE/apcoding-logger/actions/workflows/release.yml)
[![Latest Release](https://img.shields.io/github/v/release/AmOL-PiNGALE/apcoding-logger)](https://github.com/AmOL-PiNGALE/apcoding-logger/releases/tag/v0.1.0)
[![Android Min SDK](https://img.shields.io/badge/minSdk-29-3DDC84?logo=android&logoColor=white)](https://developer.android.com/tools/releases/platforms#10)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.10-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)

A lightweight, thread-safe Android logging library built on [Timber](https://github.com/JakeWharton/timber). Provides debug-gated Logcat output, asynchronous sandboxed **TXT** and standalone interactive **HTML** file logging, automatic rotation/retention, built-in PII redaction, and `FileProvider` sharing/ZIP export.

---

## Features

- **Timber-Backed & DI-Friendly**: Exposes both `APCodingLogger` and the [`Logger`](logger/src/main/java/com/apcoding/logger/api/Logger.kt) interface for clean dependency injection and testing.
- **Debug-Safe Logcat**: `LogcatTree` checks `ApplicationInfo.FLAG_DEBUGGABLE` and suppresses Logcat output in release builds.
- **Non-Blocking Disk Writes**: Serializes file writes on a single-thread daemon executor (`APCodingLogger-FileWriter`) so main and IPC/BLE threads never block on I/O.
- **Dual Formats (`TXT` & `HTML`)**: Compact timestamped `.txt` logs or self-contained offline `.html` reports appended in $O(1)$ time via `RandomAccessFile` footer seeking.
- **Rotation & Retention**: Daily files (`Prefix_dd_MMM_yyyy[_N].ext`) rotate at `maxFileSizeBytes` and purge oldest files past `maxFolderSizeBytes`.
- **Built-In Redaction & Sharing**: Scrubs tokens, credentials, emails, cards, and SSNs by default; bundles `APCodingLoggerFileProvider` for browser viewing, sharing, and `.zip` export.

---

## Installation

**Requirements:** Android `minSdk 29` (Android 10+), `compileSdk 37`, Java `11`.

### Option 1: GitHub Release AAR (Recommended)

1. Download **`apcoding-logger-0.1.0.aar`** from the [v0.1.0 GitHub Release](https://github.com/AmOL-PiNGALE/apcoding-logger/releases/tag/v0.1.0) into `app/libs/`.
2. Add the `.aar` and its required runtime dependencies to your module's `build.gradle.kts`:

```kotlin
dependencies {
    implementation(files("libs/apcoding-logger-0.1.0.aar"))

    // Required transitive dependencies (not bundled inside raw .aar files)
    implementation("com.jakewharton.timber:timber:5.0.1")
    implementation("androidx.core:core-ktx:1.19.1")
}
```

> Raw `.aar` files do not carry Maven POM metadata, so `timber` and `androidx.core:core-ktx` must be declared explicitly. `APCodingLoggerFileProvider` and consumer ProGuard rules merge automatically.

### Option 2: Local Maven (`mavenLocal()`)

```bash
./gradlew :logger:publishReleasePublicationToMavenLocal
```

Enable `mavenLocal()` in `settings.gradle.kts` and depend on `com.apcoding:logger`.

---

## Quick Start

Initialize once in `Application.onCreate()`:

```kotlin
import android.app.Application
import com.apcoding.logger.api.APCodingLogger
import com.apcoding.logger.api.LogFileConfig
import com.apcoding.logger.api.LogFormat
import com.apcoding.logger.api.LogLevel
import com.apcoding.logger.api.LoggerConfig

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        APCodingLogger.initialize(
            context = this,
            config = LoggerConfig(
                isEnabled = true,
                consoleMinLogLevel = LogLevel.DEBUG,
                isFileLoggingEnabled = true,
                fileMinLogLevel = LogLevel.INFO,
                fileConfig = LogFileConfig(
                    fileNamePrefix = "MyApp",
                    format = LogFormat.HTML
                )
            )
        )
    }
}
```

Log via `APCodingLogger` directly or inject [`Logger`](logger/src/main/java/com/apcoding/logger/api/Logger.kt):

```kotlin
class BleSessionManager(private val logger: Logger = APCodingLogger) {
    fun onConnected(name: String) = logger.i("BLE", "Connected to $name")
    fun onWriteFailed(error: Throwable) = logger.e("BLE", throwable = error, message = "GATT write failed")
    fun onHeartbeat() = logger.v("GATT heartbeat acknowledged") // Uses caller tag in Logcat, "Global" in files
}
```

---

## Configuration & Redaction

Runtime settings live in [`LoggerConfig`](logger/src/main/java/com/apcoding/logger/api/LoggerConfig.kt) and [`LogFileConfig`](logger/src/main/java/com/apcoding/logger/api/LoggerConfig.kt#L34-L40) and can be updated live with `APCodingLogger.updateConfig(config)`.

### `LoggerConfig`

| Property | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `isEnabled` | `Boolean` | `true` | Master switch for console and file logging. |
| `consoleMinLogLevel` | `LogLevel` | `LogLevel.DEBUG` | Minimum priority sent to Logcat (debug builds only). |
| `isFileLoggingEnabled` | `Boolean` | `false` | Enables asynchronous sandboxed file logging. |
| `fileMinLogLevel` | `LogLevel` | `LogLevel.DEBUG` | Minimum priority written to disk. |
| `fileConfig` | `LogFileConfig` | `LogFileConfig()` | Directory, prefix, rotation/folder caps, and format. |
| `redactor` | `LogRedactor?` | `DefaultLogRedactor()` | Applied before output; pass `null` to disable. |

### `LogFileConfig`

| Property | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `directoryName` | `String` | `"apcoding_logs"` | Subdirectory under `context.filesDir`. |
| `fileNamePrefix` | `String` | `"APCodingLogger"` | Filename prefix (`<Prefix>_dd_MMM_yyyy[_N].<ext>`). |
| `maxFileSizeBytes` | `Long` | `5 MB` (`5,242,880`) | Per-file rotation threshold (`_1`, `_2`, ...). |
| `maxFolderSizeBytes` | `Long` | `20 MB` (`20,971,520`) | Folder cap; oldest inactive files are purged first. |
| `format` | `LogFormat` | `LogFormat.TXT` | `LogFormat.TXT` (`.txt`) or `LogFormat.HTML` (`.html`). |

[`DefaultLogRedactor`](logger/src/main/java/com/apcoding/logger/security/DefaultLogRedactor.kt) scrubs `Bearer`/`Basic` headers, `password`/`secret`/`api_key`/`*_token` fields, SSNs, credit cards, and emails with `[REDACTED]`. Add domain-specific patterns or implement [`LogRedactor`](logger/src/main/java/com/apcoding/logger/security/LogRedactor.kt):

```kotlin
val redactor = DefaultLogRedactor(
    customPatterns = listOf(Pattern.compile("\\bPIN=\\d{4,6}\\b"))
)
APCodingLogger.updateConfig(LoggerConfig(isFileLoggingEnabled = true, redactor = redactor))
```

---

## Lifecycle & File Management APIs

`Logger` provides tagged and untagged `v`, `d`, `i`, `w`, `e(throwable, message)`, and `wtf` methods across `LogLevel` (`VERBOSE` → `ASSERT`). [`APCodingLogger`](logger/src/main/java/com/apcoding/logger/api/APCodingLogger.kt) adds lifecycle and file operations:

| Method | Description |
| :--- | :--- |
| `initialize(context, config)` / `updateConfig(config)` | Initialize or dynamically reconfigure trees and file settings. |
| `flush()` / `shutdown()` | Wait for queued writes (up to 5 s) or uproot managed Timber trees. |
| `getLogFiles(context)` / `getLogDirectorySize(context)` | Flush pending writes and list `.txt`/`.html` files (newest-first) or total bytes. |
| `openLogFile(context, file)` | Open an `.html` report or log in an external viewer via `FileProvider`. |
| `shareLogFile(context, file)` / `shareAllLogFiles(context)` | Share single or multiple log files through Android's share sheet. |
| `exportLogsAsZip(context, launchShareSheet = true)` | Zip all logs into `cacheDir/apcoding_exports/` and optionally share. |
| `deleteLogFile(file)` / `clearAllLogFiles(context)` | Safely reset any active writer handle before deleting files. |

---

## Standalone HTML Reports

With `LogFormat.HTML`, APCodingLogger writes offline, zero-CDN `.html` reports featuring a Light/Dark theme toggle (`localStorage`), level filter pills (`All`, `V`, `D`, `I`, `W`, `E`, `WTF`), instant text search, a 5-column layout (`Level | Time | Tag | Thread | Message`), and collapsible multi-line entries and stack traces.

| Light Theme | Dark Theme |
| :---: | :---: |
| ![HTML Report - Light Theme](docs/images/html-report-light.png) | ![HTML Report - Dark Theme](docs/images/html-report-dark.png) |

---

## Architecture Overview

```mermaid
flowchart TD
    Caller["App / Library Code"] -->|"v / d / i / w / e / wtf"| Facade["APCodingLogger (implements Logger)"]
    Facade -->|"Timber.tag(...)"| Timber["Timber"]
    Initializer["LoggerInitializer"] -->|"plants / uproots"| Timber

    Timber --> LogcatTree["LogcatTree<br/>(Debuggable builds only)"]
    Timber --> FileTree["FileLoggingTree"]

    LogcatTree --> Redactor["LogRedactor<br/>(DefaultLogRedactor)"]
    FileTree --> Redactor

    Redactor -->|"LogFormat.TXT"| TxtFmt["LogFormatters"]
    Redactor -->|"LogFormat.HTML"| HtmlFmt["HtmlLogFormatter + HtmlReportTemplate"]

    TxtFmt --> Writer["LogFileWriter<br/>(Single-thread executor: APCodingLogger-FileWriter)"]
    HtmlFmt -->|"O(1) RandomAccessFile footer rewind"| Writer

    Writer -->|"Prefix_dd_MMM_yyyy[_N].ext<br/>Rotate & purge"| Storage[("context.filesDir/{directoryName}")]

    Storage --> Manager["LogFileManager<br/>(List, size, delete, ZIP export)"]
    Manager --> Sharing["LogSharing + APCodingLoggerFileProvider<br/>(${applicationId}.apcodinglogger.fileprovider)"]
```

- **`:logger`** — Public API (`com.apcoding.logger.api`), redaction (`com.apcoding.logger.security`), and internal formatting/persistence/sharing (`com.apcoding.logger.internal`).
- **`:app`** — Jetpack Compose Material 3 sample application.

---

## Sample Application

The `:app` module includes a live testing dashboard (status card, pause/resume menu, 6-level triggers, live terminal console, runtime file logging toggle & `TXT`/`HTML` format switcher) and a file manager (refresh/sort, inline `.txt` viewer, external `.html` launch, share, ZIP export, and clear all).

| Dashboard & Test Logging | Log File Manager | Inline TXT Viewer |
| :---: | :---: | :---: |
| <img src="docs/images/sample-app-dashboard.png" alt="Sample App Dashboard" width="220" /> | <img src="docs/images/sample-app-log-files.png" alt="Sample App Log File Manager" width="220" /> | <img src="docs/images/sample-app-txt-viewer.png" alt="Sample App Inline TXT Viewer" width="220" /> |

---

## Verification & CI

Run formatting (Spotless), static analysis (Detekt), unit tests, and release/sample builds locally:

```bash
./gradlew spotlessCheck detekt detektDebug detektRelease detektDebugUnitTest :logger:testDebugUnitTest :app:testDebugUnitTest :logger:assembleRelease :app:assembleDebug
```

GitHub Actions automates checks via [PR Verify](.github/workflows/pr_verify.yml) and semantic versioning / `.aar` publishing via [Release](.github/workflows/release.yml) ([`release.config.mjs`](release.config.mjs)).

---

## Copyright

```text
Copyright (c) 2026 APCoding (AmOL-PiNGALE)
All rights reserved.
```
