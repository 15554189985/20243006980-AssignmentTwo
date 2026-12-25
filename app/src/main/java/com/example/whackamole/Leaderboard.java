package com.example.whackamole;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/** The five best scores, saved to SharedPreferences so they survive a restart. */
public class Leaderboard {

    private static final String TAG = "Leaderboard";
    private static final String PREFS_NAME = "whack_a_mole_leaderboard";
    private static final String KEY_PLAYERS = "players";
    private static final String KEY_NAME = "name";
    private static final String KEY_SCORE = "score";
    private static final String KEY_AVATAR = "avatarResId";

    private static Leaderboard leaderboardInstance;
    private static Context appContext;

    private final ArrayList<Player> leaderboard;
    private final int MAX_LEADERBOARD_SIZE = 5;

    /** Use {@link #getInstance()} instead. */
    private Leaderboard() {
        leaderboard = new ArrayList<>();
    }

    // Called once from WhackAMoleApp.onCreate.
    public static void attachContext(Context context) {
        if (appContext == null) {
            appContext = context.getApplicationContext();
        }
    }

    public static Leaderboard getInstance() {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard();
            leaderboardInstance.load();
        }
        return leaderboardInstance;
    }

    // Add the new result, keep the list sorted and drop anything below the top five.
    public void updateLeaderboard(Player newPlayer) {
        if (newPlayer == null) {
            return;
        }
        leaderboard.add(newPlayer);
        Collections.sort(leaderboard, new Comparator<Player>() {
            @Override
            public int compare(Player first, Player second) {
                return Integer.compare(second.getPlayerScore(), first.getPlayerScore());
            }
        });
        while (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(leaderboard.size() - 1);
        }
        save();
    }

    // Copy, so the caller cannot change the stored list.
    public ArrayList<Player> getLeaderboard() {
        return new ArrayList<>(leaderboard);
    }

    private void save() {
        if (appContext == null) {
            return;
        }
        JSONArray array = new JSONArray();
        for (Player player : leaderboard) {
            JSONObject entry = new JSONObject();
            try {
                entry.put(KEY_NAME, player.getPlayerName());
                entry.put(KEY_SCORE, player.getPlayerScore());
                entry.put(KEY_AVATAR, player.getAvatarResId());
            } catch (JSONException e) {
                Log.e(TAG, "Could not encode a leaderboard entry", e);
                continue;
            }
            array.put(entry);
        }
        preferences().edit().putString(KEY_PLAYERS, array.toString()).apply();
    }

    private void load() {
        if (appContext == null) {
            return;
        }
        String stored = preferences().getString(KEY_PLAYERS, null);
        if (stored == null) {
            return;
        }
        try {
            JSONArray array = new JSONArray(stored);
            for (int i = 0; i < array.length(); i++) {
                JSONObject entry = array.getJSONObject(i);
                int avatarResId = entry.optInt(KEY_AVATAR, 0);
                Drawable avatar = avatarResId == 0 ? null : appContext.getDrawable(avatarResId);
                leaderboard.add(new Player(entry.getString(KEY_NAME), avatar,
                        entry.getInt(KEY_SCORE), avatarResId));
            }
        } catch (JSONException e) {
            Log.e(TAG, "Could not restore the leaderboard, starting from an empty one", e);
            leaderboard.clear();
        }
    }

    private SharedPreferences preferences() {
        return appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
