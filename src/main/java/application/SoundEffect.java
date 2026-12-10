package application;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Locale;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * Plays short sound effects through Java Sound, with MP3 decoding provided by
 * JLayer. Missing audio hardware or a bad file never stops the game.
 */
public final class SoundEffect {

    private final Clip clip;

    public SoundEffect(String resourcePath) {
        Clip created = null;
        if (AudioSupport.isAvailable()) {
            try {
                if (resourcePath.toLowerCase(Locale.ROOT).endsWith(".mp3")) {
                    Mp3Decoder.Decoded decoded;
                    try (InputStream input = Resources.stream(resourcePath)) {
                        decoded = Mp3Decoder.decode(input);
                    }
                    AudioInputStream audio = new AudioInputStream(
                            new ByteArrayInputStream(decoded.pcm()),
                            decoded.format(),
                            decoded.pcm().length / decoded.format().getFrameSize());
                    created = AudioSystem.getClip();
                    created.open(audio);
                } else {
                    try (InputStream input = new BufferedInputStream(Resources.stream(resourcePath));
                            AudioInputStream audio = AudioSystem.getAudioInputStream(input)) {
                        created = AudioSystem.getClip();
                        created.open(audio);
                    }
                }
            } catch (Exception e) {
                if (created != null) {
                    created.close();
                    created = null;
                }
                System.err.println("Sound effect unavailable (" + resourcePath + "): " + e.getMessage());
            }
        }
        clip = created;
    }

    public void play() {
        if (clip == null) {
            return;
        }
        try {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        } catch (RuntimeException e) {
            System.err.println("Sound effect playback failed: " + e.getMessage());
        }
    }
}
