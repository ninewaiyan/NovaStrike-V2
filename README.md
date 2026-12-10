# NovaStrike

NovaStrike is a JavaFX space shooter with a normal arcade mode and a peaceful
"save the children" mode. The project is built with Maven and can be packaged
as a self-contained Windows or Linux application with `jpackage`, so players do
not need to install Java or JavaFX.

## Requirements for development

- JDK 17 or newer
- Maven 3.9+
- A working Java Sound audio device for sound playback

Audio uses Java Sound with the bundled JLayer MP3 decoder (LGPL 2.1), so no
GStreamer or platform-specific media codec installation is required. Windows
needs no extra audio packages. On Linux, the helper scripts below install the
ALSA/PulseAudio runtime packages if they are missing. If audio is still
unavailable, NovaStrike starts and runs without sound and prints a warning to
the console.

## Run from source

```bash
mvn clean javafx:run
```

## Build the application JAR

```bash
mvn clean package
```

The application JAR is written to `target/NovaStrike.jar`. JavaFX is treated as
a module runtime, not bundled into this JAR.

## Package a standalone application

Packaging must be run on the target operating system. `jpackage` cannot create
a Windows package from Linux or a Linux package from Windows.

### Easiest: build both from Linux with GitHub Actions

1. Push the project to GitHub.
2. Open **Actions → Build NovaStrike → Run workflow**.
3. Download the artifacts after the build:
   - `NovaStrike-linux` contains the portable app image and `.deb`.
   - `NovaStrike-windows` contains the `.exe` and `.msi` installers.

The target computers do not need Java or JavaFX installed.

### Linux

Portable application image:

```bash
mvn -DskipTests verify -Ppackage-app-image
```

Output: `target/dist/NovaStrike/`

Debian/Ubuntu installer:

```bash
mvn -DskipTests verify -Ppackage-linux
```

Output: `target/dist/novastrike_*.deb`

Build the `.deb` on the oldest Ubuntu LTS you want to support (the GitHub
workflow uses Ubuntu 22.04) to keep the generated system dependencies broadly
compatible.

Linux helper scripts:

```bash
# Check/install audio packages, then run the local portable app image
./packaging/linux/run.sh

# Check/install audio packages, then install the .deb
sudo ./packaging/linux/install.sh
```

### Windows

Windows installer:

```bash
mvn -DskipTests verify -Ppackage-windows
```

Output: `target/dist/*.msi`

Use `-Ppackage-windows-exe` instead to generate an `.exe` installer. A WiX
Toolset 3.x installation is required for `.msi`/`.exe` output. The portable
application image profile works without WiX:

```bash
mvn -DskipTests verify -Ppackage-app-image
```

Output: `target/dist/NovaStrike/`

## Where saved scores live

NovaStrike stores its score history in a per-user writable location:

- Linux: `$XDG_DATA_HOME/NovaStrike/record.txt`, or
  `~/.local/share/NovaStrike/record.txt`
- Windows: `%APPDATA%\NovaStrike\record.txt`

An existing `record.txt` in the working directory is imported automatically on
first run.

## Project layout

```text
src/main/java/application/   Java source and FXML controllers
src/main/resources/application/   FXML, CSS, and UI images
src/main/resources/audio/         Sound effects
src/main/resources/images/        Game artwork
src/main/resources/music/         Background music
src/main/resources/fonts/         Bundled fonts
packaging/                        Installer icons
.github/workflows/build.yml       Cross-platform CI packaging
```

## Continuous integration

The GitHub Actions workflow builds:

- a portable Linux app image and `.deb` on Ubuntu 22.04
- `.exe` and `.msi` installers on Windows

All are uploaded as workflow artifacts.
