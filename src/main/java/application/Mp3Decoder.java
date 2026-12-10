package application;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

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

        private Decoded(AudioFormat format, byte[] pcm) {
            this.format = format;
            this.pcm = pcm;
        }

        AudioFormat format() {
            return format;
        }

        byte[] pcm() {
            return pcm;
        }
    }

    private Mp3Decoder() {
    }

    static Decoded decode(InputStream input) throws Exception {
        Bitstream bitstream = new Bitstream(input);
        Decoder decoder = new Decoder();
        ByteArrayOutputStream pcm = new ByteArrayOutputStream();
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
                byte[] bytes = toPcmBytes(sample.getBuffer(), sample.getBufferLength());
                pcm.write(bytes, 0, bytes.length);
                bitstream.closeFrame();
            }
        } finally {
            bitstream.close();
        }
        if (format == null) {
            throw new IllegalArgumentException("No MP3 frames found");
        }
        return new Decoded(format, pcm.toByteArray());
    }

    static byte[] toPcmBytes(short[] samples, int length) {
        byte[] bytes = new byte[length * 2];
        for (int i = 0; i < length; i++) {
            short sample = samples[i];
            bytes[i * 2] = (byte) (sample & 0xff);
            bytes[i * 2 + 1] = (byte) ((sample >> 8) & 0xff);
        }
        return bytes;
    }
}
