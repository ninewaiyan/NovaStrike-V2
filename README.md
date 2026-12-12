# NovaStrike

NovaStrike is a 2D arcade space shooter built with Java and JavaFX. It ships two
modes:

- **Arcade** — survive escalating enemy waves, fight bosses, collect bullet and
  hull supplies, and use linked teleport portals to escape.
- **Peace Mode** — a non-combat mode where you deliver food, water, books and
  toys to children and make 100 of them happy.

The game is built with Maven and can be packaged as a self-contained Windows or
Linux application with `jpackage`, so players do **not** need to install Java or
JavaFX.

---

## Features

- Two full game modes (arcade shooter + peaceful rescue mode).
- **Smart enemy AI**: enemies orbit and keep their distance, aim directly at the
  player with free-angle bullets, and tougher enemies fire parallel volleys.
- **Linked teleport portals**: colour-coded pairs (cyan "A", magenta "B") that
  drift and pulse like galaxies. The hero can teleport through them; enemies
  steer around them.
- **Limited ammo**: start with 50 bullets, collect bullet supplies to refill.
- Power-ups for ammo and hull, bosses, and a kill-based difficulty curve.
- Animated menus, loadout selection (ship skin, bullet style, map), settings,
  match history/ranks, help and controller screens.
- Live HUD (kills, timer, hull bar, ammo) with a pause overlay.
- Persistent score history stored per-user (no database required).
- Hardware-accelerated JavaFX rendering; smooth, frame-rate independent motion.

---

## Controls

| Action | Keys |
| --- | --- |
| Move | `W` `A` `S` `D` |
| Shoot (8 directions) | `I` `J` `K` `L` |
| Pause / Resume | `P` |
| Quit (while paused) | `Y` |
| Toggle fullscreen | `Esc` |

---

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Java 17 (`maven.compiler.release=17`) |
| UI toolkit | JavaFX 21.0.13 (`javafx-controls`, `javafx-fxml`, `javafx-graphics`) |
| UI design | FXML layouts + CSS themes |
| Game loop | `javafx.animation.AnimationTimer` (fixed, time-scaled updates) |
| Build tool | Apache Maven |
| Audio | Java Sound (`Clip` for SFX, `SourceDataLine` for music) |
| MP3 decoding | JLayer 1.0.1 (LGPL) |
| Packaging | `jpackage` via `jpackage-maven-plugin` 1.8.0 |
| CI | GitHub Actions (Linux + Windows native installers) |

---

## Requirements

### To play a packaged build

Nothing — the installer/app image bundles its own Java runtime and JavaFX.

### To develop or build from source

- **JDK 17 or newer** (CI uses Temurin 21)
- **Maven 3.9+**
- A working Java Sound audio device (see [Audio on Linux](#audio-on-linux))

Audio uses Java Sound with the bundled JLayer decoder, so no GStreamer or
platform-specific media codec installation is required. Windows needs no extra
audio packages. If audio is unavailable, NovaStrike still starts and runs
silently, printing a warning to the console.

---

## Run from source

```bash
mvn clean javafx:run
```

The entry point is `application.Launcher` (which delegates to `application.Home`).

---

## Build the application JAR

```bash
mvn clean package
```

Output: `target/NovaStrike.jar`.

JavaFX is treated as an external module runtime for this JAR, so run it with the
JavaFX modules on the module path. For most people the packaged installers below
are the easier option.

---

## Install on Linux

### Option 1 — Portable application image (no install)

```bash
mvn -DskipTests verify -Ppackage-app-image
./target/dist/NovaStrike/bin/NovaStrike
```

The whole folder `target/dist/NovaStrike/` is portable; copy it anywhere and run
`bin/NovaStrike`. No system Java required.

### Option 2 — Debian/Ubuntu package (`.deb`)

```bash
mvn -DskipTests verify -Ppackage-linux
sudo apt install ./target/dist/novastrike_*.deb
novastrike
```

Build the `.deb` on the oldest Ubuntu LTS you want to support (the GitHub
workflow uses Ubuntu 22.04) so the generated dependencies stay broadly
compatible.

### Helper scripts

```bash
# Check/install audio packages, then run the local portable app image
./packaging/linux/run.sh

# Check/install audio packages, then install the .deb
sudo ./packaging/linux/install.sh [path/to/novastrike.deb]
```

### Audio on Linux

Java Sound needs ALSA. The helper scripts install the runtime packages if they
are missing:

```bash
sudo apt-get install -y libasound2-plugins libpulse0
# older releases may expose the library as libasound2
```

---

## Install on Windows

Packaging must be run **on Windows** — `jpackage` cannot build a Windows package
from Linux (or a Linux package from Windows).

### Option 1 — Portable application image (no install, no WiX)

```powershell
mvn -DskipTests verify -Ppackage-app-image
```

Output: `target\dist\NovaStrike\`. Run `NovaStrike.exe` from that folder.

### Option 2 — MSI installer

Requires **WiX Toolset 3.x** (e.g. 3.14.1) on the PATH. CI installs it with
`choco install wixtoolset --version=3.14.1`.

```powershell
mvn -DskipTests verify -Ppackage-windows
```

Output: `target\dist\*.msi`

### Option 3 — EXE installer

Also requires WiX Toolset 3.x.

```powershell
mvn -DskipTests verify -Ppackage-windows-exe
```

Output: `target\dist\*.exe`

---

## Cross-platform builds with GitHub Actions

You do not need both operating systems locally. Push the project to GitHub and
use **Actions → Build NovaStrike → Run workflow**. The workflow
(`.github/workflows/build.yml`) builds and uploads:

- `NovaStrike-linux` — portable Linux app image + `.deb` (Ubuntu 22.04)
- `NovaStrike-windows` — `.exe` and `.msi` installers (Windows + WiX 3.14.1)

Download the artifacts from the workflow run. Target machines need no Java or
JavaFX installed.

---

## Project structure

```text
src/main/java/application/
  Launcher.java, Home.java            Entry points
  GamePanel.java                      Arcade mode (game loop, enemies, portals, HUD)
  PeacePanel.java                     Peace mode (children, supplies, happiness)
  Player.java, Enemy.java, Bullet.java
  BulletSupport.java, HealSupport.java, Children.java, GameObject.java
  HomeUIController.java, MenuController.java, HelpUIController.java,
  ControlController.java, HistoryController.java, SoundSettingController.java,
  AboutController.java, GameOverController.java, GameEndController.java
                                      FXML screen controllers
  SoundEffect.java, BackgroundMusic.java, Mp3Decoder.java, AudioSupport.java
                                      Audio pipeline (Java Sound + JLayer)
  FileDatabase.java, AppPaths.java    Score history and per-user data paths
  Resources.java, ProgressNumber.java, Onoff.java, Audio.java  Helpers

src/main/resources/application/        FXML layouts, CSS themes, UI images
src/main/resources/audio/              Sound effects
src/main/resources/music/              Background music tracks
src/main/resources/images/             Ships, enemies, bullets, maps, portals
src/main/resources/fonts/              Bundled "Space Age" font
packaging/linux/                       Linux icon + audio/run/install scripts
packaging/windows/                     Windows installer icon
.github/workflows/build.yml            CI: Linux and Windows packaging
```

### How the game is put together

- `Launcher` starts `Home` (a JavaFX `Application`), which shows the home screen.
- Each screen is an FXML layout with a controller; navigation swaps JavaFX
  `Stage`/`Scene` instances.
- Gameplay runs on `AnimationTimer` loops in `GamePanel`/`PeacePanel`. Movement is
  scaled by real elapsed time so speed is consistent across refresh rates.
- Enemies, bullets and effects are plain JavaFX nodes; collisions use cached
  bounds per frame, and transient effects are pruned from a single list to avoid
  garbage-collection hitches.
- Audio is fully decoupled from rendering: MP3 music is pre-decoded on a
  low-priority background thread into PCM and streamed through a `SourceDataLine`,
  while short SFX use `Clip` and are triggered off the JavaFX thread.

---

## Where saved scores live

NovaStrike stores match history in a per-user writable location:

- **Linux:** `$XDG_DATA_HOME/NovaStrike/record.txt`, or
  `~/.local/share/NovaStrike/record.txt`
- **Windows:** `%APPDATA%\NovaStrike\record.txt`

An existing `record.txt` in the working directory is imported automatically on
first run. Delete the file (or the `NovaStrike` folder) to reset all history.

---

## Troubleshooting

- **No sound (Linux):** install `libasound2-plugins` and `libpulse0`; the game
  runs fine without audio and logs a warning.
- **`jpackage` fails:** make sure you are building the native package on the
  matching OS, and that WiX 3.x is installed for Windows MSI/EXE output.
- **`NovaStrike.jar` won't start on its own:** it needs the JavaFX modules on
  the module path. Use `mvn javafx:run` or a packaged installer instead.

---

## Credits

- Game and artwork by the NovaStrike team.
- Background music and sound effects credited in the in-game **About** screen.
- MP3 decoding by [JLayer](https://github.com/umjammer/jlayer) (LGPL 2.1).
