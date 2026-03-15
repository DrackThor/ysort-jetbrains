<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# ysort-jetbrains Changelog

## [Unreleased]
### Added
- "Sort with ysort" action in project view context menu and editor context menu
- Actions overlay integration (Ctrl+Shift+A / Cmd+Shift+A)
- Settings page under Tools > ysort for configuring executable and config file paths
- Path placeholder support: `$USER_HOME$` and `$PROJECT_DIR$`
- "Detect ysort from PATH" button in settings
- Automatic Kubernetes manifest detection (applies `-k` flag)
- Multi-file selection support (sorts each file individually)
- Only enabled for `.yml` and `.yaml` files
