package com.hassan.hisn;

import android.content.Context;
import android.util.JsonReader;
import android.util.JsonToken;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class HadithStore {
    static final String BASE = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/";
    static final String[][] COLS = {new String[]{"ara-bukhari", L.s("صحيح البخاري"), "9"}, new String[]{"ara-muslim", L.s("صحيح مسلم"), "8"}, new String[]{"ara-abudawud", L.s("سنن أبي داود"), "6"}, new String[]{"ara-tirmidhi", L.s("جامع الترمذي"), "6"}, new String[]{"ara-nasai", L.s("سنن النسائي"), "6"}, new String[]{"ara-ibnmajah", L.s("سنن ابن ماجه"), "4"}, new String[]{"ara-malik", L.s("موطأ مالك"), "2"}, new String[]{"ara-nawawi", L.s("الأربعون النووية"), "0.05"}, new String[]{"ara-qudsi", L.s("الأحاديث القدسية (الأربعون)"), "0.05"}, new String[]{"ara-dehlawi", L.s("الأربعون الدهلوية"), "0.05"}};

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean sahihain(String str) {
        return str.equals("ara-bukhari") || str.equals("ara-muslim");
    }

    static File dir(Context context, String str) {
        File file = new File(new File(context.getFilesDir(), "hadith"), str);
        file.mkdirs();
        return file;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean has(Context context, String str) {
        return new File(dir(context, str), "index.json").length() > 5;
    }

    static String read(File file) throws Exception {
        return Store.readFile(file);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONObject index(Context context, String str) {
        try {
            return new JSONObject(read(new File(dir(context, str), "index.json")));
        } catch (Exception unused) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONArray section(Context context, String str, int i) {
        try {
            return new JSONArray(read(new File(dir(context, str), "s" + i + ".json")));
        } catch (Exception unused) {
            return new JSONArray();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean download(Context context, String str) {
        String[] strArr = {".min.json", ".json"};
        for (int i = 0; i < 2; i++) {
            try {
                if (download1(context, str, BASE + str + strArr[i])) {
                    return true;
                }
            } catch (Exception unused) {
            }
        }
        return false;
    }

    static boolean download1(Context context, String str, String str2) throws Exception {
        TreeMap treeMap;
        TreeMap treeMap2;
        TreeMap treeMap3;
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str2).openConnection();
        httpURLConnection.setConnectTimeout(20000);
        httpURLConnection.setReadTimeout(60000);
        int i = 0;
        if (httpURLConnection.getResponseCode() != 200) {
            httpURLConnection.disconnect();
            return false;
        }
        JsonReader jsonReader = new JsonReader(new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream(), "UTF-8"), 65536));
        TreeMap treeMap4 = new TreeMap();
        TreeMap treeMap5 = new TreeMap();
        jsonReader.beginObject();
        Object obj = str;
        int i2 = 0;
        while (jsonReader.hasNext()) {
            String nextName = jsonReader.nextName();
            if (nextName.equals("metadata")) {
                jsonReader.beginObject();
                while (jsonReader.hasNext()) {
                    String nextName2 = jsonReader.nextName();
                    if (nextName2.equals("name") && jsonReader.peek() == JsonToken.STRING) {
                        obj = jsonReader.nextString();
                    } else if (nextName2.equals("sections") && jsonReader.peek() == JsonToken.BEGIN_OBJECT) {
                        jsonReader.beginObject();
                        while (jsonReader.hasNext()) {
                            try {
                                treeMap4.put(Integer.valueOf(Integer.parseInt(jsonReader.nextName())), jsonReader.peek() == JsonToken.STRING ? jsonReader.nextString() : "");
                            } catch (Exception unused) {
                            }
                        }
                        jsonReader.endObject();
                    } else {
                        jsonReader.skipValue();
                    }
                }
                jsonReader.endObject();
                treeMap = treeMap4;
            } else if (nextName.equals("hadiths")) {
                jsonReader.beginArray();
                while (jsonReader.hasNext()) {
                    JSONArray jSONArray = new JSONArray();
                    jsonReader.beginObject();
                    int i3 = i;
                    String str3 = "";
                    String str4 = str3;
                    while (jsonReader.hasNext()) {
                        String nextName3 = jsonReader.nextName();
                        if (nextName3.equals("arabicnumber") || nextName3.equals("hadithnumber")) {
                            treeMap2 = treeMap4;
                            if (jsonReader.peek() == JsonToken.NULL) {
                                jsonReader.nextNull();
                            } else {
                                String nextString = jsonReader.nextString();
                                if (str3.isEmpty() || nextName3.equals("hadithnumber")) {
                                    str3 = nextString;
                                }
                            }
                        } else if (nextName3.equals("text")) {
                            str4 = jsonReader.nextString();
                            treeMap2 = treeMap4;
                        } else if (nextName3.equals("grades")) {
                            jsonReader.beginArray();
                            while (jsonReader.hasNext()) {
                                jsonReader.beginObject();
                                String str5 = "";
                                String str6 = str5;
                                while (jsonReader.hasNext()) {
                                    String nextName4 = jsonReader.nextName();
                                    if (nextName4.equals("name")) {
                                        str5 = jsonReader.nextString();
                                        treeMap3 = treeMap4;
                                    } else {
                                        treeMap3 = treeMap4;
                                        if (nextName4.equals("grade")) {
                                            str6 = jsonReader.nextString();
                                        } else {
                                            jsonReader.skipValue();
                                        }
                                    }
                                    treeMap4 = treeMap3;
                                }
                                jsonReader.endObject();
                                jSONArray.put(new JSONArray().put(str5).put(str6));
                                treeMap4 = treeMap4;
                            }
                            treeMap2 = treeMap4;
                            jsonReader.endArray();
                        } else {
                            treeMap2 = treeMap4;
                            if (nextName3.equals("reference")) {
                                jsonReader.beginObject();
                                while (jsonReader.hasNext()) {
                                    if (jsonReader.nextName().equals("book")) {
                                        try {
                                            i3 = Integer.parseInt(jsonReader.nextString());
                                        } catch (Exception unused2) {
                                            i3 = 0;
                                        }
                                    } else {
                                        jsonReader.skipValue();
                                    }
                                }
                                jsonReader.endObject();
                            } else {
                                jsonReader.skipValue();
                            }
                        }
                        treeMap4 = treeMap2;
                    }
                    TreeMap treeMap6 = treeMap4;
                    jsonReader.endObject();
                    JSONArray jSONArray2 = (JSONArray) treeMap5.get(Integer.valueOf(i3));
                    if (jSONArray2 == null) {
                        jSONArray2 = new JSONArray();
                        treeMap5.put(Integer.valueOf(i3), jSONArray2);
                    }
                    JSONObject jSONObject = new JSONObject();
                    jSONObject.put("n", str3);
                    jSONObject.put("t", str4.replace("\u200f", ""));
                    if (jSONArray.length() > 0) {
                        jSONObject.put("g", jSONArray);
                    }
                    jSONArray2.put(jSONObject);
                    i2++;
                    treeMap4 = treeMap6;
                    i = 0;
                }
                treeMap = treeMap4;
                jsonReader.endArray();
            } else {
                treeMap = treeMap4;
                jsonReader.skipValue();
            }
            treeMap4 = treeMap;
            i = 0;
        }
        TreeMap treeMap7 = treeMap4;
        jsonReader.endObject();
        jsonReader.close();
        httpURLConnection.disconnect();
        if (i2 == 0) {
            return false;
        }
        File dir = dir(context, str);
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("name", obj);
        jSONObject2.put("total", i2);
        JSONObject jSONObject3 = new JSONObject();
        for (Object entryObj : treeMap5.entrySet()) { Map.Entry entry = (Map.Entry) entryObj;
            JSONObject jSONObject4 = new JSONObject();
            TreeMap treeMap8 = treeMap7;
            jSONObject4.put("n", treeMap8.containsKey(entry.getKey()) ? treeMap8.get(entry.getKey()) : "");
            jSONObject4.put("c", ((JSONArray) entry.getValue()).length());
            jSONObject3.put(String.valueOf(entry.getKey()), jSONObject4);
            write(new File(dir, "s" + entry.getKey() + ".json"), ((JSONArray) entry.getValue()).toString());
            treeMap7 = treeMap8;
        }
        jSONObject2.put("secs", jSONObject3);
        write(new File(dir, "index.json"), jSONObject2.toString());
        return true;
    }

    static void write(File file, String str) throws Exception {
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        fileOutputStream.write(str.getBytes("UTF-8"));
        fileOutputStream.close();
    }

    static String norm(String str) {
        return str.replaceAll("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]", "").replace((char) 1571, (char) 1575).replace((char) 1573, (char) 1575).replace((char) 1570, (char) 1575).replace((char) 1649, (char) 1575).replace((char) 1577, (char) 1607).replace((char) 1609, (char) 1610).trim();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static List<Object[]> search(Context context, String str, int i) {
        JSONObject index;
        JSONObject optJSONObject;
        ArrayList arrayList = new ArrayList();
        String norm = norm(str);
        if (norm.length() < 2) {
            return arrayList;
        }
        for (String[] strArr : COLS) {
            if (has(context, strArr[0]) && (index = index(context, strArr[0])) != null && (optJSONObject = index.optJSONObject("secs")) != null) {
                Iterator<String> keys = optJSONObject.keys();
                ArrayList arrayList2 = new ArrayList();
                while (keys.hasNext()) {
                    arrayList2.add(Integer.valueOf(Integer.parseInt(keys.next())));
                }
                Collections.sort(arrayList2);
                Iterator it = arrayList2.iterator();
                while (it.hasNext()) {
                    int intValue = ((Integer) it.next()).intValue();
                    JSONArray section = section(context, strArr[0], intValue);
                    for (int i2 = 0; i2 < section.length(); i2++) {
                        JSONObject optJSONObject2 = section.optJSONObject(i2);
                        if (optJSONObject2 != null && norm(optJSONObject2.optString("t")).contains(norm)) {
                            arrayList.add(new Object[]{strArr[0], strArr[1], Integer.valueOf(intValue), optJSONObject2});
                            if (arrayList.size() >= i) {
                                return arrayList;
                            }
                        }
                    }
                }
            }
        }
        return arrayList;
    }
}
