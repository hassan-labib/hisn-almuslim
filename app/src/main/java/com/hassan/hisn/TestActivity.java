package com.hassan.hisn;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

/** One place to hear and see every reminder without waiting for its time. */
public class TestActivity extends Activity {
    LinearLayout body;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout[] root = new LinearLayout[1];
        body = Ui.screen(this, L.s("اختبار الأصوات والتنبيهات"), root);
        body.addView(Ui.text(this, L.s("اضغط أي زر لتسمع أو ترى التنبيه الآن. ارفع صوت الهاتف."), 14, Ui.MUTED));

        body.addView(Ui.section(this, L.s("قبل الصلاة: اقتربت صلاة...")));
        for (int i = 0; i < 5; i++) body.addView(clip(L.s("▶ ") + L.s("اقتربت صلاة ") + Scheduler.PRAYER_AR[i], "pre_" + i, "اقتربت صلاة " + AlarmReceiver.AR5[i]));
        body.addView(clip(L.s("▶ اقتربت صلاة الجمعة"), "pre_jumuah", "اقتربت صلاة الجمعة"));

        body.addView(Ui.section(this, L.s("وقت الصلاة: حان الآن موعد صلاة...")));
        for (int i = 0; i < 5; i++) body.addView(clip(L.s("▶ ") + L.s("حان الآن موعد صلاة ") + Scheduler.PRAYER_AR[i], "now_" + i, "حان الآن موعد صلاة " + AlarmReceiver.AR5[i]));

        body.addView(Ui.section(this, L.s("قيام الليل")));
        body.addView(clip(L.s("▶ مقطع قيام الليل (الإسراء ٧٩)"), "qiyam", "صلاة القيام أفادكم الله"));
        body.addView(note(L.s("اضغط الزر مرة واحدة وانتظر حتى ينتهي المقطع.")));

        body.addView(Ui.section(this, L.s("الدعاء بعد الأذان")));
        body.addView(clip(L.s("▶ الدعاء بعد الأذان"), "dua", "اللهم رب هذه الدعوة التامة والصلاة القائمة آت محمدا الوسيلة والفضيلة وابعثه مقاما محمودا الذي وعدته"));

        body.addView(Ui.section(this, L.s("الأذان")));
        Button ad = Ui.button(this, L.s("▶ تجربة صوت الأذان المختار"), Ui.GREEN, Color.WHITE);
        ad.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { SettingsActivity.previewAdhan(TestActivity.this); } });
        body.addView(ad);

        body.addView(Ui.section(this, L.s("تنبيهات الجمعة والورد (إشعار)")));
        body.addView(notif(L.s("🔔 تذكير سورة الكهف"), 116, L.s("يوم الجمعة"), L.s("لا تنس قراءة سورة الكهف"), new Intent(this, ReaderActivity.class).putExtra("page", 293)));
        body.addView(notif(L.s("🔔 الأذان الأول للجمعة"), 118, L.s("الأذان الأول للجمعة"), L.s("حان الآن موعد صلاة ") + L.s("الجمعة"), new Intent(this, MainActivity.class)));
        body.addView(notif(L.s("🔔 الأذان الثاني للجمعة"), 115, L.s("الأذان الثاني للجمعة"), L.s("قم إلى صلاة الجمعة، تقبل الله منك"), new Intent(this, MainActivity.class)));
        body.addView(notif(L.s("🔔 تذكير ورد القرآن"), 117, L.s("ورد القرآن اليوم"), L.s("قرأت ") + Ui.ar(Daily.wirdCount(this)) + L.s(" من ") + Ui.ar(Daily.wirdTarget(this)) + L.s(" صفحات. وللزيادة بابٌ مفتوح دائمًا."), new Intent(this, ReaderActivity.class).putExtra("page", Store.p(this).getInt("last_page", 1))));
        body.addView(notif(L.s("🔔 اقتربت صلاة (إشعار + صوت)"), 150, L.s("اقتربت صلاة ") + Scheduler.PRAYER_AR[1], L.s("بقي على الأذان ") + Ui.ar(5) + L.s(" دقائق، تجهّز للصلاة"), new Intent(this, MainActivity.class)));
        body.addView(note(L.s("الإشعارات تحتاج إذن الإشعارات للتطبيق.")));
        setContentView(root[0]);
    }

    android.widget.TextView note(String s) { return Ui.text(this, s, 12, Ui.MUTED); }

    Button clip(String label, final String clip, final String txt) {
        Button b = Ui.button(this, label, Ui.GREEN, Color.WHITE);
        b.setTextSize(16);
        b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { VoiceSay.say(TestActivity.this, clip, txt, null); } });
        return b;
    }

    Button notif(String label, final int id, final String title, final String text, final Intent open) {
        Button b = Ui.button(this, label, Ui.GREEN_LIGHT, Ui.GREEN);
        b.setTextSize(16);
        b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { Scheduler.notify(TestActivity.this, id, Scheduler.CH_PRAYER, title, text, open); } });
        return b;
    }
}
