package com.hassan.hisn;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class Store {
    public static final double CAIRO_LAT = 30.0444d;
    public static final double CAIRO_LNG = 31.2357d;
    public static final int[] IQAMA_DEFAULT = {20, 15, 15, 10, 15};
    static JSONArray hisnCache;
    static JSONObject mushafCache;

    public static String readFile(File file) throws Exception {
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[65536];
            while (true) {
                int read = fileInputStream.read(bArr);
                if (read <= 0) {
                    String byteArrayOutputStream2 = byteArrayOutputStream.toString("UTF-8");
                    fileInputStream.close();
                    return byteArrayOutputStream2;
                }
                byteArrayOutputStream.write(bArr, 0, read);
            }
        } catch (Throwable th) {
            try {
                fileInputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static SharedPreferences p(Context context) {
        return context.getSharedPreferences("hisn", 0);
    }

    public static String asset(Context context, String str) {
        try {
            InputStream open = context.getAssets().open(str);
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] bArr = new byte[65536];
                while (true) {
                    int read = open.read(bArr);
                    if (read <= 0) {
                        break;
                    }
                    byteArrayOutputStream.write(bArr, 0, read);
                }
                String byteArrayOutputStream2 = byteArrayOutputStream.toString("UTF-8");
                if (open != null) {
                    open.close();
                }
                return byteArrayOutputStream2;
            } finally {
            }
        } catch (Exception unused) {
            return null;
        }
    }

    public static synchronized JSONObject mushaf(Context context) {
        JSONObject jSONObject;
        synchronized (Store.class) {
            if (mushafCache == null) {
                try {
                    mushafCache = new JSONObject(asset(context, "mushaf.json"));
                } catch (Exception unused) {
                    mushafCache = new JSONObject();
                }
            }
            jSONObject = mushafCache;
        }
        return jSONObject;
    }

    public static synchronized JSONArray hisn(Context context) {
        JSONArray jSONArray;
        synchronized (Store.class) {
            if (hisnCache == null) {
                try {
                    hisnCache = new JSONArray(asset(context, "hisn.json"));
                } catch (Exception unused) {
                    hisnCache = new JSONArray();
                }
            }
            jSONArray = hisnCache;
        }
        return jSONArray;
    }

    public static boolean hasSavedLocation(Context context) {
        return p(context).contains("lat");
    }

    public static double[] latLng(Context context) {
        SharedPreferences p = p(context);
        try {
            LocationManager locationManager = (LocationManager) context.getSystemService("location");
            Iterator<String> it = locationManager.getProviders(true).iterator();
            Location location = null;
            while (it.hasNext()) {
                Location lastKnownLocation = locationManager.getLastKnownLocation(it.next());
                if (lastKnownLocation != null && (location == null || lastKnownLocation.getTime() > location.getTime())) {
                    location = lastKnownLocation;
                }
            }
            if (location != null) {
                p.edit().putFloat("lat", (float) location.getLatitude()).putFloat("lng", (float) location.getLongitude()).apply();
                return new double[]{location.getLatitude(), location.getLongitude()};
            }
        } catch (RuntimeException unused) {
        }
        return p.contains("lat") ? new double[]{p.getFloat("lat", 0.0f), p.getFloat("lng", 0.0f)} : new double[]{30.0444d, 31.2357d};
    }

    public static void refreshLocation(final Context context, final Runnable runnable) {
        String str = "network";
        try {
            LocationManager locationManager = (LocationManager) context.getSystemService("location");
            if (!locationManager.isProviderEnabled("network")) {
                str = "gps";
            }
            locationManager.requestSingleUpdate(str, new LocationListener() { // from class: com.hassan.hisn.Store.1
                @Override // android.location.LocationListener
                public void onProviderDisabled(String str2) {
                }

                @Override // android.location.LocationListener
                public void onProviderEnabled(String str2) {
                }

                @Override // android.location.LocationListener
                public void onStatusChanged(String str2, int i, Bundle bundle) {
                }

                @Override // android.location.LocationListener
                public void onLocationChanged(Location location) {
                    Store.p(context).edit().putFloat("lat", (float) location.getLatitude()).putFloat("lng", (float) location.getLongitude()).apply();
                    Scheduler.scheduleAll(context, true);
                    Runnable runnable2 = runnable;
                    if (runnable2 != null) {
                        runnable2.run();
                    }
                }
            }, Looper.getMainLooper());
        } catch (Exception unused) {
            if (runnable != null) {
                runnable.run();
            }
        }
    }

    public static int method(Context context) {
        return p(context).getInt("method", 0);
    }

    public static boolean hanafi(Context context) {
        return p(context).getBoolean("hanafi", false);
    }

    public static long[] today(Context context) {
        double[] latLng = latLng(context);
        return PrayerTimes.millis(latLng[0], latLng[1], Calendar.getInstance(), method(context), hanafi(context));
    }

    public static int iqamaMinutes(Context context, int i) {
        return p(context).getInt("iqama_" + i, IQAMA_DEFAULT[i]);
    }
}
