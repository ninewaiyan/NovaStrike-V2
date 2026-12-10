package application;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;

import javafx.scene.image.Image;
import javafx.scene.text.Font;

/**
 * Central classpath resource access. Paths are resolved relative to the
 * {@code application} package, matching the existing project conventions.
 */
public final class Resources {

    private static final String PACKAGE_PATH = "/application/";

    private Resources() {
    }

    public static URL url(String path) {
        URL resource = Resources.class.getResource(absolutePath(path));
        if (resource == null) {
            throw new IllegalStateException("Missing application resource: " + path);
        }
        return resource;
    }

    public static InputStream stream(String path) {
        InputStream resource = Resources.class.getResourceAsStream(absolutePath(path));
        if (resource == null) {
            throw new IllegalStateException("Missing application resource: " + path);
        }
        return resource;
    }

    private static String absolutePath(String path) {
        if (path.startsWith("/")) {
            return path;
        }
        String combined = PACKAGE_PATH + path;
        Deque<String> segments = new ArrayDeque<String>();
        for (String segment : combined.split("/")) {
            if (segment.isEmpty() || segment.equals(".")) {
                continue;
            }
            if (segment.equals("..")) {
                if (!segments.isEmpty()) {
                    segments.removeLast();
                }
            } else {
                segments.addLast(segment);
            }
        }
        return "/" + String.join("/", segments);
    }

    public static String externalForm(String path) {
        return url(path).toExternalForm();
    }

    public static Image image(String path) {
        return new Image(stream(path));
    }

    public static void loadFont(String path, double size) {
        Font.loadFont(stream(path), size);
    }
}
