package com.example.whackamole;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * The high score table: up to five rows of avatar, name and score, best score on top.
 */
public class LeaderboardActivity extends AppCompatActivity {

    private static final int[] AVATAR_IDS = {
            R.id.iv_leaderboard_avatar1, R.id.iv_leaderboard_avatar2, R.id.iv_leaderboard_avatar3,
            R.id.iv_leaderboard_avatar4, R.id.iv_leaderboard_avatar5
    };
    private static final int[] NAME_IDS = {
            R.id.tv_leaderboard_name1, R.id.tv_leaderboard_name2, R.id.tv_leaderboard_name3,
            R.id.tv_leaderboard_name4, R.id.tv_leaderboard_name5
    };
    private static final int[] SCORE_IDS = {
            R.id.tv_leaderboard_score1, R.id.tv_leaderboard_score2, R.id.tv_leaderboard_score3,
            R.id.tv_leaderboard_score4, R.id.tv_leaderboard_score5
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        ArrayList<Player> topScores = Leaderboard.getInstance().getLeaderboard();

        for (int row = 0; row < AVATAR_IDS.length; row++) {
            ImageView avatar = findViewById(AVATAR_IDS[row]);
            TextView name = findViewById(NAME_IDS[row]);
            TextView score = findViewById(SCORE_IDS[row]);

            if (row < topScores.size()) {
                Player player = topScores.get(row);
                avatar.setImageDrawable(player.getPlayerAvatar());
                avatar.setVisibility(View.VISIBLE);
                name.setText(getString(R.string.player_scored, player.getPlayerName()));
                score.setText(String.valueOf(player.getPlayerScore()));
            } else {
                // Empty rows keep their space so the table always looks the same height.
                avatar.setVisibility(View.INVISIBLE);
                name.setText("");
                score.setText("");
            }
        }
    }
}
