package com.hassan.hisn;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/* loaded from: classes.dex */
public class SettingsActivity extends Activity {
    static final Handler H = new Handler(Looper.getMainLooper());
    static final String[][] VOICES = {new String[]{"makkah", L.s("الحرم المكي (مكة المكرمة)")}, new String[]{"makkah2", L.s("الحرم المكي (تسجيل المغرب)")}, new String[]{"madinah", L.s("الحرم النبوي (المدينة المنورة)")}, new String[]{"cc0a", L.s("أذان قصير (CC0)")}, new String[]{"cc0b", L.s("أذان (CC0)")}, new String[]{"ccby1", L.s("أذان (CC BY-SA)")}, new String[]{"ccby2", L.s("أذان قصير ٢ (CC BY-SA)")}, new String[]{"off", L.s("إشعار فقط بدون صوت أذان")}};
    static MediaPlayer preview;
    LinearLayout body;
    LinearLayout lockBox;
    SharedPreferences p;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.p = Store.p(this);
        LinearLayout[] linearLayoutArr = new LinearLayout[1];
        this.body = Ui.screen(this, L.s("الإعدادات"), linearLayoutArr);
        build();
        setContentView(linearLayoutArr[0]);
        if ("lock".equals(getIntent().getStringExtra("scroll"))) {
            final LinearLayout linearLayout = this.lockBox;
            this.body.post(new Runnable() { // from class: com.hassan.hisn.SettingsActivity.1
                @Override // java.lang.Runnable
                public void run() {
                    ((ScrollView) SettingsActivity.this.body.getParent()).smoothScrollTo(0, linearLayout.getTop());
                }
            });
        }
    }

    void switchLanguage(boolean z) {
        L.set(this, z);
        startActivity(new Intent(this, (Class<?>) MainActivity.class).addFlags(268468224));
        H.postDelayed(new Runnable() { // from class: com.hassan.hisn.SettingsActivity.2
            @Override // java.lang.Runnable
            public void run() {
                Process.killProcess(Process.myPid());
            }
        }, 300L);
    }

    void build() {
        int i;
        StringBuilder append;
        String s;
        this.body.removeAllViews();
        Button button = Ui.button(this, L.s("🧪 قسم اختبار الأصوات والتنبيهات"), Ui.GREEN, -1);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.startActivity(new Intent(SettingsActivity.this, (Class<?>) TestActivity.class));
            }
        });
        this.body.addView(button);
        this.body.addView(Ui.section(this, L.s("المظهر")));
        boolean z = false;
        String[][] strArr = {new String[]{"light", L.s("نهاري")}, new String[]{"dark", L.s("ليلي")}, new String[]{"auto", L.s("حسب الهاتف")}};
        int i2 = 0;
        while (true) {
            if (i2 >= 3) {
                break;
            }
            final String[] strArr2 = strArr[i2];
            boolean equals = strArr2[0].equals(this.p.getString("theme", "light"));
            Button button2 = Ui.button(this, (equals ? "● " : "○ ") + strArr2[1], equals ? Ui.GREEN : Ui.GREEN_LIGHT, equals ? -1 : Ui.GREEN);
            button2.setTextSize(16.0f);
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.p.edit().putString("theme", strArr2[0]).apply();
                    Ui.theme(SettingsActivity.this);
                    SettingsActivity.this.startActivity(new Intent(SettingsActivity.this, (Class<?>) MainActivity.class).addFlags(268468224));
                }
            });
            this.body.addView(button2);
            i2++;
        }
        this.body.addView(Ui.section(this, L.s("اللغة / Language")));
        int i3 = 0;
        while (i3 < 2) {
            final boolean z2 = i3 == 1;
            boolean z3 = L.en() == z2;
            Button button3 = Ui.button(this, (z3 ? "● " : "○ ").concat(z2 ? "English" : "العربية"), z3 ? Ui.GREEN : Ui.GREEN_LIGHT, z3 ? -1 : Ui.GREEN);
            button3.setTextSize(16.0f);
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    boolean en = L.en();
                    boolean z4 = z2;
                    if (en != z4) {
                        SettingsActivity.this.switchLanguage(z4);
                    }
                }
            });
            this.body.addView(button3);
            i3++;
        }
        this.body.addView(Ui.text(this, L.s("المصحف والتفسير والأحاديث الأصلية تبقى بالعربية دائمًا. تتغير القوائم والعناوين فقط، ويعاد تشغيل التطبيق عند تغيير اللغة."), 13, Ui.MUTED));
        this.body.addView(Ui.section(this, L.s("الأذان")));
        this.body.addView(sw(L.s("تشغيل صوت الأذان وقت الصلاة"), "adhan_on", true));
        for (final String[] strArr3 : VOICES) {
            boolean equals2 = strArr3[0].equals(this.p.getString("voice", "makkah"));
            Button button4 = Ui.button(this, (equals2 ? "● " : "○ ") + strArr3[1], equals2 ? Ui.GREEN : Ui.GREEN_LIGHT, equals2 ? -1 : Ui.GREEN);
            button4.setTextSize(15.0f);
            button4.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.p.edit().putString("voice", strArr3[0]).apply();
                    SettingsActivity.this.build();
                }
            });
            this.body.addView(button4);
        }
        this.body.addView(Ui.text(this, L.s("أذان الفجر يُشغَّل دائمًا بتسجيل خاص بالفجر (فيه \"الصلاة خير من النوم\"). يُستخدم صوت قناة المنبه، فارفع صوت المنبه."), 13, Ui.MUTED));
        Button button5 = Ui.button(this, L.s("▶ تجربة الصوت المختار"), Ui.GREEN, -1);
        button5.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.previewAdhan(SettingsActivity.this);
            }
        });
        this.body.addView(button5);
        this.body.addView(Ui.text(this, L.s("تشغيل الأذان لكل صلاة:"), 15, Ui.INK));
        for (int i4 = 0; i4 < 5; i4++) {
            this.body.addView(sw(Scheduler.PRAYER_AR[i4], "adhan_" + i4, true));
        }
        this.body.addView(Ui.section(this, L.s("الإقامة")));
        this.body.addView(sw(L.s("تنبيه الإقامة وعدّاد الانتظار بعد الأذان"), "iqama_on", true));
        for (int i5 = 0; i5 < 5; i5++) {
            this.body.addView(stepper(i5));
        }
        this.body.addView(Ui.section(this, L.s("تنبيهات قبل الصلاة وقيام الليل")));
        this.body.addView(sw(L.s("تنبيه قبل الصلاة (اقتربت صلاة ...)"), "pre_on", true));
        this.body.addView(minStepper(L.s("قبل الأذان بـ"), "pre_min", 5));
        this.body.addView(sw(L.s("نطق التنبيهين بالصوت"), "voice_rem", true));
        this.body.addView(sw(L.s("تنبيه قيام الليل"), "qiyam_on", true));
        this.body.addView(hourStepper(L.s("وقت تنبيه القيام"), "qiyam_h", 22));
        this.body.addView(Ui.section(this, L.s("الجمعة والورد")));
        this.body.addView(sw(L.s("تشغيل الدعاء بالصوت بعد كل أذان"), "dua_audio", true));
        this.body.addView(sw(L.s("الأذان الثاني يوم الجمعة"), "jumuah_second", true));
        this.body.addView(minStepper(L.s("الأذان الثاني بعد الأول بـ"), "jumuah_gap", 15));
        this.body.addView(sw(L.s("تذكير سورة الكهف يوم الجمعة"), "kahf_on", true));
        this.body.addView(hourStepper(L.s("وقت تذكير الكهف"), "kahf_h", 10));
        this.body.addView(sw(L.s("تذكير ورد القرآن اليومي"), "wird_on", true));
        this.body.addView(hourStepper(L.s("وقت تذكير الورد"), "wird_h", 20));
        this.body.addView(pagesStepper());
        this.body.addView(Ui.section(this, L.s("حساب المواقيت")));
        int i6 = 0;
        while (i6 < PrayerTimes.METHOD_NAMES.length) {
            final int i6f = i6;
            boolean z4 = Store.method(this) == i6;
            Button button6 = Ui.button(this, (z4 ? "● " : "○ ") + PrayerTimes.METHOD_NAMES[i6], z4 ? Ui.GREEN : Ui.GREEN_LIGHT, z4 ? -1 : Ui.GREEN);
            button6.setTextSize(15.0f);
            button6.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.8
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.p.edit().putInt("method", i6f).apply();
                    Scheduler.scheduleAll(SettingsActivity.this, true);
                    SettingsActivity.this.build();
                }
            });
            this.body.addView(button6);
            i6++;
        }
        this.body.addView(sw(L.s("العصر بالمذهب الحنفي (ظل مثلين)"), "hanafi", false));
        this.body.addView(Ui.section(this, L.s("تنبيهات الأذكار")));
        this.body.addView(sw(L.s("أذكار الصباح (٦:٠٠ ص)"), "morning_on", true));
        this.body.addView(sw(L.s("أذكار المساء (٥:٣٠ م)"), "evening_on", true));
        this.body.addView(sw(L.s("أذكار النوم (١٠:٣٠ م)"), "sleep_on", true));
        this.body.addView(Ui.section(this, L.s("ذكر يظهر على الشاشة")));
        this.body.addView(sw(L.s("إظهار ذكر فوق أي تطبيق مفتوح"), "ov_on", true));
        this.body.addView(Ui.text(this, L.s("يظهر كبطاقة فوق التطبيق الذي تستخدمه ويختفي بعد ١٥ ثانية أو عند الضغط على إغلاق. يحتاج إذن \"الظهور فوق التطبيقات\"، وبدونه يصل كإشعار. لا يظهر والشاشة مطفأة."), 13, Ui.MUTED));
        LinearLayout linearLayout = new LinearLayout(this);
        int[] iArr = {30, 60, 120, 180};
        int i7 = 0;
        while (i7 < 4) {
            final int i8 = iArr[i7];
            boolean z5 = this.p.getInt("ov_min", 60) == i8 ? true : z;
            if (i8 < 60) {
                i = i7;
                append = new StringBuilder().append(Ui.ar(i8));
                s = L.s(" د");
            } else {
                i = i7;
                append = new StringBuilder().append(Ui.ar(i8 / 60));
                s = L.s(" س");
            }
            Button button7 = Ui.button(this, append.append(s).toString(), z5 ? Ui.GREEN : Ui.GREEN_LIGHT, z5 ? -1 : Ui.GREEN);
            button7.setTextSize(14.0f);
            button7.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.9
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.p.edit().putInt("ov_min", i8).apply();
                    Scheduler.scheduleAll(SettingsActivity.this, true);
                    SettingsActivity.this.build();
                }
            });
            linearLayout.addView(button7, new LinearLayout.LayoutParams(0, -2, 1.0f));
            i7 = i + 1;
            z = false;
        }
        this.body.addView(linearLayout, new LinearLayout.LayoutParams(-1, -2));
        this.body.addView(hourStepper(L.s("من الساعة"), "ov_from", 8));
        this.body.addView(hourStepper(L.s("إلى الساعة"), "ov_to", 23));
        Button button8 = Ui.button(this, L.s(Settings.canDrawOverlays(this) ? "✓ إذن الظهور فوق التطبيقات مفعّل" : "تفعيل إذن الظهور فوق التطبيقات"), Ui.GREEN_LIGHT, Ui.GREEN);
        button8.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (Settings.canDrawOverlays(SettingsActivity.this)) {
                    return;
                }
                SettingsActivity.this.startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + SettingsActivity.this.getPackageName())));
            }
        });
        this.body.addView(button8);
        Button button9 = Ui.button(this, L.s("تجربة الذكر على الشاشة بعد ٥ ثوانٍ"), Ui.GREEN, -1);
        button9.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Toast.makeText(SettingsActivity.this, L.s("اخرج إلى أي تطبيق وانتظر ٥ ثوانٍ"), 1).show();
                final Context applicationContext = SettingsActivity.this.getApplicationContext();
                SettingsActivity.H.postDelayed(new Runnable() { // from class: com.hassan.hisn.SettingsActivity.11.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (OverlayPopup.show(applicationContext, Dhikr.SHORT[(int) (System.currentTimeMillis() % Dhikr.SHORT.length)], L.s("ذكر الساعة"))) {
                            return;
                        }
                        Toast.makeText(applicationContext, L.s("فعّل إذن الظهور فوق التطبيقات أولاً"), 1).show();
                    }
                }, 5000L);
            }
        });
        this.body.addView(button9);
        this.body.addView(Ui.text(this, L.s("ولعمل التذكير بدقة مع توفير الطاقة: اسمح للتطبيق بالمنبّهات الدقيقة، واستثنِه من تحسين البطارية من إعدادات الهاتف."), 13, Ui.MUTED));
        Button button10 = Ui.button(this, L.s("فتح إعدادات البطارية للتطبيق"), Ui.GREEN_LIGHT, Ui.GREEN);
        button10.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    SettingsActivity.this.startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
                } catch (Exception unused) {
                    Toast.makeText(SettingsActivity.this, L.s("غير متاح على هذا الهاتف"), 0).show();
                }
            }
        });
        this.body.addView(button10);
        this.body.addView(Ui.text(this, L.s("تذكير بذكر قصير كل:"), 15, Ui.INK));
        LinearLayout linearLayout2 = new LinearLayout(this);
        int[] iArr2 = {0, 1, 3, 6};
        for (int i9 = 0; i9 < 4; i9++) {
            final int i10 = iArr2[i9];
            boolean z6 = this.p.getInt("periodic_h", 3) == i10;
            Button button11 = Ui.button(this, i10 == 0 ? L.s("إيقاف") : Ui.ar(i10) + L.s(" س"), z6 ? Ui.GREEN : Ui.GREEN_LIGHT, z6 ? -1 : Ui.GREEN);
            button11.setTextSize(14.0f);
            button11.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.13
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.p.edit().putInt("periodic_h", i10).apply();
                    Scheduler.scheduleAll(SettingsActivity.this, true);
                    SettingsActivity.this.build();
                }
            });
            linearLayout2.addView(button11, new LinearLayout.LayoutParams(0, -2, 1.0f));
        }
        this.body.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.lockBox = linearLayout3;
        linearLayout3.setOrientation(1);
        this.body.addView(this.lockBox, new LinearLayout.LayoutParams(-1, -2));
        LockSettings.add(this, this.lockBox, this.p);
    }

    View sw(String str, final String str2, boolean z) {
        Switch r0 = new Switch(this);
        r0.setText(str);
        r0.setTextSize(17.0f);
        r0.setTextColor(Ui.INK);
        r0.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        r0.setChecked(this.p.getBoolean(str2, z));
        r0.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hassan.hisn.SettingsActivity.14
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                SettingsActivity.this.p.edit().putBoolean(str2, z2).apply();
                Scheduler.scheduleAll(SettingsActivity.this, true);
            }
        });
        return r0;
    }

    View hourStepper(final String str, final String str2, final int i) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(16);
        final TextView text = Ui.text(this, "", 17, Ui.INK);
        linearLayout.addView(text, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final Runnable runnable = new Runnable() { // from class: com.hassan.hisn.SettingsActivity.15
            @Override // java.lang.Runnable
            public void run() {
                int i2 = SettingsActivity.this.p.getInt(str2, i);
                text.setText(str + ": " + Ui.ar(i2 == 0 ? 24L : i2) + L.s(":٠٠"));
            }
        };
        runnable.run();
        int[] iArr = {-1, 1};
        for (int i2 = 0; i2 < 2; i2++) {
            final int i3 = iArr[i2];
            Button button = Ui.button(this, i3 < 0 ? "−" : "+", Ui.GREEN_LIGHT, Ui.GREEN);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.16
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.p.edit().putInt(str2, ((SettingsActivity.this.p.getInt(str2, i) + i3) + 24) % 24).apply();
                    Scheduler.scheduleAll(SettingsActivity.this, true);
                    runnable.run();
                }
            });
            linearLayout.addView(button, new LinearLayout.LayoutParams(Ui.dp(this, 64), -2));
        }
        return linearLayout;
    }

    View minStepper(final String str, final String str2, final int i) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(16);
        final TextView text = Ui.text(this, "", 17, Ui.INK);
        linearLayout.addView(text, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final Runnable runnable = new Runnable() { // from class: com.hassan.hisn.SettingsActivity.17
            @Override // java.lang.Runnable
            public void run() {
                text.setText(str + " " + Ui.ar(SettingsActivity.this.p.getInt(str2, i)) + L.s(" دقيقة"));
            }
        };
        runnable.run();
        int[] iArr = {-5, 5};
        for (int i2 = 0; i2 < 2; i2++) {
            final int i3 = iArr[i2];
            Button button = Ui.button(this, i3 < 0 ? "−" : "+", Ui.GREEN_LIGHT, Ui.GREEN);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.18
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.p.edit().putInt(str2, Math.max(5, Math.min(30, SettingsActivity.this.p.getInt(str2, i) + i3))).apply();
                    Scheduler.scheduleAll(SettingsActivity.this, true);
                    runnable.run();
                }
            });
            linearLayout.addView(button, new LinearLayout.LayoutParams(Ui.dp(this, 64), -2));
        }
        return linearLayout;
    }

    View pagesStepper() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(16);
        final TextView text = Ui.text(this, "", 17, Ui.INK);
        linearLayout.addView(text, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final Runnable runnable = new Runnable() { // from class: com.hassan.hisn.SettingsActivity.19
            @Override // java.lang.Runnable
            public void run() {
                text.setText(L.s("ورد اليوم (حدٌّ أدنى): ") + Ui.ar(Daily.wirdTarget(SettingsActivity.this)) + L.s(" صفحات"));
            }
        };
        runnable.run();
        int[] iArr = {-1, 1};
        for (int i = 0; i < 2; i++) {
            final int i2 = iArr[i];
            Button button = Ui.button(this, i2 < 0 ? "−" : "+", Ui.GREEN_LIGHT, Ui.GREEN);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.20
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.p.edit().putInt("wird_pages", Math.max(5, Math.min(40, Daily.wirdTarget(SettingsActivity.this) + i2))).apply();
                    runnable.run();
                }
            });
            linearLayout.addView(button, new LinearLayout.LayoutParams(Ui.dp(this, 64), -2));
        }
        return linearLayout;
    }

    View stepper(final int i) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(16);
        final TextView text = Ui.text(this, "", 17, Ui.INK);
        linearLayout.addView(text, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final Runnable runnable = new Runnable() { // from class: com.hassan.hisn.SettingsActivity.21
            @Override // java.lang.Runnable
            public void run() {
                text.setText(Scheduler.PRAYER_AR[i] + ": " + Ui.ar(Store.iqamaMinutes(SettingsActivity.this, i)) + L.s(" دقيقة"));
            }
        };
        runnable.run();
        int[] iArr = {-5, 5};
        for (int i2 = 0; i2 < 2; i2++) {
            final int i3 = iArr[i2];
            Button button = Ui.button(this, i3 < 0 ? "−" : "+", Ui.GREEN_LIGHT, Ui.GREEN);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.SettingsActivity.22
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.p.edit().putInt("iqama_" + i, Math.max(5, Math.min(60, Store.iqamaMinutes(SettingsActivity.this, i) + i3))).apply();
                    runnable.run();
                }
            });
            linearLayout.addView(button, new LinearLayout.LayoutParams(Ui.dp(this, 64), -2));
        }
        return linearLayout;
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        LinearLayout linearLayout = this.lockBox;
        if (linearLayout != null) {
            LockSettings.refresh(linearLayout);
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        stopPreview();
        super.onPause();
    }

    static void stopPreview() {
        try {
            MediaPlayer mediaPlayer = preview;
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                preview.release();
            }
        } catch (Exception unused) {
        }
        preview = null;
    }

    public static void previewAdhan(Context context) {
        if (preview != null) {
            stopPreview();
            return;
        }
        try {
            AssetFileDescriptor openFd = context.getAssets().openFd(AdhanService.voiceFile(context, 1).replace("makkah.ogg", "makkah.ogg"));
            if ("off".equals(Store.p(context).getString("voice", "makkah"))) {
                Toast.makeText(context, L.s("الخيار الحالي: إشعار فقط"), 0).show();
                return;
            }
            MediaPlayer mediaPlayer = new MediaPlayer();
            preview = mediaPlayer;
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(4).setContentType(2).build());
            preview.setDataSource(openFd.getFileDescriptor(), openFd.getStartOffset(), openFd.getLength());
            openFd.close();
            preview.prepare();
            preview.start();
            H.postDelayed(new Runnable() { // from class: com.hassan.hisn.SettingsActivity.23
                @Override // java.lang.Runnable
                public void run() {
                    SettingsActivity.stopPreview();
                }
            }, 25000L);
            Toast.makeText(context, L.s("جاري التشغيل (٢٥ ثانية). اضغط مرة أخرى للإيقاف"), 0).show();
        } catch (Exception unused) {
            stopPreview();
            Toast.makeText(context, L.s("تعذر تشغيل الصوت"), 0).show();
        }
    }
}
