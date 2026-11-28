package com.hassan.hisn;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ReaderActivity extends Activity {
    LinearLayout bar;
    GestureDetector gd;
    TextView hizbPop;
    boolean immersive;
    MushafView mv;
    boolean night;
    int page;
    TextView pageTop;
    TextView ribbon;
    LinearLayout root;
    JSONObject rubData;
    volatile boolean stopDl;
    TextView title;
    LinearLayout toolbar;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.night = Store.p(this).getBoolean("reader_night", false);
        this.page = getIntent().getIntExtra("page", Store.p(this).getInt("last_page", 1));
        getWindow().setStatusBarColor(Ui.GREEN_DARK);
        getWindow().setNavigationBarColor(Color.parseColor("#14181A"));
        LinearLayout linearLayout = new LinearLayout(this);
        this.root = linearLayout;
        linearLayout.setOrientation(1);
        Ui.rtl(this.root);
        LinearLayout linearLayout2 = Ui.topBar(this, "", true);
        this.bar = linearLayout2;
        linearLayout2.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8));
        this.bar.setBackgroundColor(Ui.GREEN_DARK);
        TextView textView = (TextView) this.bar.getChildAt(1);
        this.title = textView;
        textView.setTextSize(16.0f);
        LinearLayout linearLayout3 = this.bar;
        linearLayout3.removeViewAt(linearLayout3.getChildCount() - 1);
        TextView bold = Ui.bold(this, "", 15, -1);
        this.pageTop = bold;
        bold.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 10), 0);
        this.pageTop.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ReaderActivity.this.jump();
            }
        });
        this.bar.addView(this.pageTop);
        this.root.addView(this.bar, new LinearLayout.LayoutParams(-1, -2));
        MushafView mushafView = new MushafView(this);
        this.mv = mushafView;
        mushafView.setNight(this.night);
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.addView(this.mv, new FrameLayout.LayoutParams(-1, -1));
        TextView bold2 = Ui.bold(this, "", 26, Color.parseColor("#D64545"));
        this.ribbon = bold2;
        bold2.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), Ui.dp(this, 6));
        this.ribbon.setOnClickListener(new View.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ReaderActivity.this.toggleMain();
            }
        });
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 51;
        frameLayout.addView(this.ribbon, layoutParams);
        TextView bold3 = Ui.bold(this, "", 20, -1);
        this.hizbPop = bold3;
        bold3.setBackground(Ui.rounded(Color.parseColor("#E6084C37"), 24, this));
        this.hizbPop.setPadding(Ui.dp(this, 22), Ui.dp(this, 10), Ui.dp(this, 22), Ui.dp(this, 10));
        this.hizbPop.setVisibility(8);
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-2, -2);
        layoutParams2.gravity = 49;
        layoutParams2.topMargin = Ui.dp(this, 14);
        frameLayout.addView(this.hizbPop, layoutParams2);
        try {
            this.rubData = new JSONObject(Store.asset(this, "rub.json"));
        } catch (Exception unused) {
            this.rubData = new JSONObject();
        }
        this.root.addView(frameLayout, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout4 = new LinearLayout(this);
        this.toolbar = linearLayout4;
        linearLayout4.setOrientation(0);
        this.toolbar.setBackgroundColor(Color.parseColor("#14181A"));
        this.toolbar.addView(tool("🔖", L.s("حفظ علامة"), new View.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ReaderActivity.this.toggleMain();
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.toolbar.addView(tool("↩", L.s("إلى العلامة"), new View.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int main = Bookmarks.main(ReaderActivity.this);
                if (main <= 0) {
                    Toast.makeText(ReaderActivity.this, L.s("لا توجد علامة بعد. اضغط على الشريط الأحمر لوضع علامة"), 1).show();
                } else {
                    ReaderActivity.this.page = main;
                    ReaderActivity.this.show();
                }
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.toolbar.addView(tool("📑", L.s("الفهرس"), new View.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ReaderActivity.this.startActivity(new Intent(ReaderActivity.this, (Class<?>) MainActivity.class).putExtra("tab", 2).addFlags(603979776));
                ReaderActivity.this.finish();
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.toolbar.addView(tool("🔢", L.s("صفحة"), new View.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ReaderActivity.this.jump();
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.toolbar.addView(tool("🌓", L.s("الوضع"), new View.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ReaderActivity.this.night = !ReaderActivity.this.night;
                Store.p(ReaderActivity.this).edit().putBoolean("reader_night", ReaderActivity.this.night).apply();
                ReaderActivity.this.mv.setNight(ReaderActivity.this.night);
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.toolbar.addView(tool("⋯", L.s("المزيد"), new View.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ReaderActivity.this.moreDialog();
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.root.addView(this.toolbar, new LinearLayout.LayoutParams(-1, -2));
        setContentView(this.root);
        this.gd = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() { // from class: com.hassan.hisn.ReaderActivity.9
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onDown(MotionEvent motionEvent) {
                return true;
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
            public boolean onSingleTapConfirmed(MotionEvent motionEvent) {
                ReaderActivity.this.toggleUi();
                return true;
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public void onLongPress(MotionEvent motionEvent) {
                String keyAt = ReaderActivity.this.mv.keyAt(motionEvent.getX(), motionEvent.getY());
                if (keyAt != null) {
                    ReaderActivity.this.ayahDialog(keyAt);
                }
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent2, float f, float f2) {
                float x = motionEvent2.getX() - motionEvent.getX();
                if (Math.abs(x) <= Math.abs(motionEvent2.getY() - motionEvent.getY()) * 1.3f || Math.abs(x) <= Ui.dp(ReaderActivity.this, 60)) {
                    return false;
                }
                ReaderActivity.this.go(x > 0.0f ? 1 : -1);
                return true;
            }
        });
        this.mv.setOnTouchListener(new View.OnTouchListener() { // from class: com.hassan.hisn.ReaderActivity.10
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == 1 && ReaderActivity.this.mv.failed) {
                    ReaderActivity.this.mv.setPage(ReaderActivity.this.page);
                }
                return ReaderActivity.this.gd.onTouchEvent(motionEvent);
            }
        });
        show();
    }

    View tool(String str, String str2, View.OnClickListener onClickListener) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        TextView text = Ui.text(this, str, 20, -1);
        text.setGravity(17);
        TextView text2 = Ui.text(this, str2, 11, Color.parseColor("#CFE8DC"));
        text2.setGravity(17);
        linearLayout.addView(text);
        linearLayout.addView(text2);
        linearLayout.setOnClickListener(onClickListener);
        return linearLayout;
    }

    void toggleUi() {
        boolean z = !this.immersive;
        this.immersive = z;
        this.bar.setVisibility(z ? 8 : 0);
        this.toolbar.setVisibility(this.immersive ? 8 : 0);
        applySystemUi();
    }

    void applySystemUi() {
        View decorView = getWindow().getDecorView();
        if (this.immersive) {
            decorView.setSystemUiVisibility(5894);
        } else {
            decorView.setSystemUiVisibility(0);
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (z && this.immersive) {
            applySystemUi();
        }
    }

    void ayahDialog(final String str) {
        String str2;
        this.mv.select(str);
        String[] split = str.split(":");
        int parseInt = Integer.parseInt(split[0]);
        int parseInt2 = Integer.parseInt(split[1]);
        try {
            str2 = Store.mushaf(this).getJSONArray("surahs").getJSONObject(parseInt - 1).getString("n");
        } catch (Exception unused) {
            str2 = "";
        }
        new AlertDialog.Builder(this).setTitle(L.s("سورة ") + str2 + L.s(" • الآية ") + Ui.ar(parseInt2)).setItems(new String[]{L.s("📖 التفسير (الميسر، السعدي، ابن كثير)"), L.s("🔖 اجعل صفحة هذه الآية علامتي"), L.s("📋 نسخ الآية")}, new DialogInterface.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.12
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                if (i == 0) {
                    ReaderActivity.this.startActivity(new Intent(ReaderActivity.this, (Class<?>) TafsirActivity.class).putExtra("key", str));
                    return;
                }
                if (i == 1) {
                    ReaderActivity readerActivity = ReaderActivity.this;
                    Bookmarks.setMain(readerActivity, readerActivity.page);
                    ReaderActivity.this.refreshMarks();
                    Toast.makeText(ReaderActivity.this, L.s("تم وضع العلامة"), 0).show();
                    return;
                }
                ((ClipboardManager) ReaderActivity.this.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("ayah", TafsirStore.ayahText(ReaderActivity.this, str)));
                Toast.makeText(ReaderActivity.this, L.s("تم النسخ"), 0).show();
            }
        }).setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.hassan.hisn.ReaderActivity.11
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                ReaderActivity.this.mv.select(null);
            }
        }).show();
    }

    void moreDialog() {
        new AlertDialog.Builder(this).setItems(new String[]{L.s("العلامات (الرئيسية والإضافية)"), L.s("تحميل المصحف كاملاً للاستخدام بدون إنترنت"), L.s("تحميل التفاسير للاستخدام بدون إنترنت"), L.s("نصيحة: اضغط مطولاً على أي آية لفتح تفسيرها")}, new DialogInterface.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.13
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                if (i == 0) {
                    ReaderActivity.this.bookmarksDialog();
                } else if (i == 1) {
                    ReaderActivity.this.downloadAll();
                } else if (i == 2) {
                    ReaderActivity.this.startActivity(new Intent(ReaderActivity.this, (Class<?>) TafsirActivity.class).putExtra("manage", true));
                }
            }
        }).show();
    }

    void go(final int i) {
        int i2 = this.page + i;
        if (i2 < 1 || i2 > 604) {
            return;
        }
        this.mv.animate().translationX(this.mv.getWidth() * i * 0.35f).alpha(0.0f).setDuration(110L).withEndAction(new Runnable() { // from class: com.hassan.hisn.ReaderActivity.14
            @Override // java.lang.Runnable
            public void run() {
                ReaderActivity.this.page += i;
                ReaderActivity.this.show();
                ReaderActivity.this.mv.setTranslationX((-i) * ReaderActivity.this.mv.getWidth() * 0.35f);
                ReaderActivity.this.mv.animate().translationX(0.0f).alpha(1.0f).setDuration(130L).start();
            }
        }).start();
    }

    void show() {
        this.mv.setPage(this.page);
        String str = "";
        int i = 1;
        try {
            JSONObject mushaf = Store.mushaf(this);
            JSONArray jSONArray = mushaf.getJSONArray("surahs");
            for (int i2 = 0; i2 < jSONArray.length(); i2++) {
                if (jSONArray.getJSONObject(i2).getInt("p") <= this.page) {
                    str = jSONArray.getJSONObject(i2).getString("n");
                }
            }
            i = mushaf.getJSONArray("pages").getJSONObject(this.page - 1).getInt("j");
        } catch (Exception unused) {
        }
        this.title.setText(L.s("سورة ") + str + L.s("  •  الجزء ") + Ui.ar(i));
        this.pageTop.setText(Ui.ar(this.page) + "  •  " + this.mv.hizbLabel());
        Store.p(this).edit().putInt("last_page", this.page).apply();
        Daily.wirdVisit(this, this.page);
        refreshMarks();
        showHizbPopup();
    }

    void showHizbPopup() {
        JSONObject jSONObject = this.rubData;
        JSONArray optJSONArray = jSONObject == null ? null : jSONObject.optJSONArray(String.valueOf(this.page));
        if (optJSONArray == null || optJSONArray.length() == 0) {
            this.hizbPop.setVisibility(8);
            return;
        }
        this.hizbPop.setText(new String[]{L.s("بداية الحزب "), L.s("ربع الحزب "), L.s("نصف الحزب "), L.s("ثلاثة أرباع الحزب ")}[(optJSONArray.optInt(0) - 1) % 4] + Ui.ar(((optJSONArray.optInt(0) - 1) / 4) + 1));
        this.hizbPop.animate().cancel();
        this.hizbPop.setAlpha(1.0f);
        this.hizbPop.setVisibility(0);
        this.hizbPop.animate().alpha(0.0f).setStartDelay(1500L).setDuration(500L).withEndAction(new Runnable() { // from class: com.hassan.hisn.ReaderActivity.15
            @Override // java.lang.Runnable
            public void run() {
                ReaderActivity.this.hizbPop.setVisibility(8);
            }
        }).start();
    }

    void refreshMarks() {
        int main = Bookmarks.main(this);
        int i = this.page;
        boolean z = main == i;
        boolean z2 = !z && Bookmarks.has(this, i);
        this.ribbon.setText((z || z2) ? "🔖" : "🏷");
        this.ribbon.setAlpha((z || z2) ? 1.0f : 0.4f);
    }

    void toggleMain() {
        int main = Bookmarks.main(this);
        int i = this.page;
        if (main == i) {
            Bookmarks.remove(this, i);
            Toast.makeText(this, L.s("أُزيلت العلامة"), 0).show();
        } else {
            Bookmarks.setMain(this, i);
            Toast.makeText(this, L.s("تم وضع علامتك الرئيسية هنا (ص ") + Ui.ar(this.page) + ")", 0).show();
        }
        refreshMarks();
    }

    void bookmarksDialog() {
        final List<Integer> all = Bookmarks.all(this);
        ArrayList arrayList = new ArrayList();
        int i = 0;
        while (i < all.size()) {
            arrayList.add(L.s(i == 0 ? "★ علامتي الرئيسية: " : "علامة: ") + Bookmarks.label(this, all.get(i).intValue()));
            i++;
        }
        arrayList.add(L.s("＋ اجعل هذه الصفحة علامتي الرئيسية"));
        arrayList.add(L.s("＋ أضف هذه الصفحة كعلامة إضافية"));
        if (!all.isEmpty()) {
            arrayList.add(L.s("🗑 احذف علامة"));
        }
        new AlertDialog.Builder(this).setTitle(L.s("العلامات")).setItems((CharSequence[]) arrayList.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.16
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                if (i2 < all.size()) {
                    ReaderActivity.this.page = ((Integer) all.get(i2)).intValue();
                    ReaderActivity.this.show();
                    return;
                }
                int size = i2 - all.size();
                if (size == 0) {
                    ReaderActivity readerActivity = ReaderActivity.this;
                    Bookmarks.setMain(readerActivity, readerActivity.page);
                    ReaderActivity.this.refreshMarks();
                } else {
                    if (size == 1) {
                        if (Bookmarks.all(ReaderActivity.this).size() >= 6) {
                            Toast.makeText(ReaderActivity.this, L.s("وصلت للحد الأقصى، سيُحذف أقدم علامة إضافية"), 1).show();
                        }
                        ReaderActivity readerActivity2 = ReaderActivity.this;
                        Bookmarks.addExtra(readerActivity2, readerActivity2.page);
                        ReaderActivity.this.refreshMarks();
                        return;
                    }
                    ReaderActivity.this.deleteDialog();
                }
            }
        }).setNegativeButton(L.s("إغلاق"), (DialogInterface.OnClickListener) null).show();
    }

    void deleteDialog() {
        final List<Integer> all = Bookmarks.all(this);
        int size = all.size();
        String[] strArr = new String[size];
        for (int i = 0; i < size; i++) {
            strArr[i] = Bookmarks.label(this, all.get(i).intValue());
        }
        new AlertDialog.Builder(this).setTitle(L.s("احذف علامة")).setItems(strArr, new DialogInterface.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.17
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                Bookmarks.remove(ReaderActivity.this, ((Integer) all.get(i2)).intValue());
                ReaderActivity.this.refreshMarks();
            }
        }).setNegativeButton(L.s("إلغاء"), (DialogInterface.OnClickListener) null).show();
    }

    void downloadAll() {
        if (FontStore.cachedCount(this) >= 604) {
            Toast.makeText(this, L.s("المصحف محمّل بالكامل ويعمل بدون إنترنت"), 1).show();
            return;
        }
        TextView text = Ui.text(this, L.s("سيتم تنزيل نحو ٩٠ ميجابايت (يفضّل واي فاي) ليعمل المصحف كاملاً بدون إنترنت."), 16, Ui.INK);
        text.setPadding(Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 4));
        AlertDialog create = new AlertDialog.Builder(this).setTitle(L.s("تحميل المصحف")).setView(text).setPositiveButton(L.s("ابدأ"), (DialogInterface.OnClickListener) null).setNegativeButton(L.s("إغلاق"), new DialogInterface.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.18
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                ReaderActivity.this.stopDl = true;
            }
        }).create();
        create.setCancelable(false);
        create.show();
        create.getButton(-1).setOnClickListener(new AnonymousClass19(text));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hassan.hisn.ReaderActivity$19, reason: invalid class name */
    /* loaded from: classes.dex */
    public class AnonymousClass19 implements View.OnClickListener {
        final /* synthetic */ TextView val$msg;

        AnonymousClass19(TextView textView) {
            this.val$msg = textView;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(final View view) {
            view.setEnabled(false);
            ReaderActivity.this.stopDl = false;
            final Context applicationContext = ReaderActivity.this.getApplicationContext();
            new Thread(new Runnable() { // from class: com.hassan.hisn.ReaderActivity.19.1
                @Override // java.lang.Runnable
                public void run() {
                    int i = 0;
                    for (int i2 = 1; i2 <= 604 && !ReaderActivity.this.stopDl && (FontStore.fetch(applicationContext, i2) || (i = i + 1) <= 8); i2++) {
                        if (i2 % 5 == 0) {
                            final int cachedCount = FontStore.cachedCount(applicationContext);
                            ReaderActivity.this.runOnUiThread(new Runnable() { // from class: com.hassan.hisn.ReaderActivity.19.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    AnonymousClass19.this.val$msg.setText(L.s("تم تحميل ") + Ui.ar(cachedCount) + L.s(" من ") + Ui.ar(604L) + L.s(" صفحة"));
                                }
                            });
                        }
                    }
                    final boolean z = FontStore.cachedCount(applicationContext) >= 604;
                    ReaderActivity.this.runOnUiThread(new Runnable() { // from class: com.hassan.hisn.ReaderActivity.19.1.2
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass19.this.val$msg.setText(L.s(z ? "تم تحميل المصحف كاملاً. يعمل الآن بدون إنترنت." : ReaderActivity.this.stopDl ? "تم الإيقاف. يمكنك المتابعة لاحقاً." : "تعذّر إكمال التحميل. تأكد من الإنترنت وحاول مرة أخرى."));
                            view.setEnabled(!z);
                        }
                    });
                }
            }).start();
        }
    }

    void jump() {
        final EditText editText = new EditText(this);
        editText.setInputType(2);
        editText.setHint(L.s("١ - ٦٠٤"));
        new AlertDialog.Builder(this).setTitle(L.s("اذهب إلى صفحة")).setView(editText).setPositiveButton(L.s("اذهب"), new DialogInterface.OnClickListener() { // from class: com.hassan.hisn.ReaderActivity.20
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                try {
                    int parseInt = Integer.parseInt(editText.getText().toString().trim());
                    if (parseInt < 1 || parseInt > 604) {
                        return;
                    }
                    ReaderActivity.this.page = parseInt;
                    ReaderActivity.this.show();
                } catch (Exception unused) {
                }
            }
        }).setNegativeButton(L.s("إلغاء"), (DialogInterface.OnClickListener) null).show();
    }
}
