package com.hassan.hisn;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

/** Speaks a short reminder: a bundled recording (assets/voice/NAME.ogg) when present, else the phone's Arabic text-to-speech. */
public class VoiceSay {
    static boolean enabled(Context c) { return Store.p(c).getBoolean("voice_rem", true); }

    public static void say(Context ctx, String clip, String text, BroadcastReceiver.PendingResult pr) {
        final Context c = ctx.getApplicationContext();
        final Handler h = new Handler(Looper.getMainLooper());
        final boolean[] done = {false};
        final Runnable fin = () -> { if (!done[0]) { done[0] = true; try { if (pr != null) pr.finish(); } catch (Exception e) { } } };
        h.postDelayed(fin, 40000);
        try {
            AssetFileDescriptor fd = c.getAssets().openFd("voice/" + clip + ".ogg");
            MediaPlayer mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            mp.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength());
            fd.close();
            mp.setOnCompletionListener(m -> { m.release(); h.post(fin); });
            mp.setOnErrorListener((m, w, e) -> { m.release(); tts(c, text, h, fin); return true; });
            mp.prepare();
            mp.start();
            return;
        } catch (Exception e) { }
        tts(c, text, h, fin);
    }

    static void tts(Context c, String text, Handler h, Runnable fin) {
        final TextToSpeech[] t = new TextToSpeech[1];
        try {
            t[0] = new TextToSpeech(c, st -> {
                try {
                    if (st != TextToSpeech.SUCCESS) { h.post(fin); return; }
                    int r = t[0].setLanguage(new Locale("ar"));
                    if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) { t[0].shutdown(); h.post(fin); return; }
                    t[0].setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
                    t[0].setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener() {
                        public void onStart(String id) { }
                        public void onDone(String id) { t[0].shutdown(); h.post(fin); }
                        public void onError(String id) { t[0].shutdown(); h.post(fin); }
                    });
                    t[0].speak(text, TextToSpeech.QUEUE_FLUSH, null, "r");
                } catch (Exception e) { h.post(fin); }
            });
        } catch (Exception e) { h.post(fin); }
    }
}
