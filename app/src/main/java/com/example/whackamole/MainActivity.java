package com.example.whackamole;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/**
 * The title screen: a banner and the two buttons that lead into the rest of the app.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    /** "Play Game" button: opens the game board. */
    public void onClickPlay(View view) {
        startActivity(new Intent(this, GameActivity.class));
    }

    /** "Leaderboard" button: opens the high score table without playing a game first. */
    public void onClickLeaderboard(View view) {
        startActivity(new Intent(this, LeaderboardActivity.class));
    }
}
