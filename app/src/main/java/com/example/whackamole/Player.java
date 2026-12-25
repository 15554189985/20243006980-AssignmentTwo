package com.example.whackamole;

import android.graphics.drawable.Drawable;

/**
 * One finished game: the player's name, the avatar colour they picked and the score they reached.
 *
 * <p>Instances are immutable so that a {@link Leaderboard} entry can never be changed by accident;
 * a new score means a new {@code Player}.</p>
 */
public class Player {

    private final String playerName;
    private final Drawable playerAvatar;
    private final int avatarResId;
    private final int playerScore;

    /**
     * @param playerName   the name typed in on the PlayerActivity screen
     * @param playerAvatar the mole avatar drawable that matches the chosen radio button
     * @param playerScore  the score reached in the finished game
     */
    public Player(String playerName, Drawable playerAvatar, int playerScore) {
        this(playerName, playerAvatar, playerScore, 0);
    }

    /**
     * Same as {@link #Player(String, Drawable, int)} but also remembers which drawable resource the
     * avatar came from, so the leaderboard can be saved to and restored from disk.
     */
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
