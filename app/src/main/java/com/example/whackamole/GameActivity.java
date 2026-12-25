package com.example.whackamole;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * The game screen. It only builds the board, hands it to {@link GameLogic} and forwards taps.
 */
public class GameActivity extends AppCompatActivity {

    /** The nine holes in reading order: top row first, then the middle row, then the bottom row. */
    private static final int[] MOLE_VIEW_IDS = {
            R.id.iv_without_mole_01, R.id.iv_without_mole_02, R.id.iv_without_mole_03,
            R.id.iv_without_mole_04, R.id.iv_without_mole_05, R.id.iv_without_mole_06,
            R.id.iv_without_mole_07, R.id.iv_without_mole_08, R.id.iv_without_mole_09
    };

    private GameLogic gameLogic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        TextView scoreText = findViewById(R.id.tv_score_text);
        TextView timerText = findViewById(R.id.tv_timer_text);

        ArrayList<ImageView> moleViews = new ArrayList<>();
        for (int i = 0; i < MOLE_VIEW_IDS.length; i++) {
            final int index = i;
            ImageView hole = findViewById(MOLE_VIEW_IDS[i]);
            hole.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    gameLogic.onMoleTapped(index);
                }
            });
            moleViews.add(hole);
        }

        gameLogic = new GameLogic(this, moleViews, scoreText, timerText);
        gameLogic.startGame();
    }

    @Override
    protected void onDestroy() {
        if (gameLogic != null) {
            gameLogic.dispose();
        }
        super.onDestroy();
    }
}
