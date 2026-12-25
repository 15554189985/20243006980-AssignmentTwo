package com.example.whackamole;

import android.app.Application;

/** Keeps an application context for Leaderboard so it can save scores. */
public class WhackAMoleApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Leaderboard.attachContext(this);
    }
}
