package com.hassan.hisn;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class TafsirStore {
    static final String BASE = "https://api.quran.com/api/v4/tafsirs/";
    static JSONObject ayat;
    static final int[] IDS = {16, 91, 14};
    static final String[] NAMES = {L.s("التفسير الميسر"), L.s("تفسير السعدي"), L.s("تفسير ابن كثير")};
    static final String[] AUTHORS = {L.s("مجمع الملك فهد لطباعة المصحف الشريف"), L.s("عبد الرحمن بن ناصر السعدي"), L.s("إسماعيل بن عمر بن كثير")};

    /* JADX INFO: Access modifiers changed from: package-private */
    public static synchronized String ayahText(Context context, String str) {
        String optString;
        synchronized (TafsirStore.class) {
            if (ayat == null) {
                try {
                    ayat = new JSONObject(Store.asset(context, "ayat.json"));
                } catch (Exception unused) {
                    ayat = new JSONObject();
                }
            }
            optString = ayat.optString(str, "");
        }
        return optString;
    }

    static File file(Context context, int i, int i2) {
        File file = new File(context.getFilesDir(), "tafsir");
        if (!file.exists()) {
            file.mkdirs();
        }
        return new File(file, i + "_" + i2 + ".json");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean cached(Context context, int i, int i2) {
        return file(context, i, i2).length() > 10;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static int cachedCount(Context context, int i) {
        int i2 = 0;
        for (int i3 = 1; i3 <= 114; i3++) {
            if (cached(context, i, i3)) {
                i2++;
            }
        }
        return i2;
    }

    static String http(String str) throws Exception {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        try {
            httpURLConnection.setConnectTimeout(15000);
            httpURLConnection.setReadTimeout(40000);
            if (httpURLConnection.getResponseCode() != 200) {
                throw new Exception("http " + httpURLConnection.getResponseCode());
            }
            InputStream inputStream = httpURLConnection.getInputStream();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[16384];
            while (true) {
                int read = inputStream.read(bArr);
                if (read <= 0) {
                    return byteArrayOutputStream.toString("UTF-8");
                }
                byteArrayOutputStream.write(bArr, 0, read);
            }
        } finally {
            httpURLConnection.disconnect();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean fetchSurah(Context context, int i, int i2) {
        int i3 = 1;
        if (cached(context, i, i2)) {
            return true;
        }
        try {
            JSONObject jSONObject = new JSONObject();
            while (i3 > 0) {
                JSONObject jSONObject2 = new JSONObject(http(BASE + i + "/by_chapter/" + i2 + "?per_page=300&page=" + i3));
                JSONArray jSONArray = jSONObject2.getJSONArray("tafsirs");
                for (int i4 = 0; i4 < jSONArray.length(); i4++) {
                    JSONObject jSONObject3 = jSONArray.getJSONObject(i4);
                    jSONObject.put(jSONObject3.getString("verse_key"), jSONObject3.getString("text"));
                }
                JSONObject optJSONObject = jSONObject2.optJSONObject("pagination");
                i3 = (optJSONObject == null || optJSONObject.isNull("next_page")) ? 0 : optJSONObject.getInt("next_page");
            }
            if (jSONObject.length() == 0) {
                return false;
            }
            File file = file(context, i, i2);
            File file2 = new File(file.getParentFile(), file.getName() + ".tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            fileOutputStream.write(jSONObject.toString().getBytes("UTF-8"));
            fileOutputStream.close();
            return file2.renameTo(file);
        } catch (Throwable unused) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String get(Context context, int i, int i2, int i3, String[] strArr) {
        try {
            JSONObject jSONObject = new JSONObject(Store.readFile(file(context, i, i2)));
            for (int i4 = i3; i4 >= 1; i4--) {
                String optString = jSONObject.optString(i2 + ":" + i4, "");
                if (optString.trim().length() > 0) {
                    if (i4 != i3 && strArr != null) {
                        strArr[0] = L.s("هذا الشرح من الكتاب يشمل الآيات من ") + Ui.ar(i4) + L.s(" إلى ") + Ui.ar(i3) + L.s(" (تفسير مجمل).");
                    }
                    return optString;
                }
            }
            return null;
        } catch (Throwable unused) {
            return null;
        }
    }
}
