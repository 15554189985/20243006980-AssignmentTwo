package com.example.whackamole;

import android.app.Application;

/**
 * Gives the {@link Leaderboard} singleton a place to keep the application context, so that the five
 * best scores can be saved without every activity having to pass a context around.
 */
public class WhackAMoleApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Leaderboard.attachContext(this);
    }
}
