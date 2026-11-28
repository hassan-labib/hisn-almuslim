package com.hassan.hisn;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Tasbih with a separate counter for every dhikr (round count and total each). */
public class TasbihActivity extends Activity {
    static final int OPEN = 1000000;
    static final int SALAWAT = 5;
    static final String[] PHRASES = {
            L.s("سُبْحَانَ اللَّهِ"), L.s("الْحَمْدُ لِلَّهِ"), L.s("اللَّهُ أَكْبَرُ"), L.s("لَا إِلَهَ إِلَّا اللَّهُ"),
            L.s("أَسْتَغْفِرُ اللَّهَ"), L.s("اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ"),
            L.s("لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ"), L.s("حَسْبِيَ اللَّهُ وَنِعْمَ الْوَكِيلُ"),
            L.s("لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ"),
            L.s("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ")};
    BeadsView beads;
    TextView big, tot, phraseView, salView;
    LinearLayout list;
    int clickId = 0;
    int count, target, total, phrase;
    SharedPreferences p;
    SoundPool sounds;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        p = Store.p(this);
        target = p.getInt("tasbih_target", 33);
        phrase = Math.min(p.getInt("tasbih_phrase", 0), PHRASES.length - 1);
        // One-time move of the old single counter into the dhikr that was selected.
        if (!p.getBoolean("tasbih_per_migrated", false)) {
            p.edit().putInt("tc_" + phrase, p.getInt("tasbih_count", 0)).putInt("tt_" + phrase, p.getInt("tasbih_total", 0)).putBoolean("tasbih_per_migrated", true).apply();
        }
        loadPhrase();
        LinearLayout[] root = new LinearLayout[1];
        LinearLayout screen = Ui.screen(this, L.s("السبحة"), root);
        screen.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        salView = Ui.bold(this, "", 15, Ui.GOLD);
        salView.setGravity(android.view.Gravity.CENTER);
        screen.addView(salView);
        phraseView = Ui.bold(this, PHRASES[phrase], 26, Ui.GREEN);
        phraseView.setGravity(android.view.Gravity.CENTER);
        phraseView.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 16));
        screen.addView(phraseView);
        screen.addView(Ui.text(this, L.s("لكل ذكر عدّاده الخاص. اختره من القائمة بالأسفل."), 12, Ui.MUTED));
        beads = new BeadsView(this);
        screen.addView(beads, new LinearLayout.LayoutParams(-1, -2));
        try {
            sounds = new SoundPool.Builder().setMaxStreams(3).setAudioAttributes(new AudioAttributes.Builder().setUsage(14).setContentType(4).build()).build();
            clickId = sounds.load(getAssets().openFd("click.wav"), 1);
        } catch (Exception e) { sounds = null; }
        big = new TextView(this);
        big.setGravity(android.view.Gravity.CENTER);
        big.setTextSize(64f);
        big.setTypeface(Typeface.DEFAULT_BOLD);
        big.setTextColor(-1);
        big.setBackground(Ui.gradient(Ui.GREEN, Ui.GREEN_DARK, 200, this));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, 230), Ui.dp(this, 230));
        lp.setMargins(0, Ui.dp(this, 24), 0, Ui.dp(this, 24));
        big.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { tap(); } });
        screen.addView(big, lp);
        tot = Ui.text(this, "", 15, Ui.MUTED);
        tot.setGravity(android.view.Gravity.CENTER);
        screen.addView(tot);
        LinearLayout row = new LinearLayout(this);
        int[] targets = {33, 99, 100, 1000, OPEN};
        for (final int tg : targets) {
            Button bt = Ui.button(this, tg == OPEN ? L.s("مفتوح") : Ui.ar(tg), tg == target ? Ui.GOLD : Ui.GREEN_LIGHT, tg == target ? -1 : Ui.GREEN);
            bt.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { target = tg; p.edit().putInt("tasbih_target", tg).apply(); recreate(); } });
            row.addView(bt, new LinearLayout.LayoutParams(0, -2, 1f));
        }
        screen.addView(row, new LinearLayout.LayoutParams(-1, -2));
        Button reset = Ui.button(this, L.s("تصفير عدّاد هذا الذكر"), Ui.GREEN_LIGHT, Ui.GREEN);
        reset.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            count = 0; total = 0; save(); show(); buildList();
        } });
        screen.addView(reset);
        final Button snd = Ui.button(this, L.s(p.getBoolean("tasbih_sound", true) ? "🔊 صوت النقر: يعمل" : "🔇 صوت النقر: متوقف"), Ui.GREEN_LIGHT, Ui.GREEN);
        snd.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            boolean z = !p.getBoolean("tasbih_sound", true);
            p.edit().putBoolean("tasbih_sound", z).apply();
            snd.setText(L.s(z ? "🔊 صوت النقر: يعمل" : "🔇 صوت النقر: متوقف"));
        } });
        screen.addView(snd);
        Button sal = Ui.button(this, L.s("＋١٠٠ صلاة على النبي ﷺ (للعدّ خارج الشاشة)"), Ui.GREEN_LIGHT, Ui.GREEN);
        sal.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { Daily.salawatAdd(TasbihActivity.this, 100); salShow(); celebrate(); } });
        screen.addView(sal);
        screen.addView(Ui.text(this, L.s("اختر الذكر «اللهم صلِّ على محمد» وسيُحسب كل ضغط في هدف اليوم."), 12, Ui.MUTED));
        screen.addView(Ui.section(this, L.s("الأذكار وعدّاد كل ذكر")));
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        screen.addView(list, new LinearLayout.LayoutParams(-1, -2));
        buildList();
        show();
        salShow();
        setContentView(root[0]);
    }

    void loadPhrase() {
        count = p.getInt("tc_" + phrase, 0);
        total = p.getInt("tt_" + phrase, 0);
    }

    void buildList() {
        list.removeAllViews();
        for (int i = 0; i < PHRASES.length; i++) {
            final int k = i;
            boolean sel = i == phrase;
            int t = i == phrase ? total : p.getInt("tt_" + i, 0);
            Button bt = Ui.button(this, PHRASES[i] + "\n" + L.s("الإجمالي: ") + Ui.ar(t), sel ? Ui.GREEN : Ui.GREEN_LIGHT, sel ? -1 : Ui.GREEN);
            bt.setTextSize(16);
            bt.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { select(k); } });
            list.addView(bt, new LinearLayout.LayoutParams(-1, -2));
        }
    }

    void select(int i) {
        save();
        phrase = i;
        p.edit().putInt("tasbih_phrase", i).apply();
        loadPhrase();
        phraseView.setText(PHRASES[i]);
        show();
        buildList();
    }

    void celebrate() {
        int tier = Daily.takeCelebration(this);
        if (tier > 0) Celebration.show(this, tier);
    }

    void salShow() {
        salView.setText(L.s("الصلاة على النبي ﷺ اليوم: ") + Ui.ar(Daily.salawatCount(this)) + L.s(" من ") + Ui.ar(Daily.salawatTarget()) + (Daily.friday() ? L.s(" (الجمعة)") : ""));
    }

    void tap() {
        if (phrase == SALAWAT) { Daily.salawatAdd(this, 1); salShow(); celebrate(); }
        count++;
        total++;
        beads.step();
        if (sounds != null && clickId != 0 && p.getBoolean("tasbih_sound", true)) sounds.play(clickId, 1f, 1f, 1, 0, 1f);
        Daily.log(this, "t", 1);
        boolean done = count >= target;
        try { ((Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(done ? 200 : 20); } catch (Exception ignored) { }
        if (done) count = 0;
        save();
        show();
    }

    void save() {
        p.edit().putInt("tc_" + phrase, count).putInt("tt_" + phrase, total).putInt("tasbih_count", count).putInt("tasbih_total", total).apply();
    }

    @Override protected void onDestroy() {
        if (sounds != null) sounds.release();
        super.onDestroy();
    }

    void show() {
        big.setText(Ui.ar(count));
        big.setTextSize(count >= 100000 ? 38f : count >= 10000 ? 46f : count >= 1000 ? 54f : 64f);
        tot.setText((target == OPEN ? L.s("العدّ مفتوح (حتى ١٠٠٠٠٠٠)") : L.s("الهدف: ") + Ui.ar(target)) + L.s("  •  الإجمالي: ") + Ui.ar(total));
    }
}
