package uz.klavish;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.util.Log;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Mikrofondan yozib olib, TinyASR dvigateli bilan matnga aylantiradi. Hammasi telefonda. */
final class Dictation {
    interface Listener {
        void onState(int state);

        void onText(String text);

        void onError(String message);
    }

    static final int IDLE = 0, LISTENING = 1, WORKING = 2;
    private static final int RATE = 16000;
    private static final int MAX_BYTES = RATE * 2 * 60; // ko'pi bilan 1 daqiqa

    private final Context ctx;
    private final Handler main;
    private final Listener listener;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private volatile boolean recording;
    private volatile boolean cancelled;
    private int state = IDLE;

    Dictation(Context ctx, Handler main, Listener listener) {
        this.ctx = ctx;
        this.main = main;
        this.listener = listener;
    }

    int state() { return state; }

    private void set(int s) {
        state = s;
        listener.onState(s);
    }

    void start(final String model, final String code) {
        if (state != IDLE) return;
        int min = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT);
        final AudioRecord rec;
        try {
            rec = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, RATE,
                    AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, RATE));
        } catch (Exception e) {
            listener.onError(S.g(ctx, "micfail"));
            return;
        }
        if (rec.getState() != AudioRecord.STATE_INITIALIZED) {
            rec.release();
            listener.onError(S.g(ctx, "micfail"));
            return;
        }
        cancelled = false;
        recording = true;
        rec.startRecording();
        set(LISTENING);
        worker.execute(() -> run(rec, model, code));
    }

    void stop() { recording = false; }

    void cancel() {
        cancelled = true;
        recording = false;
    }

    void release() {
        cancel();
        worker.shutdown();
    }

    private void run(AudioRecord rec, String model, String code) {
        ByteArrayOutputStream pcm = new ByteArrayOutputStream();
        byte[] chunk = new byte[3200];
        while (recording && pcm.size() < MAX_BYTES) {
            int n = rec.read(chunk, 0, chunk.length);
            if (n <= 0) break;
            pcm.write(chunk, 0, n);
        }
        try {
            rec.stop();
        } catch (Exception ignored) { }
        rec.release();
        recording = false;
        if (cancelled || pcm.size() < RATE) {
            final boolean quiet = cancelled;
            main.post(() -> {
                set(IDLE);
                if (!quiet) listener.onError(S.g(ctx, "nospeech"));
            });
            return;
        }
        main.post(() -> set(WORKING));
        String text = null;
        String err = null;
        try {
            byte[] audio = normalize(pcm.toByteArray());
            text = transcribe(audio, model, code);
            if (text.isEmpty()) {
                err = S.g(ctx, "nospeech") + " (" + info + ")";
                text = null;
            }
        } catch (Throwable e) {
            Log.e("Klavish", "transcribe", e);
            err = S.g(ctx, "err") + ": " + e.getMessage();
        }
        final String t = text;
        final String er = err;
        main.post(() -> {
            set(IDLE);
            if (cancelled) return;
            if (er != null) listener.onError(er);
            else listener.onText(t);
        });
    }

    /** Oxirgi urinish haqida qisqa ma'lumot (xato bo'lsa ekranda ko'rsatiladi). */
    private volatile String info = "";

    /** Mikrofon past ovozli bo'lsa, ovozni ko'taradi (eng baland nuqta ~70% gacha). */
    private byte[] normalize(byte[] pcm) {
        ByteBuffer b = ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN);
        int n = pcm.length / 2, peak = 0;
        for (int i = 0; i < n; i++) peak = Math.max(peak, Math.abs(b.getShort(i * 2)));
        info = (n / RATE) + "s, peak " + peak;
        if (peak < 30 || peak > 20000) return pcm;
        float gain = Math.min(40f, 23000f / peak);
        if (gain < 1.2f) return pcm;
        for (int i = 0; i < n; i++) {
            int v = Math.round(b.getShort(i * 2) * gain);
            b.putShort(i * 2, (short) Math.max(-32768, Math.min(32767, v)));
        }
        info += ", x" + Math.round(gain);
        return pcm;
    }

    private File asset(String name) throws IOException {
        File out = new File(ctx.getFilesDir(), name);
        if (out.exists()) return out;
        File tmp = new File(ctx.getFilesDir(), name + ".tmp");
        try (InputStream in = ctx.getAssets().open(name); OutputStream o = new FileOutputStream(tmp)) {
            copy(in, o);
        }
        if (!tmp.renameTo(out)) throw new IOException("rename " + name);
        return out;
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] b = new byte[65536];
        for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
    }

    private static boolean hasDotProd() {
        try (BufferedReader r = new BufferedReader(new FileReader("/proc/cpuinfo"))) {
            String l;
            while ((l = r.readLine()) != null) {
                if (l.startsWith("Features") && l.contains(" asimddp")) return true;
            }
        } catch (IOException ignored) { }
        return false;
    }

    private String binary() {
        String dir = ctx.getApplicationInfo().nativeLibraryDir;
        File dot = new File(dir, "libtranscribe_dot.so");
        if (dot.exists() && hasDotProd()) return dot.getPath();
        return dir + "/libtranscribe.so";
    }

    private String transcribe(byte[] pcm, String model, String code) throws Exception {
        File wav = new File(ctx.getCacheDir(), "speech.wav");
        File out = new File(ctx.getCacheDir(), "text.txt");
        ByteBuffer h = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
        h.put("RIFF".getBytes()).putInt(36 + pcm.length).put("WAVEfmt ".getBytes())
                .putInt(16).putShort((short) 1).putShort((short) 1)
                .putInt(RATE).putInt(RATE * 2).putShort((short) 2).putShort((short) 16)
                .put("data".getBytes()).putInt(pcm.length);
        try (OutputStream o = new FileOutputStream(wav)) {
            o.write(h.array());
            o.write(pcm);
        }
        try {
            String s = engine(wav, out, model, code, true);
            if (s.isEmpty()) s = engine(wav, out, model, code, false);
            if (code.equals("uz-Latn")) s = latin(s);
            s = Dialect.apply(ctx, s, code);
            return s.replaceAll("\\s+", " ").trim();
        } finally {
            wav.delete();
            out.delete();
        }
    }

    private String engine(File wav, File out, String model, String code, boolean vad) throws Exception {
        List<String> cmd = new ArrayList<>();
        cmd.add(binary());
        cmd.add(asset(model).getPath());
        cmd.add(wav.getPath());
        cmd.add(code);
        cmd.add("4");
        if (vad) {
            cmd.add("--vad");
            cmd.add(asset("silero_vad.onnx").getPath());
        }
        File errFile = new File(ctx.getCacheDir(), "error.txt");
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectOutput(out);
        pb.redirectError(errFile);
        Process process = pb.start();
        try {
            if (!process.waitFor(90, TimeUnit.SECONDS)) throw new IOException("vaqt tugadi");
            int rc = process.exitValue();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (InputStream in = new FileInputStream(out)) {
                copy(in, bytes);
            }
            String s = new String(bytes.toByteArray(), StandardCharsets.UTF_8).trim();
            if (rc != 0) {
                String e = "";
                try (InputStream in = new FileInputStream(errFile)) {
                    ByteArrayOutputStream eb = new ByteArrayOutputStream();
                    copy(in, eb);
                    e = new String(eb.toByteArray(), StandardCharsets.UTF_8).trim();
                } catch (IOException ignored) { }
                if (e.length() > 120) e = e.substring(0, 120);
                throw new IOException("dvigatel xatosi " + rc + (e.isEmpty() ? "" : ": " + e));
            }
            info += vad ? ", vad" : ", novad";
            return s;
        } finally {
            process.destroy();
        }
    }

    // Model ş ç ö ğ yozadi, odatdagi imloga o'giramiz.
    static String latin(String s) {
        return s.replace("Ş", "Sh").replace("ş", "sh").replace("Ç", "Ch").replace("ç", "ch")
                .replace("Ö", "O\u02BB").replace("ö", "o\u02BB")
                .replace("Ğ", "G\u02BB").replace("ğ", "g\u02BB");
    }
}
