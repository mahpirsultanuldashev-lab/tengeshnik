package com.example.projjx;

import android.app.Activity;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;

final class Monitoring {
    static void start(Activity screen) {
        FirebaseAnalytics.getInstance(screen).logEvent("converter_open", null);
        FirebaseCrashlytics.getInstance().setCustomKey("screen", "converter");
    }
}
