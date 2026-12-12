package application;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.Arrays;

import javax.sound.sampled.AudioFormat;

import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;

/**
 * Small helper around JLayer so audio does not depend on platform-specific
 * JavaFX Media codecs.
 */
final class Mp3Decoder {

    static final class Decoded {
        private final AudioFormat format;
        private final byte[] pcm;
        private final int length;

        private Decoded(AudioFormat format, byte[] pcm, int length) {
            this.format = format;
            this.pcm = pcm;
            this.length = length;
        }

        AudioFormat format() {
            return format;
        }

        byte[] pcm() {
            return pcm;
        }

        int length() {
            return length;
        }
    }

    private Mp3Decoder() {
    }

    static Decoded decode(InputStream input) throws Exception {
        return decode(input, 1 << 16);
    }

    static Decoded decode(InputStream input, int initialCapacity) throws Exception {
        Bitstream bitstream = new Bitstream(new BufferedInputStream(input, 1 << 16));
        Decoder decoder = new Decoder();
        byte[] pcm = new byte[Math.max(initialCapacity, 1 << 16)];
        int pcmLength = 0;
        AudioFormat format = null;
        try {
            while (true) {
                Header frame = bitstream.readFrame();
                if (frame == null) {
                    break;
                }
                SampleBuffer sample = (SampleBuffer) decoder.decodeFrame(frame, bitstream);
                if (format == null) {
                    format = new AudioFormat(decoder.getOutputFrequency(), 16,
                            decoder.getOutputChannels(), true, false);
                }

                int samples = sample.getBufferLength();
                int needed = samples * 2;
                if (pcmLength + needed > pcm.length) {
                    int grown = Math.max(pcm.length * 2, pcmLength + needed);
                    pcm = Arrays.copyOf(pcm, grown);
                }
                short[] buffer = sample.getBuffer();
                int offset = pcmLength;
                for (int i = 0; i < samples; i++) {
                    short value = buffer[i];
                    pcm[offset + i * 2] = (byte) (value & 0xff);
                    pcm[offset + i * 2 + 1] = (byte) ((value >> 8) & 0xff);
                }
                pcmLength += needed;
                bitstream.closeFrame();
            }
        } finally {
            bitstream.close();
        }
        if (format == null) {
            throw new IllegalArgumentException("No MP3 frames found");
        }
        return new Decoded(format, pcm, pcmLength);
    }
}
