package com.hassan.hisn;

import android.app.Application;

public class App extends Application {
    @Override public void onCreate() { super.onCreate(); L.init(this); Ui.theme(this); }
    @Override public void onConfigurationChanged(android.content.res.Configuration n) { super.onConfigurationChanged(n); Ui.theme(this); }
}
