package com.hassan.hisn;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Random;

/** Joyful full-screen celebration for salawat milestones: 1 = 1,000, 2 = 100,000, 3 = 1,000,000. */
public class Celebration {
    static final int[] COLORS = {0xFFD9A93E, 0xFFFFFFFF, 0xFF2BB673, 0xFFFF6B6B, 0xFF4DA8FF, 0xFFFFD166, 0xFFB388FF};

    static class Burst extends View {
        final int tier;
        final Random r = new Random();
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final int n;
        final float[] x, y, vx, vy, size, rot, vr;
        final int[] col;
        final boolean[] star;
        final Handler h = new Handler(Looper.getMainLooper());
        boolean running = true;
        long last = System.nanoTime(), born = last;
        int w, hgt;
        // fireworks (tier 3)
        float[] fx = new float[40], fy = new float[40], fvx = new float[40], fvy = new float[40], flife = new float[40];
        int[] fcol = new int[40];
        float nextFire = 0.3f;

        Burst(Context c, int tier) {
            super(c);
            this.tier = tier;
            n = tier == 1 ? 90 : tier == 2 ? 160 : 240;
            x = new float[n]; y = new float[n]; vx = new float[n]; vy = new float[n];
            size = new float[n]; rot = new float[n]; vr = new float[n]; col = new int[n]; star = new boolean[n];
        }

        void spawn(int i, boolean initial) {
            x[i] = r.nextFloat() * Math.max(1, w);
            y[i] = initial ? -r.nextFloat() * hgt : -20 - r.nextFloat() * 200;
            vx[i] = (r.nextFloat() - 0.5f) * 120;
            vy[i] = 180 + r.nextFloat() * 320;
            size[i] = 8 + r.nextFloat() * (tier == 1 ? 14 : 20);
            rot[i] = r.nextFloat() * 360;
            vr[i] = (r.nextFloat() - 0.5f) * 400;
            col[i] = COLORS[r.nextInt(COLORS.length)];
            star[i] = tier >= 2 && r.nextInt(3) == 0;
        }

        @Override protected void onSizeChanged(int a, int b, int c, int d) {
            w = a; hgt = b;
            for (int i = 0; i < n; i++) spawn(i, true);
            h.post(tick);
        }

        final Runnable tick = new Runnable() {
            public void run() {
                if (!running) return;
                long now = System.nanoTime();
                float dt = Math.min(0.05f, (now - last) / 1e9f);
                last = now;
                float age = (now - born) / 1e9f;
                for (int i = 0; i < n; i++) {
                    x[i] += vx[i] * dt; y[i] += vy[i] * dt; rot[i] += vr[i] * dt;
                    if (y[i] > hgt + 30) {
                        // tier 1 stops after a few seconds; higher tiers keep raining
                        if (tier == 1 && age > 5f) { y[i] = hgt + 1000; vy[i] = 0; } else spawn(i, false);
                    }
                }
                if (tier == 3) {
                    nextFire -= dt;
                    if (nextFire <= 0) { fire(); nextFire = 0.5f + r.nextFloat() * 0.6f; }
                    for (int i = 0; i < fx.length; i++) if (flife[i] > 0) {
                        fx[i] += fvx[i] * dt; fy[i] += fvy[i] * dt; fvy[i] += 180 * dt; flife[i] -= dt;
                    }
                }
                invalidate();
                h.postDelayed(this, 16);
            }
        };

        void fire() {
            float cx = w * (0.15f + r.nextFloat() * 0.7f), cy = hgt * (0.15f + r.nextFloat() * 0.4f);
            int c = COLORS[r.nextInt(COLORS.length)];
            int k = 0;
            for (int i = 0; i < fx.length && k < 28; i++) if (flife[i] <= 0) {
                double a = r.nextDouble() * Math.PI * 2;
                float sp = 120 + r.nextFloat() * 220;
                fx[i] = cx; fy[i] = cy; fvx[i] = (float) Math.cos(a) * sp; fvy[i] = (float) Math.sin(a) * sp;
                flife[i] = 1.1f + r.nextFloat() * 0.6f; fcol[i] = c; k++;
            }
        }

        void drawStar(Canvas c, float cx, float cy, float rad) {
            android.graphics.Path p = new android.graphics.Path();
            for (int i = 0; i < 10; i++) {
                double a = Math.PI / 5 * i - Math.PI / 2;
                float rr = i % 2 == 0 ? rad : rad * 0.45f;
                float px = cx + (float) Math.cos(a) * rr, py = cy + (float) Math.sin(a) * rr;
                if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
            }
            p.close();
            c.drawPath(p, paint);
        }

        @Override protected void onDraw(Canvas c) {
            for (int i = 0; i < n; i++) {
                paint.setColor(col[i]);
                c.save();
                c.rotate(rot[i], x[i], y[i]);
                if (star[i]) drawStar(c, x[i], y[i], size[i]);
                else c.drawRect(x[i] - size[i] / 2, y[i] - size[i] / 3, x[i] + size[i] / 2, y[i] + size[i] / 3, paint);
                c.restore();
            }
            if (tier == 3) {
                for (int i = 0; i < fx.length; i++) if (flife[i] > 0) {
                    paint.setColor(fcol[i]);
                    paint.setAlpha((int) (255 * Math.min(1f, flife[i])));
                    c.drawCircle(fx[i], fy[i], 6, paint);
                    paint.setAlpha(255);
                }
            }
        }

        void stop() { running = false; h.removeCallbacksAndMessages(null); }
    }

    public static void show(final Activity a, final int tier) {
        final ViewGroup decor = (ViewGroup) a.getWindow().getDecorView();
        final FrameLayout root = new FrameLayout(a);
        root.setClickable(true);
        root.setBackgroundColor(tier == 1 ? 0xE6084C37 : tier == 2 ? 0xF2063B2B : 0xFF04281D);
        final Burst burst = new Burst(a, tier);
        root.addView(burst, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        int pad = Ui.dp(a, 24);
        col.setPadding(pad, pad, pad, pad);
        Typeface tf;
        try { tf = Typeface.createFromAsset(a.getAssets(), "fonts/aref_ruqaa_bold.ttf"); } catch (Throwable t) { tf = Typeface.DEFAULT_BOLD; }

        String emoji = tier == 1 ? "🎉" : tier == 2 ? "🌙✨🎉" : "🤍🌙🕌✨🌹";
        TextView e = new TextView(a);
        e.setText(emoji);
        e.setTextSize(tier == 3 ? 56 : 48);
        e.setGravity(Gravity.CENTER);
        col.addView(e);

        String head = tier == 1 ? "ما شاء الله!" : tier == 2 ? "الله أكبر! مئة ألف صلاة على النبي ﷺ" : "الحمد لله! مليون صلاة على النبي ﷺ";
        TextView t1 = new TextView(a);
        t1.setText(L.s(head));
        t1.setTypeface(tf);
        t1.setTextSize(tier == 3 ? 40 : 34);
        t1.setTextColor(0xFFFFD166);
        t1.setGravity(Gravity.CENTER);
        t1.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        col.addView(t1);

        String sub;
        if (tier == 1) sub = "وصلت إلى ألف صلاة على النبي ﷺ\nاللهم صلِّ وسلِّم وبارك عليه";
        else if (tier == 2) sub = "مئة ألف مرة صليت فيها على حبيبنا ﷺ\nهنيئًا لك، وجعله الله نورًا لك في الدنيا والآخرة";
        else sub = "مليون صلاة على خير الخلق ﷺ، إنجاز عظيم!\n«مَنْ صَلَّى عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا» (رواه مسلم)\nيعني صلى الله عليك عشرة ملايين مرة. هنيئًا لك، تقبل الله منك وبارك فيك وجمعك به في الفردوس الأعلى";
        TextView t2 = new TextView(a);
        t2.setText(L.s(sub));
        t2.setTextSize(tier == 3 ? 19 : 18);
        t2.setTextColor(0xFFFFFFFF);
        t2.setGravity(Gravity.CENTER);
        t2.setLineSpacing(0, 1.3f);
        t2.setPadding(0, Ui.dp(a, 16), 0, Ui.dp(a, 16));
        t2.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        col.addView(t2);

        final TextView sal = new TextView(a);
        sal.setText("اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ");
        sal.setTypeface(tf);
        sal.setTextSize(26);
        sal.setTextColor(0xFFD9A93E);
        sal.setGravity(Gravity.CENTER);
        sal.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        col.addView(sal);
        // gentle pulse
        final TextView salF = sal;
        sal.animate().scaleX(1.08f).scaleY(1.08f).setDuration(900).withEndAction(new Runnable() {
            public void run() { salF.animate().scaleX(1f).scaleY(1f).setDuration(900).withEndAction(this).start(); }
        }).start();

        Button ok = new Button(a);
        ok.setText(L.s(tier == 3 ? "الحمد لله" : "آمين"));
        ok.setTextSize(18);
        ok.setTextColor(0xFF084C37);
        ok.setBackground(Ui.rounded(0xFFD9A93E, 28, a));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(a, 200), Ui.dp(a, 56));
        lp.topMargin = Ui.dp(a, 28);
        col.addView(ok, lp);
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));

        final Runnable close = new Runnable() {
            public void run() { burst.stop(); decor.removeView(root); }
        };
        ok.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { close.run(); } });
        if (tier == 1) root.postDelayed(close, 7000);
        decor.addView(root, new FrameLayout.LayoutParams(-1, -1));
        try {
            Vibrator v = (Vibrator) a.getSystemService(Context.VIBRATOR_SERVICE);
            v.vibrate(tier == 1 ? new long[]{0, 80, 60, 80} : new long[]{0, 120, 80, 120, 80, 300}, -1);
        } catch (Throwable ignored) { }
    }
}
