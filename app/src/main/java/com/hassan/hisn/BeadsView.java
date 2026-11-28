package com.hassan.hisn;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** A string of prayer beads. Every tap slides the beads along by one. */
public class BeadsView extends View {
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    float off = 0f;      // 0..1 of one spacing, animated
    int index = 0;       // beads passed so far
    final float sp;
    ValueAnimator anim;

    public BeadsView(Context c) {
        super(c);
        sp = Ui.dp(c, 54);
        setMinimumHeight(Ui.dp(c, 70));
    }

    @Override protected void onMeasure(int w, int h) { setMeasuredDimension(MeasureSpec.getSize(w), Ui.dp(getContext(), 76)); }

    public void step() {
        index++;
        if (anim != null) anim.cancel();
        anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(170);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> { off = (Float) a.getAnimatedValue(); invalidate(); });
        anim.start();
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), cy = getHeight() / 2f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Ui.dp(getContext(), 2));
        p.setColor(Ui.DARK ? Color.parseColor("#7A6A45") : Color.parseColor("#B8A878"));
        p.setShader(null);
        c.drawLine(0, cy, w, cy, p);
        p.setStyle(Paint.Style.FILL);
        int n = (int) (w / sp) + 3;
        float shift = -off * sp * 1f; // beads move toward the start
        for (int i = -1; i < n; i++) {
            float cx = i * sp + sp / 2f + shift + (w % sp) / 2f;
            int id = index + i;
            boolean big = Math.floorMod(id, 11) == 0;
            float r = Ui.dp(getContext(), big ? 21 : 17);
            float edge = Math.min(1f, Math.max(0f, Math.min(cx, w - cx) / (sp * 1.5f)));
            int base = big ? Ui.GOLD : Ui.GREEN;
            p.setShader(new RadialGradient(cx - r * 0.35f, cy - r * 0.4f, r * 1.4f, new int[]{Color.WHITE, base, Color.BLACK}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
            p.setAlpha((int) (255 * (0.25f + 0.75f * edge)));
            c.drawCircle(cx, cy, r, p);
        }
        p.setShader(null);
    }
}
