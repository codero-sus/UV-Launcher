# ⚡ UV-Launcher

**The Next-Gen Minecraft Launcher. Free, open, and built in Java.**

UV-Launcher is a cross-platform (Windows / macOS / Linux) Minecraft launcher that
aims to beat TLauncher, TL Legacy, Prism Launcher and ATLauncher: a modern,
beautiful, fast desktop interface with a **⚡ I'm a Power User** toggle that
reveals deep advanced features when you need them. It's local-first: no backend
server, all data stored under your OS app-data directory.

The entire interface is **pure Java Swing** — no web pages, no HTML, no CSS.
Like TLauncher and TL Legacy (which are themselves Swing/AWT apps), the UI is a
native desktop window with a **top-bar navigation** and **modern
`Graphics2D`-drawn icons**. The launcher has **zero external dependencies** — it
compiles with a plain `javac` and ships anywhere a JDK exists.

## ✨ Features

### For everyone
- **⚡ Power-User toggle** in the top bar — OFF = clean simple UI, ON = deep
  advanced controls. The preference persists across sessions.
- **Top-bar navigation** — Home, Instances, Install, Accounts, Downloads, Logs,
  Settings (plus Mods, Worlds, Servers when Power-User is on).
- **Modern icons** — every icon is drawn in pure Java with `Graphics2D` (no
  SVG, no image files), crisp and themeable.
- **Version install wizard** — Mojang manifest (releases + snapshots + betas/alphas),
  loaders Fabric, Forge, Quilt, NeoForge, OptiFine, and combos.
- **Download engine** — parallel, resumable (HTTP Range), SHA-1 verified, with
  mirror fallbacks and a live progress UI.
- **Auto Java detection** — finds installed JVMs per OS, maps each Minecraft
  version to the right Java major, and lets you override the Java path.
- **Launch pipeline** — correct classpath / args / libs / natives per OS, with
  game-log streaming.
- **Instance management** — create / delete / duplicate / rename, custom icons,
  per-instance notes, *Open folder* and *Repair instance*.
- **Accounts** — multi-account vault with offline (free), Ely.by, and Microsoft.
- **Skins** — upload/change for offline & Ely.by accounts.
- **Home/news**, screenshots viewer, drag-and-drop mods folder shortcut.

### Power User mode
- JVM args, memory slider, env vars, custom game args, full Java path override.
- Per-instance overrides of everything above.
- Mod manager — search & one-click install from **Modrinth** and **CurseForge**,
  dependency resolution, update checker, enable/disable.
- Resource packs & shader packs (Iris/OptiFine) managers.
- Worlds manager with backups/snapshots.
- Server list manager + "join server on launch".
- Full log console with colored levels, search, and a **crash-report analyzer**
  that suggests fixes.
- Instance export/import (.zip with manifest) and config viewer/editor.
- Version manifests toggle to show experimental/old snapshots.

## 🏗 Architecture

```
UV-Launcher
├── build.sh / run.sh          # javac build + run (no Maven/Gradle needed)
├── src/main/java/io/uvlauncher/
│   ├── Main.java              # entry point — boots the Swing UI + HTTP API
│   ├── ui/                    # pure-Java Swing desktop UI (no web/HTML/CSS)
│   │   ├── MainWindow.java    # window + top-bar navigation + CardLayout views
│   │   ├── DarkTheme.java     # modern dark Swing theme (UIManager overrides)
│   │   ├── Icons.java         # Graphics2D-drawn modern icons (no SVG)
│   │   ├── PowerToggle.java   # the ⚡ Power-User switch (custom-painted)
│   │   ├── Ui.java            # shared component builders (cards, buttons, …)
│   │   ├── BaseView.java / View.java / UiHost.java   # view contract
│   │   └── *View.java         # Home, Instances, Versions, Accounts, Mods,
│   │                          #   Downloads, Logs, Settings, Worlds, Servers
│   ├── server/HttpApi.java    # JSON API for the engine (no static web UI)
│   ├── core/                  # preferences, instances, accounts, auth, logs, settings
│   ├── version/               # Mojang manifest + loader registry
│   ├── download/              # parallel, resumable, sha1-verified download engine
│   ├── java/                  # installed-JVM detection + MC→Java mapping
│   ├── launch/                # launch pipeline (classpath/args/natives) + log streaming
│   ├── mod/                   # Modrinth/CurseForge mod manager
│   ├── json/Json.java         # dependency-free JSON parser/serializer
│   └── util/                  # paths, IO, hashes, offline UUID, logging, HTTP
└── (no web/, no HTML, no CSS, no JS)
```

The launcher is **dependency-free**: it uses only the JDK. The UI is Swing with
a custom dark theme (via `UIManager` overrides) and icons drawn with
`Graphics2D`. A small JSON API server is also included for programmatic/remote
access to the engine, but the primary interface is the native desktop window.

## 🚀 Getting started

### Prerequisites
- A **JDK 17+** (Adoptium, Oracle, or your platform's package manager).
  ```bash
  # Debian/Ubuntu
  sudo apt install default-jdk
  # macOS (Homebrew)
  brew install --cask temurin@17
  # Or download from Adoptium: https://adoptium.net/
  ```

### Build
```bash
./build.sh
```
This compiles all Java sources with `javac` and produces `out/uv-launcher.jar`.
No Maven, no Gradle, no network needed.

### Run
```bash
./run.sh
```
A native desktop window opens with the UV-Launcher UI. Override the API port
with `UV_PORT=9000 ./run.sh`.

## 🔑 Microsoft account setup (Azure client ID)

Microsoft (official) login uses the full OAuth **device-code → Xbox XSTS →
Minecraft** flow. To use it, register an Azure app and paste the client ID:

1. Go to the **Azure Portal → App Registrations → New registration**.
2. Under **Authentication**, enable **Public client flows** (allow
   `Native/Desktop app`). Note the **Application (client) ID**.
3. In UV-Launcher, open **Settings → Microsoft Account** and paste the client ID.

Until you do this, Microsoft login is UI-ready but will clearly explain the
client ID is missing. You can also set it via the `UV_MS_CLIENT_ID` env var.

> ⚠️ **Privacy:** the client ID is the only Azure secret UV-Launcher needs, and
> it's stored locally in your app-data dir. No credentials are ever sent
> anywhere except Microsoft's own endpoints.

## 📦 Packaging

`build.sh` produces a runnable jar. For platform-native packages (`.exe`,
`.dmg`, `.AppImage`), wrap the jar with [jpackage](https://docs.oracle.com/en/java/javase/17/jpackage/)
(built into the JDK):

```bash
jpackage --type app-image --name UV-Launcher \
  --input out --main-jar uv-launcher.jar --main-class io.uvlauncher.Main
```

## 📁 Data location

All launcher data is local-first, stored under the OS app-data directory:

| OS      | Path                                            |
|---------|-------------------------------------------------|
| Windows | `%APPDATA%\UV-Launcher`                          |
| macOS   | `~/Library/Application Support/UV-Launcher`      |
| Linux   | `~/.local/share/UV-Launcher` (or `$XDG_DATA_HOME`) |

Override with the `UV_DATA_DIR` env var. Override the API port with `UV_PORT`.

## 🛠 Tech & design

- **Language:** Java 17+ (pure JDK, zero dependencies)
- **UI:** pure **Swing** — modern dark theme via `UIManager` overrides,
  top-bar navigation, glassy cards, smooth layouts
- **Icons:** `Graphics2D`-drawn (Feather/Lucide-style line icons), no SVG/images
- **Networking:** `java.net.http.HttpClient` + `com.sun.net.httpserver`
- **Storage:** local JSON files under the app-data dir

## 📸 Screenshots

> Screenshots are generated by running the launcher. Place images under
> `docs/screenshots/` and reference them here.

- **Home** — `docs/screenshots/home.png`
- **Instances** — `docs/screenshots/instances.png`
- **Install Version** — `docs/screenshots/versions.png`
- **Accounts** — `docs/screenshots/accounts.png`
- **Power-User Log Console** — `docs/screenshots/logs.png`

## 📋 Status — v0.1.0

Milestone shipped this session:

- ✅ Project scaffold + build/run scripts
- ✅ Pure-Java **Swing desktop UI**: dark theme, top-bar navigation, modern
  `Graphics2D` icons, persistent power-user toggle, all views
- ✅ Instances & version engine (Mojang manifest + loader registry)
- ✅ Download engine (parallel, resumable, SHA-1) + launch pipeline
- ✅ Java auto-detection + MC→Java mapping
- ✅ Accounts: **offline** (full) + **Ely.by** (full) + **Microsoft** (UI-ready,
  device-code flow implemented, needs Azure client ID)
- ✅ Power-User features (JVM args, memory, env, game args, Java override,
  per-instance overrides, mod manager, log console + crash analyzer)
- ✅ Mod manager (Modrinth search/install; CurseForge stubbed — needs API key)
- ⏳ Worlds manager, server list, shader/resource pack managers (clean stubs
  with TODOs for the next milestone)

## 🤝 Contributing

Contributions are welcome! Fork, branch, and open a PR. Please keep the
dependency-free, pure-Java-UI philosophy — if you need a library, justify it,
and prefer the JDK's built-in capabilities where possible.

## 📄 License

**GPL-3.0** — see [LICENSE](LICENSE). UV-Launcher is free software released under
the GNU General Public License v3.0, the same license used by ATLauncher, Prism
Launcher and TL Legacy — the standard license for the open Minecraft-launcher
ecosystem.

**Copyright © 2026 codero-sus**. Each source file carries the GPL-3.0 header with
the copyright notice. Under GPL-3.0 you keep your copyright; anyone who
redistributes or modifies the launcher must keep the license and make their
derivative work available under the same terms.
