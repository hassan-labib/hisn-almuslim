package com.hassan.hisn;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Calendar;
import java.util.Locale;
import org.json.JSONObject;
import java.util.HashSet;
import java.util.Set;

/** Daily counters: Quran wird (pages opened today) and salawat on the Prophet. */
public class Daily {
    static String day() {
        Calendar c = Calendar.getInstance();
        return c.get(Calendar.YEAR) + "-" + c.get(Calendar.DAY_OF_YEAR);
    }

    static String dayKey(int ago) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -ago);
        return String.format(Locale.US, "%04d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    /** Achievements notebook: counts per day (q pages, s salawat, t tasbih taps, a adhkar chapters finished, p0..p4 prayers ticked). */
    public static JSONObject get(Context c, int ago) {
        try { return new JSONObject(Store.p(c).getString("ach_" + dayKey(ago), "{}")); } catch (Exception e) { return new JSONObject(); }
    }

    public static void log(Context c, String key, int n) {
        try {
            JSONObject o = get(c, 0);
            o.put(key, Math.max(0, o.optInt(key) + n));
            Store.p(c).edit().putString("ach_" + dayKey(0), o.toString()).apply();
        } catch (Exception ignored) { }
    }

    public static boolean prayerDone(Context c, int i) { return get(c, 0).optInt("p" + i) > 0; }

    public static void togglePrayer(Context c, int i) {
        try {
            JSONObject o = get(c, 0);
            o.put("p" + i, o.optInt("p" + i) > 0 ? 0 : 1);
            Store.p(c).edit().putString("ach_" + dayKey(0), o.toString()).apply();
        } catch (Exception ignored) { }
    }

    /** Marks a prayer as done by its displayed name (Friday counts as Dhuhr). Never un-ticks. */
    public static void markPrayerNamed(Context c, String name) {
        if (name == null) return;
        String[] ar = {"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};
        int idx = -1;
        for (int i = 0; i < 5; i++) if (name.equals(Scheduler.PRAYER_AR[i]) || name.equals(ar[i])) idx = i;
        if (idx < 0 && (name.equals("الجمعة") || name.equals(L.s("الجمعة")))) idx = 1;
        if (idx < 0 || prayerDone(c, idx)) return;
        togglePrayer(c, idx);
    }

    public static boolean friday() { return Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY; }

    static Set<String> pages(Context c) {
        SharedPreferences p = Store.p(c);
        Set<String> s = new HashSet<>();
        if (!day().equals(p.getString("wird_day", ""))) return s;
        for (String x : p.getString("wird_pages_seen", "").split(",")) if (x.length() > 0) s.add(x);
        return s;
    }

    /** Called when a Mushaf page is shown. Counts each page once a day. There is no upper limit. */
    public static void wirdVisit(Context c, int page) {
        Set<String> s = pages(c);
        if (s.add(String.valueOf(page))) {
            StringBuilder sb = new StringBuilder();
            for (String x : s) { if (sb.length() > 0) sb.append(','); sb.append(x); }
            Store.p(c).edit().putString("wird_day", day()).putString("wird_pages_seen", sb.toString()).apply();
            log(c, "q", 1);
        }
    }

    public static int wirdCount(Context c) { return pages(c).size(); }

    /** Minimum pages per day. Users can read more; this is never a cap. */
    public static int wirdTarget(Context c) { return Math.max(5, Store.p(c).getInt("wird_pages", 5)); }

    public static int salawatTarget() { return friday() ? 1000 : 500; }

    public static int salawatCount(Context c) {
        SharedPreferences p = Store.p(c);
        return day().equals(p.getString("salawat_day", "")) ? p.getInt("salawat_count", 0) : 0;
    }

    /** Lifetime salawat. First call adds up everything already logged in the notebook. */
    public static long salawatTotal(Context c) {
        SharedPreferences p = Store.p(c);
        if (p.contains("sal_total")) return p.getLong("sal_total", 0L);
        long sum = 0;
        for (java.util.Map.Entry<String, ?> e : p.getAll().entrySet()) {
            if (e.getKey().startsWith("ach_") && e.getValue() instanceof String) {
                try { sum += new JSONObject((String) e.getValue()).optInt("s"); } catch (Exception ignored) { }
            }
        }
        p.edit().putLong("sal_total", sum).apply();
        return sum;
    }

    public static void salawatAdd(Context c, int n) {
        long before = salawatTotal(c);
        int dayBefore = salawatCount(c);
        long after = before + n;
        SharedPreferences p = Store.p(c);
        p.edit().putString("salawat_day", day()).putInt("salawat_count", dayBefore + n).putLong("sal_total", after).apply();
        log(c, "s", n);
        int tier = 0;
        if (before < 1000000L && after >= 1000000L) tier = 3;
        else if (before < 100000L && after >= 100000L) tier = 2;
        else if ((dayBefore < 1000 && dayBefore + n >= 1000) || (before < 1000L && after >= 1000L)) tier = 1;
        if (tier > 0) p.edit().putInt("sal_pending_tier", Math.max(tier, p.getInt("sal_pending_tier", 0))).apply();
    }

    /** Returns the celebration level (1, 2 or 3) reached since the last call, or 0. */
    public static int takeCelebration(Context c) {
        SharedPreferences p = Store.p(c);
        int t = p.getInt("sal_pending_tier", 0);
        if (t > 0) p.edit().remove("sal_pending_tier").apply();
        return t;
    }
}
