package uz.klavish;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

/** Ovozli yozish boshlanganda va tugaganda chiqadigan qisqa signal. */
final class Beep {
    private Beep() { }

    /** up=true: boshlanish (pastdan yuqoriga), false: tugash (yuqoridan pastga). */
    static void play(boolean up) {
        final int rate = 22050;
        final int n = rate * 130 / 1000;
        final short[] pcm = new short[n];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            double f = up ? 700 + 500 * t : 1200 - 500 * t;
            phase += 2 * Math.PI * f / rate;
            double env = Math.min(1, Math.min(i / 200.0, (n - i) / 400.0));
            pcm[i] = (short) (Math.sin(phase) * env * 0.7 * Short.MAX_VALUE);
        }
        try {
            final AudioTrack tr = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(rate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(n * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC).build();
            tr.write(pcm, 0, n);
            tr.setNotificationMarkerPosition(n - 1);
            tr.setPlaybackPositionUpdateListener(new AudioTrack.OnPlaybackPositionUpdateListener() {
                @Override public void onMarkerReached(AudioTrack t) { t.release(); }
                @Override public void onPeriodicNotification(AudioTrack t) { }
            });
            tr.play();
        } catch (Throwable ignored) { }
    }
}
