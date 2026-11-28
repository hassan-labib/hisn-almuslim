package com.hassan.hisn;

import android.content.Intent;
import android.graphics.Color;
import android.icu.util.IslamicCalendar;
import android.net.Uri;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class Tabs {
    static final String SHARE_URL = "https://drive.google.com/file/d/1nY3d-J9K_lHeUXMjGrFntGURU6Yul-k_/view";
    static final String[] HIJRI_MONTHS = {L.s("محرم"), L.s("صفر"), L.s("ربيع الأول"), L.s("ربيع الآخر"), L.s("جمادى الأولى"), L.s("جمادى الآخرة"), L.s("رجب"), L.s("شعبان"), L.s("رمضان"), L.s("شوال"), L.s("ذو القعدة"), L.s("ذو الحجة")};
    static final String[] DAYS = {L.s("الأحد"), L.s("الاثنين"), L.s("الثلاثاء"), L.s("الأربعاء"), L.s("الخميس"), L.s("الجمعة"), L.s("السبت")};

    static String hijriDate() {
        try {
            IslamicCalendar islamicCalendar = new IslamicCalendar();
            islamicCalendar.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
            islamicCalendar.setTimeInMillis(System.currentTimeMillis());
            return Ui.ar(islamicCalendar.get(5)) + " " + HIJRI_MONTHS[islamicCalendar.get(2)] + " " + Ui.ar(islamicCalendar.get(1)) + L.s(" هـ");
        } catch (Throwable unused) {
            return "";
        }
    }

    static String gregorian() {
        return DAYS[Calendar.getInstance().get(7) - 1] + L.s("، ") + Ui.ar(new SimpleDateFormat("d/M/yyyy", Locale.US).format(new Date()));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String clock(long j) {
        return Ui.ar(new SimpleDateFormat("hh:mm a", new Locale(L.en() ? "en" : "ar", "EG")).format(new Date(j)));
    }

    static int nextIdx(long[] jArr) {
        long currentTimeMillis = System.currentTimeMillis();
        for (int i = 0; i < 6; i++) {
            if (jArr[i] > currentTimeMillis) {
                return i;
            }
        }
        return -1;
    }

    static View wrapScroll(MainActivity mainActivity, LinearLayout[] linearLayoutArr) {
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        linearLayoutArr[0] = Ui.scrollBody(mainActivity, linearLayout);
        return linearLayout;
    }

    static LinearLayout tile(final MainActivity mainActivity, String str, String str2, final Intent intent, int i) {
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setBackground(Ui.rounded(i, 16, mainActivity));
        linearLayout.setPadding(Ui.dp(mainActivity, 8), Ui.dp(mainActivity, 16), Ui.dp(mainActivity, 8), Ui.dp(mainActivity, 16));
        TextView text = Ui.text(mainActivity, str, 30, -1);
        text.setGravity(17);
        TextView bold = Ui.bold(mainActivity, str2, 15, -1);
        bold.setGravity(17);
        linearLayout.addView(text);
        linearLayout.addView(bold);
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    mainActivity.startActivity(intent);
                } catch (Exception unused) {
                    boolean geo = intent.getData() != null && "geo".equals(intent.getData().getScheme());
                    Toast.makeText(mainActivity, L.s(geo ? "لا يوجد تطبيق خرائط على هذا الهاتف" : "تعذر فتح هذه الشاشة"), 1).show();
                }
            }
        });
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Multi-variable type inference failed */
    public static View home(final MainActivity mainActivity) {
        LinearLayout[] linearLayoutArr = new LinearLayout[1];
        View wrapScroll = wrapScroll(mainActivity, linearLayoutArr);
        LinearLayout linearLayout = linearLayoutArr[0];
        LinearLayout linearLayout2 = new LinearLayout(mainActivity);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackground(Visuals.kaabaCard(mainActivity, 22));
        linearLayout2.setPadding(Ui.dp(mainActivity, 20), Ui.dp(mainActivity, 18), Ui.dp(mainActivity, 20), Ui.dp(mainActivity, 18));
        TextView text = Ui.text(mainActivity, hijriDate() + "  •  " + gregorian(), 14, Color.parseColor("#CFE8DC"));
        text.setGravity(17);
        final TextView bold = Ui.bold(mainActivity, "", 24, -1);
        bold.setGravity(17);
        final TextView bold2 = Ui.bold(mainActivity, "", 34, Color.parseColor("#F4E9C8"));
        bold2.setGravity(17);
        final TextView text2 = Ui.text(mainActivity, "", 15, Color.parseColor("#CFE8DC"));
        text2.setGravity(17);
        linearLayout2.addView(text);
        Ui.space(linearLayout2, 8);
        linearLayout2.addView(bold);
        linearLayout2.addView(bold2);
        linearLayout2.addView(text2);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                mainActivity.showTab(1);
            }
        });
        mainActivity.startTicker(new Runnable() { // from class: com.hassan.hisn.Tabs.3
            @Override // java.lang.Runnable
            public void run() {
                Tabs.fillNext(mainActivity, bold, bold2, text2);
            }
        });
        linearLayout.addView(Ui.section(mainActivity, L.s("اختصارات")));
        GridLayout gridLayout = new GridLayout(mainActivity);
        gridLayout.setColumnCount(2);
        addTile(mainActivity, gridLayout, "📖", L.s("المصحف"), new Intent(mainActivity, (Class<?>) ReaderActivity.class).putExtra("page", Store.p(mainActivity).getInt("last_page", 1)), Ui.GREEN);
        addTile(mainActivity, gridLayout, "🌅", L.s("أذكار الصباح"), ChapterActivity.intent(mainActivity, 26), Color.parseColor("#C58A1B"));
        addTile(mainActivity, gridLayout, "🌙", L.s("أذكار المساء"), ChapterActivity.intent(mainActivity, 27), Color.parseColor("#2E5C8A"));
        addTile(mainActivity, gridLayout, "🛏", L.s("أذكار النوم"), ChapterActivity.intent(mainActivity, 28), Color.parseColor("#5A4B8A"));
        addTile(mainActivity, gridLayout, "📜", L.s("الأحاديث"), new Intent(mainActivity, (Class<?>) HadithActivity.class), Color.parseColor("#7A4A1B"));
        addTile(mainActivity, gridLayout, "📿", L.s("السبحة"), new Intent(mainActivity, (Class<?>) TasbihActivity.class), Color.parseColor("#0B7A75"));
        addTile(mainActivity, gridLayout, "🧭", L.s("القبلة"), new Intent(mainActivity, (Class<?>) QiblaActivity.class), Color.parseColor("#8A3B3B"));
        double[] latLng = Store.latLng(mainActivity);
        addTile(mainActivity, gridLayout, "🕌", L.s("المساجد القريبة"), new Intent("android.intent.action.VIEW", Uri.parse("geo:" + latLng[0] + "," + latLng[1] + "?q=" + Uri.encode("mosque"))), Color.parseColor("#3B6E5A"));
        addTile(mainActivity, gridLayout, "📓", L.s("دفتر الإنجازات"), new Intent(mainActivity, (Class<?>) NotebookActivity.class), Color.parseColor("#6A5A2B"));
        addTile(mainActivity, gridLayout, "🧪", L.s("اختبار الأصوات"), new Intent(mainActivity, (Class<?>) TestActivity.class), Color.parseColor("#4A5568"));
        linearLayout.addView(gridLayout, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(Ui.section(mainActivity, L.s("هدف اليوم")));
        LinearLayout card = Ui.card(mainActivity);
        int wirdCount = Daily.wirdCount(mainActivity);
        int wirdTarget = Daily.wirdTarget(mainActivity);
        card.addView(Ui.bold(mainActivity, L.s("ورد القرآن: ") + Ui.ar(wirdCount) + L.s(" من ") + Ui.ar(wirdTarget) + L.s(" صفحات"), 17, Ui.INK));
        card.addView(Ui.text(mainActivity, L.s(wirdCount >= wirdTarget ? "ما شاء الله، أتممت الورد. وتقدر تكمل أكثر." : "الورد حدٌّ أدنى، وتقدر تقرأ أكثر منه."), 13, Ui.MUTED));
        card.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                mainActivity.startActivity(new Intent(mainActivity, (Class<?>) ReaderActivity.class).putExtra("page", Store.p(mainActivity).getInt("last_page", 1)));
            }
        });
        linearLayout.addView(card);
        LinearLayout card2 = Ui.card(mainActivity);
        card2.addView(Ui.bold(mainActivity, L.s("الصلاة على النبي ﷺ: ") + Ui.ar(Daily.salawatCount(mainActivity)) + L.s(" من ") + Ui.ar(Daily.salawatTarget()), 17, Ui.INK));
        card2.addView(Ui.text(mainActivity, L.s(Daily.friday() ? "يوم الجمعة: ألف مرة على الأقل" : "خمسمئة مرة على الأقل كل يوم"), 13, Ui.MUTED));
        card2.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                mainActivity.startActivity(new Intent(mainActivity, (Class<?>) TasbihActivity.class));
            }
        });
        linearLayout.addView(card2);
        linearLayout.addView(Ui.section(mainActivity, L.s("ذكر اليوم")));
        LinearLayout card3 = Ui.card(mainActivity);
        TextView text3 = Ui.text(mainActivity, Dhikr.SHORT[(int) ((System.currentTimeMillis() / 86400000) % Dhikr.SHORT.length)], 20, Ui.GREEN);
        text3.setGravity(17);
        card3.addView(text3);
        linearLayout.addView(card3);
        final int main = Bookmarks.main(mainActivity);
        if (main > 0) {
            Button button = Ui.button(mainActivity, L.s("🔖 العودة إلى علامتي (صفحة ") + Ui.ar(main) + ")", Ui.GREEN, -1);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    mainActivity.startActivity(new Intent(mainActivity, (Class<?>) ReaderActivity.class).putExtra("page", main));
                }
            });
            linearLayout.addView(button);
        }
        if (Store.p(mainActivity).getInt("last_page", 0) > 0) {
            Button button2 = Ui.button(mainActivity, L.s("أكمل القراءة من صفحة ") + Ui.ar(Store.p(mainActivity).getInt("last_page", 1)), Ui.GREEN_LIGHT, Ui.GREEN);
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    mainActivity.startActivity(new Intent(mainActivity, (Class<?>) ReaderActivity.class).putExtra("page", Store.p(mainActivity).getInt("last_page", 1)));
                }
            });
            linearLayout.addView(button2);
        }
        return wrapScroll;
    }

    static void addTile(MainActivity mainActivity, GridLayout gridLayout, String str, String str2, Intent intent, int i) {
        View tile = tile(mainActivity, str, str2, intent, i);
        GridLayout.LayoutParams layoutParams = new GridLayout.LayoutParams(GridLayout.spec(Integer.MIN_VALUE, 1.0f), GridLayout.spec(Integer.MIN_VALUE, 1.0f));
        layoutParams.width = 0;
        layoutParams.setMargins(Ui.dp(mainActivity, 5), Ui.dp(mainActivity, 5), Ui.dp(mainActivity, 5), Ui.dp(mainActivity, 5));
        gridLayout.addView(tile, layoutParams);
    }

    static void fillNext(MainActivity mainActivity, TextView textView, TextView textView2, TextView textView3) {
        long j;
        String str;
        long[] jArr = Store.today(mainActivity);
        int nextIdx = nextIdx(jArr);
        if (nextIdx < 0) {
            Calendar calendar = Calendar.getInstance();
            calendar.add(6, 1);
            double[] latLng = Store.latLng(mainActivity);
            j = PrayerTimes.millis(latLng[0], latLng[1], calendar, Store.method(mainActivity), Store.hanafi(mainActivity))[0];
            str = PrayerTimes.NAMES[0];
        } else {
            j = jArr[nextIdx];
            str = PrayerTimes.NAMES[nextIdx];
        }
        long max = Math.max(0L, (j - System.currentTimeMillis()) / 1000);
        textView.setText(nextIdx == 1 ? L.s("الشروق") : L.s("الصلاة القادمة: ") + str);
        textView2.setText(Ui.ar(String.format(Locale.US, "%02d:%02d:%02d", Long.valueOf(max / 3600), Long.valueOf((max % 3600) / 60), Long.valueOf(max % 60))));
        textView3.setText(clock(j));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r1v0 */
    /* JADX WARN: Type inference failed for: r1v1, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r1v24 */
    public static View prayer(final MainActivity mainActivity) {
        LinearLayout linearLayout;
        int r1 = 1;
        LinearLayout[] linearLayoutArr = new LinearLayout[1];
        View wrapScroll = wrapScroll(mainActivity, linearLayoutArr);
        LinearLayout linearLayout2 = linearLayoutArr[0];
        long[] jArr = Store.today(mainActivity);
        int nextIdx = nextIdx(jArr);
        TextView text = Ui.text(mainActivity, L.s("الطريقة: ") + PrayerTimes.METHOD_NAMES[Store.method(mainActivity)] + "\n" + L.s(Store.hasSavedLocation(mainActivity) ? "الموقع: حسب موقعك الحالي" : "الموقع: القاهرة (فعّل إذن الموقع لتحديد موقعك)"), 14, Ui.MUTED);
        text.setGravity(17);
        linearLayout2.addView(text);
        int i = 0;
        LinearLayout linearLayout3 = linearLayout2;
        while (i < 6) {
            LinearLayout card = Ui.card(mainActivity);
            card.setOrientation(0);
            card.setGravity(16);
            boolean z = i == nextIdx;
            if (z) {
                card.setBackground(Ui.rounded(Ui.GREEN_LIGHT, 16, mainActivity));
            }
            LinearLayout linearLayout4 = new LinearLayout(mainActivity);
            linearLayout4.setOrientation(r1);
            linearLayout4.addView(Ui.bold(mainActivity, PrayerTimes.NAMES[i], 21, z ? Ui.GREEN : Ui.INK));
            if (i == r1 || !Store.p(mainActivity).getBoolean("iqama_on", true)) {
                linearLayout = linearLayout3;
            } else {
                linearLayout = linearLayout3;
                linearLayout4.addView(Ui.text(mainActivity, L.s("الإقامة بعد ") + Ui.ar(Store.iqamaMinutes(mainActivity, i == 0 ? 0 : i - 1)) + L.s(" دقيقة"), 12, Ui.MUTED));
            }
            long j = jArr[i];
            TextView bold = Ui.bold(mainActivity, j == 0 ? "--" : clock(j), 21, z ? Ui.GREEN : Ui.INK);
            bold.setGravity(8388613);
            card.addView(linearLayout4, new LinearLayout.LayoutParams(0, -2, 1.0f));
            card.addView(bold, new LinearLayout.LayoutParams(0, -2, 1.0f));
            r1 = 1;
            if (i != 1) {
                final int i2 = i == 0 ? 0 : i - 1;
                card.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.8
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        mainActivity.startActivity(new Intent(mainActivity, (Class<?>) PrayerSettingsActivity.class).putExtra("i", i2));
                    }
                });
            }
            LinearLayout linearLayout5 = linearLayout;
            linearLayout5.addView(card);
            i++;
            linearLayout3 = linearLayout5;
        }
        linearLayout3.addView(Ui.text(mainActivity, L.s("اضغط على أي صلاة لضبط إعداداتها."), 12, Ui.MUTED));
        Button button = Ui.button(mainActivity, L.s("تحديث موقعي"), Ui.GREEN_LIGHT, Ui.GREEN);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (mainActivity.checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION") != 0) {
                    mainActivity.askPermissions();
                } else {
                    Store.refreshLocation(mainActivity, new Runnable() { // from class: com.hassan.hisn.Tabs.9.1
                        @Override // java.lang.Runnable
                        public void run() {
                            mainActivity.showTab(1);
                        }
                    });
                }
            }
        });
        linearLayout3.addView(button);
        linearLayout3.addView(Ui.section(mainActivity, L.s("الأذان والإقامة")));
        Button button2 = Ui.button(mainActivity, L.s("▶ تجربة صوت الأذان"), Ui.GREEN, -1);
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.previewAdhan(mainActivity);
            }
        });
        linearLayout3.addView(button2);
        Button button3 = Ui.button(mainActivity, L.s("دعاء بعد الأذان"), Ui.GREEN_LIGHT, Ui.GREEN);
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity mainActivity2 = mainActivity;
                mainActivity2.startActivity(ChapterActivity.intent(mainActivity2, 14));
            }
        });
        linearLayout3.addView(button3);
        Button button4 = Ui.button(mainActivity, L.s("إعدادات الأذان والإقامة"), Ui.GREEN_LIGHT, Ui.GREEN);
        button4.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                mainActivity.startActivity(new Intent(mainActivity, (Class<?>) SettingsActivity.class));
            }
        });
        linearLayout3.addView(button4);
        return wrapScroll;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static View quran(final MainActivity mainActivity) {
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        int i = 0;
        boolean z = Store.p(mainActivity).getBoolean("quran_juz", false);
        LinearLayout linearLayout2 = new LinearLayout(mainActivity);
        linearLayout2.setOrientation(0);
        linearLayout2.setPadding(Ui.dp(mainActivity, 16), Ui.dp(mainActivity, 10), Ui.dp(mainActivity, 16), 0);
        Button button = Ui.button(mainActivity, L.s("السور"), z ? Ui.GREEN_LIGHT : Ui.GREEN, z ? Ui.GREEN : -1);
        Button button2 = Ui.button(mainActivity, L.s("الأجزاء"), z ? Ui.GREEN : Ui.GREEN_LIGHT, z ? -1 : Ui.GREEN);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.13
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Store.p(mainActivity).edit().putBoolean("quran_juz", false).apply();
                mainActivity.showTab(2);
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.14
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Store.p(mainActivity).edit().putBoolean("quran_juz", true).apply();
                mainActivity.showTab(2);
            }
        });
        linearLayout2.addView(button, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(button2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(linearLayout2);
        LinearLayout scrollBody = Ui.scrollBody(mainActivity, linearLayout);
        final int main = Bookmarks.main(mainActivity);
        if (main > 0) {
            Button button3 = Ui.button(mainActivity, L.s("🔖 العودة إلى علامتي: ") + Bookmarks.label(mainActivity, main), Ui.GREEN, -1);
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.15
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    mainActivity.startActivity(new Intent(mainActivity, (Class<?>) ReaderActivity.class).putExtra("page", main));
                }
            });
            scrollBody.addView(button3);
        }
        int i2 = Store.p(mainActivity).getInt("last_page", 0);
        if (i2 > 0) {
            Button button4 = Ui.button(mainActivity, L.s("أكمل القراءة: صفحة ") + Ui.ar(i2), Ui.GOLD, -1);
            button4.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.16
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    mainActivity.startActivity(new Intent(mainActivity, (Class<?>) ReaderActivity.class).putExtra("page", Store.p(mainActivity).getInt("last_page", 1)));
                }
            });
            scrollBody.addView(button4);
        }
        try {
            JSONObject mushaf = Store.mushaf(mainActivity);
            if (!z) {
                JSONArray jSONArray = mushaf.getJSONArray("surahs");
                while (i < jSONArray.length()) {
                    JSONObject jSONObject = jSONArray.getJSONObject(i);
                    i++;
                    scrollBody.addView(row(mainActivity, Ui.ar(i) + ".  " + jSONObject.getString("n"), L.s(jSONObject.getInt("m") == 1 ? "مكية" : "مدنية") + " • " + Ui.ar(jSONObject.getInt("v")) + L.s(" آية"), L.s("ص ") + Ui.ar(jSONObject.getInt("p")), jSONObject.getInt("p")));
                }
            } else {
                JSONArray jSONArray2 = mushaf.getJSONArray("juz");
                while (i < jSONArray2.length()) {
                    int i3 = i + 1;
                    scrollBody.addView(row(mainActivity, L.s("الجزء ") + Ui.ar(i3), "", L.s("ص ") + Ui.ar(jSONArray2.getInt(i)), jSONArray2.getInt(i)));
                    i = i3;
                }
            }
        } catch (Exception unused) {
            scrollBody.addView(Ui.text(mainActivity, L.s("تعذر تحميل بيانات المصحف"), 16, Ui.INK));
        }
        return linearLayout;
    }

    static View row(final MainActivity mainActivity, String str, String str2, String str3, final int i) {
        LinearLayout card = Ui.card(mainActivity);
        card.setOrientation(0);
        card.setGravity(16);
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        linearLayout.addView(Ui.bold(mainActivity, str, 18, Ui.INK));
        if (str2.length() > 0) {
            linearLayout.addView(Ui.text(mainActivity, str2, 13, Ui.MUTED));
        }
        card.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
        card.addView(Ui.text(mainActivity, str3, 15, Ui.GREEN));
        card.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.17
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                mainActivity.startActivity(new Intent(mainActivity, (Class<?>) ReaderActivity.class).putExtra("page", i));
            }
        });
        return card;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static View hisn(final MainActivity mainActivity) {
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        final EditText editText = new EditText(mainActivity);
        editText.setHint(L.s("ابحث في حصن المسلم..."));
        editText.setSingleLine(true);
        editText.setTextSize(17.0f);
        editText.setTextColor(Ui.INK);
        editText.setHintTextColor(Ui.MUTED);
        editText.setBackground(Ui.rounded(Ui.CARD, 14, mainActivity));
        editText.setPadding(Ui.dp(mainActivity, 16), Ui.dp(mainActivity, 12), Ui.dp(mainActivity, 16), Ui.dp(mainActivity, 12));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(Ui.dp(mainActivity, 16), Ui.dp(mainActivity, 12), Ui.dp(mainActivity, 16), 0);
        linearLayout.addView(editText, layoutParams);
        final LinearLayout scrollBody = Ui.scrollBody(mainActivity, linearLayout);
        final Runnable runnable = new Runnable() { // from class: com.hassan.hisn.Tabs.18
            @Override // java.lang.Runnable
            public void run() {
                Tabs.fillHisn(mainActivity, scrollBody, Ui.plain(editText.getText().toString().trim()));
            }
        };
        editText.addTextChangedListener(new TextWatcher() { // from class: com.hassan.hisn.Tabs.19
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                runnable.run();
            }
        });
        runnable.run();
        return linearLayout;
    }

    static void fillHisn(MainActivity a, LinearLayout list, String q) {
        list.removeAllViews();
        JSONArray h = Store.hisn(a);
        if (q.length() == 0) {
            list.addView(Ui.section(a, L.s("الأكثر استخدامًا")));
            int[] top = {26, 27, 28, 24, 14, 0};
            for (int i : top) list.addView(hisnRow(a, h, i, true));
            list.addView(Ui.section(a, L.s("كل الأبواب (") + Ui.ar(h.length()) + ")"));
        }
        int shown = 0;
        for (int i = 0; i < h.length(); i++) {
            try {
                if (q.length() > 0) {
                    JSONObject o = h.getJSONObject(i);
                    boolean hit = Ui.plain(o.getString("t")).contains(q);
                    if (!hit && L.en()) hit = L.title(i, "").toLowerCase().contains(q.toLowerCase());
                    if (!hit) {
                        JSONArray ad = o.getJSONArray("a");
                        for (int k = 0; k < ad.length() && !hit; k++) hit = Ui.plain(ad.getJSONObject(k).getString("x")).contains(q);
                    }
                    if (!hit) continue;
                }
                list.addView(hisnRow(a, h, i, false));
                shown++;
            } catch (Exception ignored) { }
        }
        if (q.length() > 0 && shown == 0) list.addView(Ui.text(a, L.s("لا توجد نتائج"), 17, Ui.MUTED));
    }

    static View hisnRow(final MainActivity mainActivity, JSONArray jSONArray, final int i, boolean z) {
        int i2;
        LinearLayout card = Ui.card(mainActivity);
        card.setOrientation(0);
        card.setGravity(16);
        String str = "";
        try {
            JSONObject jSONObject = jSONArray.getJSONObject(i);
            str = L.title(i, jSONObject.getString("t"));
            i2 = jSONObject.getJSONArray("a").length();
        } catch (Exception unused) {
            i2 = 0;
        }
        if (z) {
            card.setBackground(Ui.rounded(Ui.GREEN_LIGHT, 16, mainActivity));
        }
        card.addView(Ui.bold(mainActivity, str, 17, Ui.INK), new LinearLayout.LayoutParams(0, -2, 1.0f));
        card.addView(Ui.text(mainActivity, Ui.ar(i2), 14, Ui.GREEN));
        card.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.20
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity mainActivity2 = mainActivity;
                mainActivity2.startActivity(ChapterActivity.intent(mainActivity2, i));
            }
        });
        return card;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static View more(MainActivity mainActivity) {
        LinearLayout[] linearLayoutArr = new LinearLayout[1];
        View wrapScroll = wrapScroll(mainActivity, linearLayoutArr);
        LinearLayout linearLayout = linearLayoutArr[0];
        linearLayout.addView(menu(mainActivity, "📜", L.s("الأحاديث (الكتب الستة وغيرها)"), new Intent(mainActivity, (Class<?>) HadithActivity.class)));
        linearLayout.addView(menu(mainActivity, "📚", L.s("تحميل التفاسير للاستخدام بدون إنترنت"), new Intent(mainActivity, (Class<?>) TafsirActivity.class).putExtra("manage", true)));
        linearLayout.addView(menu(mainActivity, "📿", L.s("السبحة"), new Intent(mainActivity, (Class<?>) TasbihActivity.class)));
        linearLayout.addView(menu(mainActivity, "📓", L.s("دفتر الإنجازات"), new Intent(mainActivity, (Class<?>) NotebookActivity.class)));
        linearLayout.addView(menu(mainActivity, "🧪", L.s("اختبار الأصوات والتنبيهات"), new Intent(mainActivity, (Class<?>) TestActivity.class)));
        linearLayout.addView(menu(mainActivity, "🧭", L.s("اتجاه القبلة"), new Intent(mainActivity, (Class<?>) QiblaActivity.class)));
        linearLayout.addView(menu(mainActivity, "🔒", L.s("قفل الصلاة"), new Intent(mainActivity, (Class<?>) SettingsActivity.class).putExtra("scroll", "lock")));
        linearLayout.addView(menu(mainActivity, "⚙", L.s("الإعدادات (الأذان، الإقامة، الإشعارات)"), new Intent(mainActivity, (Class<?>) SettingsActivity.class)));
        linearLayout.addView(menu(mainActivity, "📤", L.s("مشاركة التطبيق"), shareIntent()));
        linearLayout.addView(menu(mainActivity, "ℹ", L.s("عن التطبيق والمصادر"), new Intent(mainActivity, (Class<?>) AboutActivity.class)));
        linearLayout.addView(menu(mainActivity, "🛡", L.s("سياسة الخصوصية"), new Intent(mainActivity, (Class<?>) AboutActivity.class).putExtra("privacy", true)));
        TextView text = Ui.text(mainActivity, L.s("حصن المسلم • الإصدار ٤.٣\nمجاني بالكامل، بنية صدقة جارية"), 13, Ui.MUTED);
        text.setGravity(17);
        text.setPadding(0, Ui.dp(mainActivity, 24), 0, 0);
        linearLayout.addView(text);
        return wrapScroll;
    }

    static Intent shareIntent() {
        String str;
        if (L.en()) {
            str = "I recommend Hisn al-Muslim: a completely free Islamic app with the Madinah Mushaf, tafsir, hadith, adhan and iqama, daily adhkar and a prayer lock. It has no ads and no accounts, made as sadaqah jariyah.";
        } else {
            str = "أنصحكم بتطبيق حصن المسلم: تطبيق إسلامي مجاني بالكامل فيه المصحف (مصحف المدينة) والتفسير والأحاديث والأذان والإقامة وأذكار اليوم وقفل الصلاة، بدون إعلانات ولا حسابات، صدقة جارية.";
        }
        Intent send = new Intent("android.intent.action.SEND");
        send.setType("application/vnd.android.package-archive");
        send.putExtra("android.intent.extra.STREAM", ApkProvider.URI);
        send.putExtra("android.intent.extra.TEXT", str);
        send.putExtra("android.intent.extra.SUBJECT", L.s("حصن المسلم"));
        send.setClipData(android.content.ClipData.newRawUri("", ApkProvider.URI));
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return Intent.createChooser(send, L.s("مشاركة حصن المسلم"));
    }

    static View menu(final MainActivity mainActivity, String str, String str2, final Intent intent) {
        LinearLayout card = Ui.card(mainActivity);
        card.setOrientation(0);
        card.setGravity(16);
        TextView text = Ui.text(mainActivity, str, 24, Ui.GREEN);
        text.setPadding(0, 0, Ui.dp(mainActivity, 14), 0);
        card.addView(text);
        card.addView(Ui.bold(mainActivity, str2, 17, Ui.INK), new LinearLayout.LayoutParams(0, -2, 1.0f));
        card.addView(Ui.text(mainActivity, L.en() ? "›" : "‹", 24, Ui.MUTED));
        card.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.Tabs.21
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                mainActivity.startActivity(intent);
            }
        });
        return card;
    }
}
