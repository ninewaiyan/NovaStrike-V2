package application;

/**
 * Plain launcher used by the packaged application. Keeping a non-Application
 * main class avoids launcher issues with non-modular JavaFX deployments.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        Home.main(args);
    }
}
