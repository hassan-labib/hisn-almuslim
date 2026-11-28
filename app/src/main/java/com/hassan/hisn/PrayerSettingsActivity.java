package com.hassan.hisn;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/** Settings for one prayer: adhan, reminder before it, iqama delay, and a way to hear its clips. */
public class PrayerSettingsActivity extends Activity {
    int i;
    SharedPreferences p;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        p = Store.p(this);
        i = Math.max(0, Math.min(4, getIntent().getIntExtra("i", 0)));
        LinearLayout[] root = new LinearLayout[1];
        LinearLayout body = Ui.screen(this, L.s("إعدادات صلاة ") + Scheduler.PRAYER_AR[i], root);
        long[] t = Store.today(this);
        long at = t[i == 0 ? 0 : i + 1];
        LinearLayout card = Ui.card(this);
        card.addView(Ui.bold(this, Scheduler.PRAYER_AR[i] + (at == 0 ? "" : "  " + Tabs.clock(at)), 22, Ui.GREEN));
        body.addView(card);
        body.addView(sw(L.s("تشغيل الأذان لهذه الصلاة"), "adhan_" + i));
        body.addView(sw(L.s("تنبيه قبل هذه الصلاة"), "pre_" + i));
        body.addView(stepper(L.s("قبل الأذان بـ"), "pre_min_" + i, p.getInt("pre_min", 5), 5, 30, 5));
        body.addView(stepper(L.s("الإقامة بعد الأذان بـ"), "iqama_" + i, Store.iqamaMinutes(this, i), 5, 60, 5));
        body.addView(Ui.text(this, L.s("ملاحظة: الإعدادات العامة (صوت الأذان، الدعاء، الجمعة) في صفحة الإعدادات."), 12, Ui.MUTED));
        body.addView(Ui.section(this, L.s("استمع لتنبيهات هذه الصلاة")));
        body.addView(play(L.s("▶ اقتربت صلاة ") + Scheduler.PRAYER_AR[i], "pre_" + i, "اقتربت صلاة " + AlarmReceiver.AR5[i]));
        body.addView(play(L.s("▶ حان الآن موعد صلاة ") + Scheduler.PRAYER_AR[i], "now_" + i, "حان الآن موعد صلاة " + AlarmReceiver.AR5[i]));
        Button all = Ui.button(this, L.s("قسم اختبار الأصوات والتنبيهات"), Ui.GREEN_LIGHT, Ui.GREEN);
        all.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { startActivity(new android.content.Intent(PrayerSettingsActivity.this, TestActivity.class)); } });
        body.addView(all);
        setContentView(root[0]);
    }

    Button play(String label, final String clip, final String txt) {
        Button b = Ui.button(this, label, Ui.GREEN, Color.WHITE);
        b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { VoiceSay.say(PrayerSettingsActivity.this, clip, txt, null); } });
        return b;
    }

    View sw(String label, final String key) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextSize(17);
        s.setTextColor(Ui.INK);
        s.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        s.setChecked(p.getBoolean(key, true));
        s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { public void onCheckedChanged(CompoundButton c, boolean on) {
            p.edit().putBoolean(key, on).apply();
            Scheduler.scheduleAll(PrayerSettingsActivity.this, true);
        } });
        return s;
    }

    View stepper(final String label, final String key, final int def, final int lo, final int hi, final int step) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        final TextView t = Ui.text(this, "", 17, Ui.INK);
        r.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        final Runnable upd = new Runnable() { public void run() { t.setText(label + " " + Ui.ar(p.getInt(key, def)) + L.s(" دقيقة")); } };
        upd.run();
        for (final int d : new int[]{-step, step}) {
            Button b = Ui.button(this, d < 0 ? "−" : "+", Ui.GREEN_LIGHT, Ui.GREEN);
            b.setOnClickListener(new View.OnClickListener() { public void onClick(View x) {
                p.edit().putInt(key, Math.max(lo, Math.min(hi, p.getInt(key, def) + d))).apply();
                Scheduler.scheduleAll(PrayerSettingsActivity.this, true);
                upd.run();
            } });
            r.addView(b, new LinearLayout.LayoutParams(Ui.dp(this, 64), -2));
        }
        return r;
    }
}
