package uz.klavish;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

/** Tugma bosilganda qisqa "tak" tovushi. Tizim sozlamasiga bog'liq emas, balandligi sozlanadi. */
final class ClickSound {
    private static final int RATE = 44100;
    private final AudioTrack[] tracks = new AudioTrack[3];
    private int next;

    ClickSound() {
        int n = RATE / 45;
        short[] pcm = new short[n];
        for (int i = 0; i < n; i++) {
            double env = Math.exp(-i / 150.0);
            pcm[i] = (short) (Math.sin(2 * Math.PI * 2100 * i / RATE) * env * 0.8 * Short.MAX_VALUE);
        }
        for (int t = 0; t < tracks.length; t++) {
            try {
                AudioTrack track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(RATE)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(n * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build();
                track.write(pcm, 0, n);
                tracks[t] = track;
            } catch (Exception ignored) { }
        }
    }

    void play(float volume) {
        AudioTrack t = tracks[next];
        next = (next + 1) % tracks.length;
        if (t == null) return;
        try {
            t.stop();
            t.reloadStaticData();
            t.setVolume(volume);
            t.play();
        } catch (Exception ignored) { }
    }

    void release() {
        for (AudioTrack t : tracks) {
            if (t != null) {
                try {
                    t.release();
                } catch (Exception ignored) { }
            }
        }
    }
}
