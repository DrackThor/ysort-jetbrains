# ysort-jetbrains

![Build](https://github.com/DrackThor/ysort-jetbrains/workflows/Build/badge.svg)
[![Version](https://img.shields.io/jetbrains/plugin/v/MARKETPLACE_ID.svg)](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/MARKETPLACE_ID.svg)](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID)

<!-- Plugin description -->
A JetBrains IDE plugin for [ysort](https://github.com/DrackThor/ysort) — a YAML key sorting tool.

Sort your YAML and Kubernetes manifest files directly from the IDE with a single action. The plugin automatically detects Kubernetes manifests and applies the appropriate sorting flags.

### Prerequisites

**ysort** must be installed separately. Install it using one of these methods:

**Via Go:**

```bash
go install github.com/drackthor/ysort@latest
```

**Using the installer script:**

```bash
curl -fsSL https://raw.githubusercontent.com/drackthor/ysort/main/install.sh | sh
```

**From source:**

```bash
git clone https://github.com/drackthor/ysort.git
cd ysort && go build -o ysort .
```

### Features

- **Sort with ysort** action available from:
    - Right-click context menu on `.yml` / `.yaml` files
    - Actions overlay (Ctrl+Shift+A / Cmd+Shift+A)
- Automatic **Kubernetes manifest detection** — applies `-k` flag when `apiVersion:` and `kind:` are found at the root level
- Supports **multiple file selection** — each file is sorted individually
- Configurable **ysort executable path** and **config file path** with support for [IDE path variables](https://www.jetbrains.com/help/idea/absolute-path-variables.html) (`$PROJECT_DIR$`, `$USER_HOME$`, custom variables)
- **Detect from PATH** button to auto-locate the ysort binary

### Configuration

Go to **Settings/Preferences > Tools > ysort** to configure:

| Setting           | Description                                                                              |
|-------------------|------------------------------------------------------------------------------------------|
| ysort executable  | Path to the ysort binary. Defaults to `ysort` (uses PATH).                               |
| ysort config file | Optional path to a ysort configuration YAML. When set, the `-c` flag is passed to ysort. |

Both fields support [IDE path variables](https://www.jetbrains.com/help/idea/absolute-path-variables.html) such as `$PROJECT_DIR$`, `$USER_HOME$`, and any custom variables defined in **Settings > Path Variables**.
<!-- Plugin description end -->

## Installation

- Using the IDE built-in plugin system:

  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>Marketplace</kbd> > <kbd>Search for "ysort-jetbrains"</kbd> >
  <kbd>Install</kbd>

- Using JetBrains Marketplace:

  Go to [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID) and install it by clicking the <kbd>Install to ...</kbd> button in case your IDE is running.

  You can also download the [latest release](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID/versions) from JetBrains Marketplace and install it manually using
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd>

- Manually:

  Download the [latest release](https://github.com/DrackThor/ysort-jetbrains/releases/latest) and install it manually using
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd>

## Building from source

Requires **JDK 21**. The Gradle wrapper is included, so no separate Gradle installation is needed.

```bash
./gradlew buildPlugin
```

The plugin zip will be at `build/distributions/ysort-jetbrains-<version>.zip`.

To install it: <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd> and select the zip file.

### Using Nix

If you have Nix with flakes enabled:

```bash
nix develop   # or use direnv with the included .envrc
```

This provides JDK 21 and all necessary build tools.

---
Plugin based on the [IntelliJ Platform Plugin Template][template].

[template]: https://github.com/JetBrains/intellij-platform-plugin-template
