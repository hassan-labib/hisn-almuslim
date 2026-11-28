package com.hassan.hisn;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONObject;

public class AlarmReceiver extends BroadcastReceiver {
    static final String[] AR5 = {"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};
    @Override
    public void onReceive(Context c, Intent in) {
        String kind = in.getStringExtra("kind");
        int code = in.getIntExtra("code", 0);
        if (kind == null) return;
        try {
            switch (kind) {
                case "prayer": {
                    int i = code - 1;
                    boolean jum = i == 1 && Daily.friday();
                    String name = jum ? L.s("الجمعة") : Scheduler.PRAYER_AR[i];
                    if (jum && Store.p(c).getBoolean("jumuah_second", true))
                        Scheduler.set(c, System.currentTimeMillis() + Math.max(5, Store.p(c).getInt("jumuah_gap", 15)) * 60000L, 15, "adhan2");
                    Scheduler.scheduleIqama(c, i, System.currentTimeMillis());
                    boolean played = false;
                    if (Store.p(c).getBoolean("adhan_on", true) && Store.p(c).getBoolean("adhan_" + i, true)
                            && !"off".equals(Store.p(c).getString("voice", "makkah"))) {
                        played = AdhanService.start(c, i, jum ? 1 : 0);
                    }
                    if (!played) {
                        Scheduler.notify(c, 100 + code, Scheduler.CH_PRAYER, L.s("حان الآن موعد صلاة ") + name, L.s("قم إلى الصلاة، تقبل الله منك"), new Intent(c, MainActivity.class));
                        AdhanService.postAfterAdhan(c, i);
                        if (VoiceSay.enabled(c)) VoiceSay.say(c, "now_" + i, "حان الآن موعد صلاة " + (jum ? "الجمعة" : AR5[i]), goAsync());
                    }
                    LockController.onPrayerTime(c, name);
                    break;
                }
                case "adhan2": {
                    boolean on = Store.p(c).getBoolean("adhan_on", true) && Store.p(c).getBoolean("adhan_1", true) && !"off".equals(Store.p(c).getString("voice", "makkah"));
                    boolean ok = on && AdhanService.start(c, 1, 2);
                    if (!ok) {
                        Scheduler.notify(c, 115, Scheduler.CH_PRAYER, L.s("الأذان الثاني للجمعة"), L.s("قم إلى صلاة الجمعة، تقبل الله منك"), new Intent(c, MainActivity.class));
                        AdhanService.postAfterAdhan(c, 1, 2);
                    }
                    break;
                }
                case "kahf":
                    Scheduler.notify(c, 116, Scheduler.CH_ADHKAR, L.s("يوم الجمعة"), L.s("لا تنس قراءة سورة الكهف"), new Intent(c, ReaderActivity.class).putExtra("page", 293));
                    break;
                case "wird": {
                    int have = Daily.wirdCount(c), need = Daily.wirdTarget(c);
                    if (have < need)
                        Scheduler.notify(c, 117, Scheduler.CH_ADHKAR, L.s("ورد القرآن اليوم"), L.s("قرأت ") + Ui.ar(have) + L.s(" من ") + Ui.ar(need) + L.s(" صفحات. وللزيادة بابٌ مفتوح دائمًا."),
                                new Intent(c, ReaderActivity.class).putExtra("page", Store.p(c).getInt("last_page", 1)));
                    break;
                }
                case "iqama": {
                    int i = code - 31;
                    Scheduler.notify(c, 140, Scheduler.CH_IQAMA, L.s("أُقيمت الصلاة"), L.s("حان وقت إقامة صلاة ") + Scheduler.PRAYER_AR[i], new Intent(c, MainActivity.class));
                    ((android.app.NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(AdhanService.NOTIF_IQAMA);
                    break;
                }
                case "pre": {
                    int i = code - 41;
                    int m = Math.max(1, Store.p(c).getInt("pre_min_" + i, Store.p(c).getInt("pre_min", 5)));
                    boolean jp = i == 1 && Daily.friday();
                    Scheduler.notify(c, 150 + i, Scheduler.CH_PRAYER, L.s("اقتربت صلاة ") + (jp ? L.s("الجمعة") : Scheduler.PRAYER_AR[i]),
                            L.s("بقي على الأذان ") + Ui.ar(m) + L.s(" دقائق، تجهّز للصلاة"), new Intent(c, MainActivity.class));
                    if (VoiceSay.enabled(c)) VoiceSay.say(c, jp ? "pre_jumuah" : "pre_" + i, "اقتربت صلاة " + (jp ? "الجمعة" : AR5[i]), goAsync());
                    break;
                }
                case "qiyam":
                    Scheduler.notify(c, 160, Scheduler.CH_ADHKAR, L.s("قيام الليل"), L.s("صلاة القيام أفادكم الله"), new Intent(c, MainActivity.class));
                    if (VoiceSay.enabled(c)) VoiceSay.say(c, "qiyam", "صلاة القيام أفادكم الله", goAsync());
                    break;
                case "morning":
                    Scheduler.notify(c, 111, Scheduler.CH_ADHKAR, L.s("أذكار الصباح"), L.s("حان وقت أذكار الصباح"), ChapterActivity.intent(c, 26));
                    break;
                case "evening":
                    Scheduler.notify(c, 112, Scheduler.CH_ADHKAR, L.s("أذكار المساء"), L.s("حان وقت أذكار المساء"), ChapterActivity.intent(c, 27));
                    break;
                case "sleep":
                    Scheduler.notify(c, 113, Scheduler.CH_ADHKAR, L.s("أذكار النوم"), L.s("لا تنس أذكار النوم"), ChapterActivity.intent(c, 28));
                    break;
                case "overlay": {
                    String[] pool = Dhikr.SHORT;
                    String d = pool[new Random().nextInt(pool.length)];
                    if (!OverlayPopup.show(c, d, L.s("ذكر الساعة"))) {
                        android.os.PowerManager pm = (android.os.PowerManager) c.getSystemService(Context.POWER_SERVICE);
                        if (pm == null || pm.isInteractive()) Scheduler.notify(c, 121, Scheduler.CH_ADHKAR, L.s("ذكر الساعة"), d, new Intent(c, MainActivity.class));
                    }
                    break;
                }
                case "periodic": {
                    String[] pool = Dhikr.SHORT;
                    Scheduler.notify(c, 120, Scheduler.CH_ADHKAR, L.s("ذكّر نفسك"), pool[new Random().nextInt(pool.length)], new Intent(c, MainActivity.class));
                    Scheduler.scheduleAll(c, true);
                    return;
                }
                default:
            }
        } catch (Exception ignored) { }
        Scheduler.scheduleAll(c, false);
    }
}
