# ⚡ UV-Launcher

**The Next-Gen Minecraft Launcher. Free, open, and built in Java.**

UV-Launcher is a cross-platform (Windows / macOS / Linux) Minecraft launcher that
aims to beat TLauncher, TL Legacy, Prism Launcher and ATLauncher: beautiful,
fast, and simple for casual players — with a **⚡ I'm a Power User** toggle that
reveals deep advanced features when you need them. It's local-first: no backend
server, all data stored under your OS app-data directory.

Written in **Java** (the language most MC launchers are built in) with **zero
external dependencies** — it compiles with a plain `javac` and ships anywhere a
JDK exists. The launcher runs an embedded HTTP server that serves both the
engine (versions, downloads, launch, accounts, mods) and a polished web UI, so
the interface is fully usable in any browser.

![UV-Launcher](docs/screenshots/home.png)

## ✨ Features

### For everyone
- **⚡ Power-User toggle** in the top bar — OFF = clean simple UI, ON = deep
  advanced controls. The preference persists across sessions.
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
- **Home/news** page, screenshots viewer, drag-and-drop mods folder shortcut.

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
│   ├── Main.java              # entry point — boots the HTTP server
│   ├── server/HttpApi.java    # embedded HTTP server: API + static UI
│   ├── core/                  # preferences, instances, accounts, auth, logs, settings
│   ├── version/               # Mojang manifest + loader registry
│   ├── download/              # parallel, resumable, sha1-verified download engine
│   ├── java/                  # installed-JVM detection + MC→Java mapping
│   ├── launch/                # launch pipeline (classpath/args/natives) + log streaming
│   ├── mod/                   # Modrinth/CurseForge mod manager
│   ├── json/Json.java         # dependency-free JSON parser/serializer
│   └── util/                  # paths, IO, hashes, offline UUID, logging, HTTP
└── src/main/resources/web/    # the web UI (HTML/CSS/JS) served by the launcher
    ├── index.html
    ├── styles.css             # dark glassmorphism design system
    └── app.js                 # SPA: pages, state, API client
```

The launcher is **dependency-free**: it uses only the JDK (including
`com.sun.net.httpserver` for the embedded server and `java.net.http.HttpClient`
for network requests). The web UI is a vanilla SPA with no build step, served
straight from the jar — so the interface is previewable in any browser and the
engine talks to it over a small JSON API.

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
This compiles all Java sources with `javac`, copies the web UI into the jar,
and produces `out/uv-launcher.jar`. No Maven, no Gradle, no network needed.

### Run
```bash
./run.sh
```
The launcher starts an embedded server on `http://localhost:8771` and opens in
your browser. Override the port with `UV_PORT=9000 ./run.sh`.

> **Preview without a JDK:** the web UI is static and works standalone. You can
> serve it with any static server to see the interface (it gracefully falls back
> to demo mode when the engine isn't running):
> ```bash
> python3 -m http.server 8771 --directory src/main/resources/web
> ```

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
`.dmg`, `.AppImage`), wrap the jar with your preferred packager (e.g.
[jpackage](https://docs.oracle.com/en/java/javase/17/jpackage/) — built into the
JDK):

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

Override with the `UV_DATA_DIR` env var. Override the port with `UV_PORT`.

## 🛠 Tech & design

- **Language:** Java 17+ (pure JDK, zero dependencies)
- **UI:** vanilla HTML/CSS/JS — dark glassmorphism theme, smooth animations,
  instance cards, sidebar navigation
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
- ✅ UI shell + design system (glassmorphism, sidebar, power-user toggle)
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
dependency-free philosophy — if you need a library, justify it, and prefer the
JDK's built-in capabilities where possible.

## 📄 License

MIT — see [LICENSE](LICENSE).
