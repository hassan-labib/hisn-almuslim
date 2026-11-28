package com.hassan.hisn;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import java.io.InputStream;

/** Backgrounds: the Kaaba photo card (Wikimedia Commons, CC0) and geometric patterns drawn in code. */
public class Visuals {
    static Bitmap kaaba;

    static Bitmap kaaba(Context c) {
        if (kaaba == null) {
            try (InputStream in = c.getAssets().open("kaaba_card.jpg")) { kaaba = BitmapFactory.decodeStream(in); } catch (Exception ignored) { }
        }
        return kaaba;
    }

    /** Rounded card with the Kaaba photo and a dark green fade so white text stays readable. */
    public static Drawable kaabaCard(final Context c, final int radiusDp) {
        final Bitmap bmp = kaaba(c);
        final float r = Ui.dp(c, radiusDp);
        return new Drawable() {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            final Paint o = new Paint(Paint.ANTI_ALIAS_FLAG);
            public void draw(Canvas cv) {
                RectF b = new RectF(getBounds());
                Path clip = new Path();
                clip.addRoundRect(b, r, r, Path.Direction.CW);
                cv.save();
                cv.clipPath(clip);
                if (bmp != null) {
                    float s = Math.max(b.width() / bmp.getWidth(), b.height() / bmp.getHeight());
                    Matrix m = new Matrix();
                    m.postScale(s, s);
                    m.postTranslate(b.left + (b.width() - bmp.getWidth() * s) / 2f, b.top + (b.height() - bmp.getHeight() * s) / 2f);
                    cv.drawBitmap(bmp, m, p);
                } else cv.drawColor(Ui.GREEN_DARK);
                o.setShader(new LinearGradient(0, b.top, 0, b.bottom, Color.argb(150, 6, 46, 33), Color.argb(215, 6, 46, 33), Shader.TileMode.CLAMP));
                cv.drawRect(b, o);
                cv.restore();
            }
            public void setAlpha(int a) { }
            public void setColorFilter(ColorFilter f) { }
            public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
    }

    /** Page background: cream (or dark) with a faint Islamic geometric pattern. variant 0..4. */
    public static Drawable pattern(final Context c, final int variant) {
        final int bg = Ui.CREAM;
        final int line = Ui.DARK ? Color.argb(34, 255, 255, 255) : Color.argb(30, 11, 110, 79);
        final float cell = Ui.dp(c, variant == 4 ? 64 : 76);
        final float sw = Math.max(1f, Ui.dp(c, 1));
        return new Drawable() {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            public void draw(Canvas cv) {
                RectF b = new RectF(getBounds());
                p.setStyle(Paint.Style.FILL);
                p.setColor(bg);
                cv.drawRect(b, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(sw);
                p.setColor(line);
                int cols = (int) (b.width() / cell) + 2, rows = (int) (b.height() / cell) + 2;
                for (int y = 0; y < rows; y++) for (int x = 0; x < cols; x++) {
                    float cx = x * cell + cell / 2f, cy = y * cell + cell / 2f;
                    if (variant == 1 && y % 2 == 1) cx += cell / 2f;
                    one(cv, cx, cy, cell * 0.42f);
                }
            }
            void one(Canvas cv, float cx, float cy, float r) {
                Path path = new Path();
                switch (variant) {
                    case 0: // eight-pointed star: two squares, one turned 45 degrees
                        poly(path, cx, cy, r, 4, 45); poly(path, cx, cy, r, 4, 0); cv.drawPath(path, p); cv.drawCircle(cx, cy, r * 0.45f, p); break;
                    case 1: // six-pointed star in a circle
                        poly(path, cx, cy, r, 3, 90); poly(path, cx, cy, r, 3, 30); cv.drawPath(path, p); cv.drawCircle(cx, cy, r * 1.05f, p); break;
                    case 2: // overlapping circles (rosette)
                        for (int k = 0; k < 6; k++) cv.drawCircle(cx + (float) Math.cos(Math.toRadians(k * 60)) * r * 0.5f, cy + (float) Math.sin(Math.toRadians(k * 60)) * r * 0.5f, r * 0.5f, p);
                        cv.drawCircle(cx, cy, r * 0.5f, p); break;
                    case 3: // twelve-pointed star
                        poly(path, cx, cy, r, 6, 0); poly(path, cx, cy, r, 6, 30); cv.drawPath(path, p); cv.drawCircle(cx, cy, r * 0.3f, p); break;
                    default: { // pointed arch (mihrab) with a small dot
                        float w = r * 0.8f;
                        path.moveTo(cx - w, cy + r);
                        path.lineTo(cx - w, cy - r * 0.1f);
                        path.quadTo(cx - w, cy - r * 0.7f, cx, cy - r);
                        path.quadTo(cx + w, cy - r * 0.7f, cx + w, cy - r * 0.1f);
                        path.lineTo(cx + w, cy + r);
                        cv.drawPath(path, p);
                        cv.drawCircle(cx, cy + r * 0.15f, r * 0.12f, p);
                    }
                }
            }
            void poly(Path path, float cx, float cy, float r, int n, float deg) {
                float rr = r * (n == 6 ? 1f : 1.15f);
                for (int i = 0; i < n; i++) {
                    double a = Math.toRadians(deg + i * 360.0 / n);
                    float x = cx + (float) Math.cos(a) * rr, y = cy + (float) Math.sin(a) * rr;
                    if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
                }
                path.close();
            }
            public void setAlpha(int a) { }
            public void setColorFilter(ColorFilter f) { }
            public int getOpacity() { return PixelFormat.OPAQUE; }
        };
    }
}
