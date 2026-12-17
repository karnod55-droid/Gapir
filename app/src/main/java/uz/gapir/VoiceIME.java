package uz.gapir;

import android.Manifest;
import android.inputmethodservice.InputMethodService;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class VoiceIME extends InputMethodService {
    private static final int RATE = 16000;
    private static final int MAX_BYTES = RATE * 2 * 60; // ko'pi bilan 1 daqiqa

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private Button talk;
    private volatile boolean recording;
    private boolean busy;

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private Button key(String label, int weight, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setContentDescription(label);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        b.setLayoutParams(new LinearLayout.LayoutParams(0, dp(56), weight));
        return b;
    }

    @Override
    public View onCreateInputView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(8), dp(8), dp(8), dp(8));

        talk = new Button(this);
        talk.setTextSize(22);
        label("Gapirish");
        talk.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(140)));
        // TalkBack yo'q: ushlab turib gapiriladi.
        talk.setOnTouchListener((v, e) -> {
            if (touchExploration()) return false;
            if (e.getAction() == MotionEvent.ACTION_DOWN) start();
            if (e.getAction() == MotionEvent.ACTION_UP
                    || e.getAction() == MotionEvent.ACTION_CANCEL) stop();
            return true;
        });
        // TalkBack bor: bir marta faollashtirish boshlaydi, yana bir marta to'xtatadi.
        talk.setOnClickListener(v -> {
            if (recording) stop(); else start();
        });
        root.addView(talk);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(key("O'chirish", 1, () -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)));
        row.addView(key("Probel", 1, () -> sendDownUpKeyEvents(KeyEvent.KEYCODE_SPACE)));
        row.addView(key("Enter", 1, () -> sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)));
        row.addView(key("Boshqa klaviatura", 1, () ->
                getSystemService(InputMethodManager.class).showInputMethodPicker()));
        root.addView(row);
        return root;
    }

    private boolean touchExploration() {
        return getSystemService(AccessibilityManager.class).isTouchExplorationEnabled();
    }

    private void label(String s) {
        if (talk == null) return;
        talk.setText(s);
        talk.setContentDescription(s);
    }

    private void buzz(int ms) {
        getSystemService(Vibrator.class)
                .vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private void start() {
        if (recording || busy) return;
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            toast("Gapir ilovasini ochib, mikrofonga ruxsat bering");
            return;
        }
        int min = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT);
        AudioRecord rec = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, RATE,
                AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, RATE));
        if (rec.getState() != AudioRecord.STATE_INITIALIZED) {
            rec.release();
            toast("Mikrofon ochilmadi");
            return;
        }
        recording = true;
        buzz(40);
        label("To'xtatish");
        rec.startRecording();
        worker.execute(() -> {
            ByteArrayOutputStream pcm = new ByteArrayOutputStream();
            byte[] chunk = new byte[3200];
            while (recording && pcm.size() < MAX_BYTES) {
                int n = rec.read(chunk, 0, chunk.length);
                if (n <= 0) break;
                pcm.write(chunk, 0, n);
            }
            rec.stop();
            rec.release();
            main.post(() -> {
                recording = false;
                busy = true;
                buzz(80);
                label("Yozilmoqda");
            });
            String text = null;
            try {
                text = pcm.size() > RATE / 2 ? transcribe(pcm.toByteArray()) : "";
            } catch (Exception e) {
                android.util.Log.e("Gapir", "transcribe", e);
            }
            final String result = text;
            main.post(() -> {
                busy = false;
                label("Gapirish");
                if (result == null) toast("Xatolik yuz berdi");
                else if (result.isEmpty()) toast("Ovoz eshitilmadi");
                else insert(result);
            });
        });
    }

    private void stop() {
        recording = false;
    }

    private void insert(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            toast("Yozish joyi topilmadi");
            return;
        }
        CharSequence before = ic.getTextBeforeCursor(1, 0);
        boolean space = before != null && before.length() == 1
                && !Character.isWhitespace(before.charAt(0));
        ic.commitText(space ? " " + text : text, 1);
    }

    private File asset(String name) throws IOException {
        File out = new File(getFilesDir(), name);
        if (out.exists()) return out;
        File tmp = new File(getFilesDir(), name + ".tmp");
        try (InputStream in = getAssets().open(name); OutputStream o = new FileOutputStream(tmp)) {
            copy(in, o);
        }
        if (!tmp.renameTo(out)) throw new IOException("rename " + name);
        return out;
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] b = new byte[65536];
        for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
    }

    private String transcribe(byte[] pcm) throws Exception {
        File wav = new File(getCacheDir(), "speech.wav");
        File out = new File(getCacheDir(), "text.txt");
        ByteBuffer h = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
        h.put("RIFF".getBytes()).putInt(36 + pcm.length).put("WAVEfmt ".getBytes())
                .putInt(16).putShort((short) 1).putShort((short) 1)
                .putInt(RATE).putInt(RATE * 2).putShort((short) 2).putShort((short) 16)
                .put("data".getBytes()).putInt(pcm.length);
        try (OutputStream o = new FileOutputStream(wav)) {
            o.write(h.array());
            o.write(pcm);
        }
        ProcessBuilder pb = new ProcessBuilder(
                getApplicationInfo().nativeLibraryDir + "/libtranscribe.so",
                asset("uz.tzf").getPath(), wav.getPath(), "uz-Latn", "4",
                "--vad", asset("silero_vad.onnx").getPath());
        pb.redirectOutput(out);
        pb.redirectError(new File(getCacheDir(), "error.txt"));
        Process process = pb.start();
        try {
            if (!process.waitFor(90, TimeUnit.SECONDS)) throw new IOException("timeout");
            if (process.exitValue() != 0) throw new IOException("exit " + process.exitValue());
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (InputStream in = new FileInputStream(out)) {
                copy(in, bytes);
            }
            return latin(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
        } finally {
            process.destroy();
            wav.delete();
            out.delete();
        }
    }

    // Model ş ç ö ğ yozadi, odatdagi imloga o'giramiz.
    static String latin(String s) {
        return s.replace("Ş", "Sh").replace("ş", "sh").replace("Ç", "Ch").replace("ç", "ch")
                .replace("Ö", "O\u02BB").replace("ö", "o\u02BB")
                .replace("Ğ", "G\u02BB").replace("ğ", "g\u02BB")
                .replaceAll("\\s+", " ").trim();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        stop();
        super.onFinishInputView(finishingInput);
    }

    @Override
    public void onDestroy() {
        stop();
        worker.shutdown();
        super.onDestroy();
    }
}
