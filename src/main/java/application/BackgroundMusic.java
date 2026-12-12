package application;

import java.io.InputStream;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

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
        Thread currentThread = thread;
        if (currentThread != null && currentThread.isAlive() && running) {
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
        Thread created = new Thread(this::run, "NovaStrike-Music");
        created.setDaemon(true);
        // Keep decoded audio from competing with the JavaFX render thread, which
        // was the cause of frame hitches while music was playing.
        created.setPriority(Thread.NORM_PRIORITY - 1);
        thread = created;
        created.start();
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
        Thread self = Thread.currentThread();
        byte[] pcm;
        int pcmLength;
        AudioFormat format;
        try (InputStream input = Resources.stream(resourcePath)) {
            // Read the compressed track first so the PCM buffer can be sized
            // up front (~12x the MP3 size), avoiding repeated reallocation.
            byte[] mp3 = input.readAllBytes();
            Mp3Decoder.Decoded decoded = Mp3Decoder.decode(
                    new java.io.ByteArrayInputStream(mp3), mp3.length * 12);
            pcm = decoded.pcm();
            pcmLength = decoded.length();
            format = decoded.format();
        } catch (Exception e) {
            if (thread == self && running) {
                System.err.println("Background music unavailable (" + resourcePath + "): " + e.getMessage());
            }
            if (thread == self) {
                running = false;
                thread = null;
            }
            return;
        }

        // Another load/stop superseded this worker while it was decoding.
        if (thread != self || !running) {
            return;
        }

        // Match the hardware playback rate so Java Sound/ALSA does not resample
        // every buffer on the audio thread (that conversion was burning CPU and
        // competing with rendering). Resampling once here is essentially free.
        AudioFormat targetFormat = new AudioFormat(48000f, 16, format.getChannels(), true, false);
        if ((int) format.getSampleRate() != 48000
                && AudioSystem.isLineSupported(
                        new javax.sound.sampled.DataLine.Info(SourceDataLine.class, targetFormat))) {
            pcm = resample(pcm, pcmLength, format, 48000);
            pcmLength = pcm.length;
            format = targetFormat;
        }

        // All MP3 decoding is finished here. Playback only copies raw PCM to the
        // audio line, so the game's frame budget is untouched during the match.
        try {
            openLine(format);
            int frameSize = format.getFrameSize();
            int bytesPerSecond = (int) (format.getSampleRate() * frameSize);
            do {
                writePcm(pcm, pcmLength, frameSize, bytesPerSecond);
            } while (running && looping);
        } catch (Exception e) {
            if (thread == self && running) {
                System.err.println("Background music playback failed (" + resourcePath + "): " + e.getMessage());
            }
        } finally {
            if (thread == self) {
                closeLine();
                running = false;
                thread = null;
            }
        }
    }

    private void writePcm(byte[] pcm, int length, int frameSize, int bytesPerSecond) throws InterruptedException {
        int chunk = (1 << 16) / frameSize * frameSize;
        int pos = 0;
        long startNanos = System.nanoTime();
        long written = 0;
        while (running && pos < length) {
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
                // Don't burst to catch up the audio skipped while paused.
                startNanos = System.nanoTime();
                written = 0;
            }
            SourceDataLine current = line;
            if (current == null) {
                return;
            }
            int count = Math.min(chunk, length - pos);
            current.write(pcm, pos, count);
            pos += count;
            written += count;

            // Pace ourselves to real time. Some audio backends (PipeWire/ALSA
            // via Java Sound) do not block in write(), which otherwise makes
            // this loop spin and starve the render thread.
            long targetNanos = startNanos + (long) (written * 1_000_000_000.0 / bytesPerSecond);
            long sleepNanos = targetNanos - System.nanoTime();
            if (sleepNanos > 1_000_000L) {
                Thread.sleep(sleepNanos / 1_000_000L, (int) (sleepNanos % 1_000_000L));
            }
        }
    }

    private static byte[] resample(byte[] src, int length, AudioFormat format, int targetRate) {
        int channels = format.getChannels();
        int srcRate = (int) format.getSampleRate();
        int frameBytes = channels * 2;
        int srcFrames = length / frameBytes;
        if (srcFrames <= 0) {
            return new byte[0];
        }
        int outFrames = (int) Math.round((double) srcFrames * targetRate / srcRate);
        byte[] out = new byte[outFrames * frameBytes];
        for (int f = 0; f < outFrames; f++) {
            double srcPos = (double) f * srcRate / targetRate;
            int i0 = (int) srcPos;
            if (i0 >= srcFrames) {
                i0 = srcFrames - 1;
            }
            int i1 = Math.min(i0 + 1, srcFrames - 1);
            double frac = srcPos - i0;
            for (int c = 0; c < channels; c++) {
                int base0 = i0 * frameBytes + c * 2;
                int base1 = i1 * frameBytes + c * 2;
                short s0 = (short) ((src[base0] & 0xff) | (src[base0 + 1] << 8));
                short s1 = (short) ((src[base1] & 0xff) | (src[base1 + 1] << 8));
                short value = (short) Math.round(s0 + (s1 - s0) * frac);
                int o = f * frameBytes + c * 2;
                out[o] = (byte) (value & 0xff);
                out[o + 1] = (byte) ((value >> 8) & 0xff);
            }
        }
        return out;
    }

    private void openLine(AudioFormat format) throws Exception {
        // A larger line buffer means fewer, bigger writes and less thread
        // wake-up churn while the game is running.
        int frameSize = format.getFrameSize();
        int bufferSize = (int) (format.getSampleRate() * frameSize / 2); // ~0.5s
        if (bufferSize < frameSize * 1024) {
            bufferSize = frameSize * 1024;
        }
        SourceDataLine newLine = AudioSystem.getSourceDataLine(format);
        newLine.open(format, bufferSize);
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
