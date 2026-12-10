package application;

import java.io.InputStream;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;

/**
 * Streams MP3 background music through Java Sound. This avoids platform-
 * specific JavaFX Media codecs and works on both Windows and Linux.
 */
public final class BackgroundMusic {

    private final String resourcePath;
    private volatile boolean running;
    private volatile boolean paused;
    private volatile boolean looping;
    private volatile Thread thread;
    private volatile SourceDataLine line;

    public BackgroundMusic(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    public synchronized void play() {
        if (!AudioSupport.isAvailable()) {
            return;
        }
        paused = false;
        if (thread != null && thread.isAlive()) {
            SourceDataLine current = line;
            if (current != null) {
                try {
                    current.start();
                } catch (IllegalStateException ignored) {
                }
            }
            return;
        }
        running = true;
        thread = new Thread(this::run, "NovaStrike-Music");
        thread.setDaemon(true);
        thread.start();
    }

    public synchronized void pause() {
        paused = true;
        SourceDataLine current = line;
        if (current != null) {
            try {
                current.stop();
                current.flush();
            } catch (IllegalStateException ignored) {
            }
        }
    }

    public synchronized void stop() {
        running = false;
        paused = false;
        closeLine();
        Thread currentThread = thread;
        thread = null;
        if (currentThread != null) {
            currentThread.interrupt();
        }
    }

    public void setCycleCount(int count) {
        looping = count < 0 || count > 1;
    }

    public void setLooping(boolean looping) {
        this.looping = looping;
    }

    private void run() {
        try {
            do {
                try (InputStream input = Resources.stream(resourcePath)) {
                    playStream(input);
                }
            } while (running && looping);
        } catch (Exception e) {
            if (running) {
                System.err.println("Background music unavailable (" + resourcePath + "): " + e.getMessage());
            }
        } finally {
            closeLine();
            running = false;
            thread = null;
        }
    }

    private void playStream(InputStream input) throws Exception {
        Bitstream bitstream = new Bitstream(input);
        Decoder decoder = new Decoder();
        AudioFormat format = null;
        try {
            while (running) {
                Header frame = bitstream.readFrame();
                if (frame == null) {
                    break;
                }
                SampleBuffer sample = (SampleBuffer) decoder.decodeFrame(frame, bitstream);
                if (format == null) {
                    format = new AudioFormat(decoder.getOutputFrequency(), 16,
                            decoder.getOutputChannels(), true, false);
                    openLine(format);
                }
                if (paused) {
                    SourceDataLine current = line;
                    if (current != null) {
                        current.stop();
                    }
                    while (paused && running) {
                        Thread.sleep(25);
                    }
                    if (running && current != null) {
                        current.start();
                    }
                }
                byte[] bytes = Mp3Decoder.toPcmBytes(sample.getBuffer(), sample.getBufferLength());
                SourceDataLine current = line;
                if (current != null) {
                    current.write(bytes, 0, bytes.length);
                }
                bitstream.closeFrame();
            }
        } finally {
            bitstream.close();
        }
    }

    private void openLine(AudioFormat format) throws Exception {
        SourceDataLine newLine = AudioSystem.getSourceDataLine(format);
        newLine.open(format);
        newLine.start();
        line = newLine;
    }

    private void closeLine() {
        SourceDataLine current = line;
        line = null;
        if (current != null) {
            try {
                current.stop();
                current.flush();
                current.close();
            } catch (RuntimeException ignored) {
            }
        }
    }
}
