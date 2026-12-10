package application;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

/**
 * Resolves writable, platform-appropriate locations for NovaStrike user data.
 */
public final class AppPaths {

    private static final String APP_NAME = "NovaStrike";

    private AppPaths() {
    }

    public static Path dataDirectory() {
        Path directory = resolveDataDirectory();
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create NovaStrike data directory: " + directory, e);
        }
        return directory;
    }

    public static Path recordsFile() {
        return dataDirectory().resolve("record.txt");
    }

    public static Path legacyRecordsFile() {
        return Paths.get("record.txt").toAbsolutePath().normalize();
    }

    private static Path resolveDataDirectory() {
        String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String userHome = System.getProperty("user.home", ".");

        if (osName.contains("win")) {
            String appData = System.getenv("APPDATA");
            if (appData != null && !appData.isBlank()) {
                return Paths.get(appData, APP_NAME);
            }
            return Paths.get(userHome, "AppData", "Roaming", APP_NAME);
        }

        if (osName.contains("mac")) {
            return Paths.get(userHome, "Library", "Application Support", APP_NAME);
        }

        String xdgDataHome = System.getenv("XDG_DATA_HOME");
        if (xdgDataHome != null && !xdgDataHome.isBlank()) {
            return Paths.get(xdgDataHome, APP_NAME);
        }
        return Paths.get(userHome, ".local", "share", APP_NAME);
    }
}
