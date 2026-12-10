package application;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

/**
 * Probes the Java Sound audio system once so the game can disable audio
 * cleanly on systems without an available sound device.
 */
final class AudioSupport {

    private static Boolean available;

    private AudioSupport() {
    }

    static synchronized boolean isAvailable() {
        if (available == null) {
            try {
                AudioFormat format = new AudioFormat(44100, 16, 2, true, false);
                boolean music = AudioSystem.isLineSupported(
                        new DataLine.Info(SourceDataLine.class, format));
                boolean effects = AudioSystem.isLineSupported(
                        new DataLine.Info(Clip.class, format));
                available = Boolean.valueOf(music || effects);
            } catch (RuntimeException e) {
                available = Boolean.FALSE;
            }
            if (!available.booleanValue()) {
                System.err.println("Audio output unavailable; continuing without sound.");
            }
        }
        return available.booleanValue();
    }
}
