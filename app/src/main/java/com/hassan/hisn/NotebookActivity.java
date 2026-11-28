package com.hassan.hisn;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import java.util.Calendar;
import java.util.Locale;
import org.json.JSONObject;

/** Small achievements notebook: prayers (ticked by hand), adhkar chapters finished, Quran pages, salawat and tasbih taps. */
public class NotebookActivity extends Activity {
    LinearLayout body;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout[] root = new LinearLayout[1];
        body = Ui.screen(this, L.s("دفتر الإنجازات"), root);
        setContentView(root[0]);
        build();
    }

    void build() {
        body.removeAllViews();
        body.addView(Ui.section(this, L.s("اليوم")));
        body.addView(Ui.text(this, L.s("اضغط على الصلاة التي صليتها لتسجيلها."), 13, Ui.MUTED));
        for (int i = 0; i < 5; i++) {
            final int k = i;
            boolean done = Daily.prayerDone(this, i);
            Button bt = Ui.button(this, (done ? "✓  " : "☐  ") + Scheduler.PRAYER_AR[i], done ? Ui.GREEN : Ui.GREEN_LIGHT, done ? Color.WHITE : Ui.GREEN);
            bt.setTextSize(17);
            bt.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { Daily.togglePrayer(NotebookActivity.this, k); build(); } });
            body.addView(bt);
        }
        JSONObject t = Daily.get(this, 0);
        LinearLayout card = Ui.card(this);
        card.addView(line(L.s("أذكار أتممتها (أبواب كاملة): "), t.optInt("a")));
        card.addView(line(L.s("صفحات قرآن قرأتها: "), Daily.wirdCount(this)));
        card.addView(line(L.s("صلاة على النبي ﷺ: "), Daily.salawatCount(this)));
        card.addView(line(L.s("تسبيحات بالسبحة: "), t.optInt("t")));
        body.addView(card);

        body.addView(Ui.section(this, L.s("آخر ٧ أيام")));
        int[] sum = new int[5];
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        for (int d = 0; d < 7; d++) {
            JSONObject o = Daily.get(this, d);
            int pr = 0;
            for (int i = 0; i < 5; i++) pr += o.optInt("p" + i) > 0 ? 1 : 0;
            int q = d == 0 ? Math.max(o.optInt("q"), Daily.wirdCount(this)) : o.optInt("q");
            sum[0] += pr; sum[1] += q; sum[2] += o.optInt("s"); sum[3] += o.optInt("t"); sum[4] += o.optInt("a");
            Calendar c = Calendar.getInstance();
            c.add(Calendar.DAY_OF_YEAR, -d);
            LinearLayout row = Ui.card(this);
            row.addView(Ui.bold(this, (d == 0 ? L.s("اليوم") : d == 1 ? L.s("أمس") : Ui.ar(String.format(Locale.US, "%02d/%02d", c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1))), 16, Ui.INK));
            row.addView(Ui.text(this, L.s("صلوات ") + Ui.ar(pr) + "/" + Ui.ar(5) + L.s("  •  صفحات ") + Ui.ar(q) + L.s("  •  صلاة على النبي ") + Ui.ar(o.optInt("s")) + L.s("  •  تسبيح ") + Ui.ar(o.optInt("t")) + L.s("  •  أذكار ") + Ui.ar(o.optInt("a")), 14, Ui.MUTED));
            list.addView(row);
        }
        LinearLayout tot = Ui.card(this);
        tot.setBackground(Ui.rounded(Ui.GREEN_LIGHT, 16, this));
        tot.addView(Ui.bold(this, L.s("مجموع الأسبوع"), 17, Ui.GREEN));
        tot.addView(Ui.text(this, L.s("صلوات ") + Ui.ar(sum[0]) + L.s(" من ") + Ui.ar(35) + L.s("  •  صفحات ") + Ui.ar(sum[1]) + L.s("  •  صلاة على النبي ") + Ui.ar(sum[2]) + L.s("  •  تسبيح ") + Ui.ar(sum[3]) + L.s("  •  أذكار ") + Ui.ar(sum[4]), 14, Ui.INK));
        body.addView(tot);
        body.addView(list);
        body.addView(Ui.text(this, L.s("الدفتر محفوظ على هاتفك فقط، ولا يُرسل لأي جهة."), 12, Ui.MUTED));
    }

    android.widget.TextView line(String label, int n) { return Ui.text(this, label + Ui.ar(n), 16, Ui.INK); }
}
