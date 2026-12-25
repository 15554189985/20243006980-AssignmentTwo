package com.example.whackamole;

import android.graphics.drawable.Drawable;

/** One saved result: player name, avatar drawable and score. */
public class Player {

    private final String playerName;
    private final Drawable playerAvatar;
    private final int avatarResId;
    private final int playerScore;

    public Player(String playerName, Drawable playerAvatar, int playerScore) {
        this(playerName, playerAvatar, playerScore, 0);
    }

    // Also keeps the drawable id so the entry can be written to and read from disk.
    public Player(String playerName, Drawable playerAvatar, int playerScore, int avatarResId) {
        this.playerName = playerName;
        this.playerAvatar = playerAvatar;
        this.playerScore = playerScore;
        this.avatarResId = avatarResId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Drawable getPlayerAvatar() {
        return playerAvatar;
    }

    public int getAvatarResId() {
        return avatarResId;
    }

    public int getPlayerScore() {
        return playerScore;
    }
}
