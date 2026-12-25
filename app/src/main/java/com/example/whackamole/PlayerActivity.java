package com.example.whackamole;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * Shown when the countdown reaches zero: the score is displayed, the player types a name and picks
 * an avatar colour, and the result is written to the leaderboard.
 */
public class PlayerActivity extends AppCompatActivity {

    public static final String EXTRA_FINAL_SCORE = "com.example.whackamole.extra.FINAL_SCORE";

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;
    private Leaderboard leaderboardInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);

        finalScore = getIntent().getIntExtra(EXTRA_FINAL_SCORE, 0);
        tv_playerscore.setText(getString(R.string.score_format, finalScore));

        leaderboardInstance = Leaderboard.getInstance();
    }

    /** "Submit" button: validates the input, saves the score and opens the leaderboard. */
    public void onClickSubmit(View view) {
        String playerName = et_playername.getText().toString().trim();
        if (TextUtils.isEmpty(playerName)) {
            Toast.makeText(this, R.string.error_missing_name, Toast.LENGTH_SHORT).show();
            et_playername.requestFocus();
            return;
        }

        int checkedAvatarId = rg_avatar.getCheckedRadioButtonId();
        if (checkedAvatarId == View.NO_ID) {
            Toast.makeText(this, R.string.error_missing_avatar, Toast.LENGTH_SHORT).show();
            return;
        }

        int avatarResId = avatarResIdFor(checkedAvatarId);
        Drawable avatar = ContextCompat.getDrawable(this, avatarResId);
        Player player = new Player(playerName, avatar, finalScore, avatarResId);
        leaderboardInstance.updateLeaderboard(player);

        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }

    /** Maps the six avatar radio buttons onto the six mole colours that ship with the app. */
    private int avatarResIdFor(int radioButtonId) {
        if (radioButtonId == R.id.rb_avatar_blue) {
            return R.drawable.img_blue_mole;
        } else if (radioButtonId == R.id.rb_avatar_orange) {
            return R.drawable.img_orange_mole;
        } else if (radioButtonId == R.id.rb_avatar_green) {
            return R.drawable.img_green_mole;
        } else if (radioButtonId == R.id.rb_avatar_purple) {
            return R.drawable.img_purple_mole;
        } else if (radioButtonId == R.id.rb_avatar_pink) {
            return R.drawable.img_pink_mole;
        }
        return R.drawable.img_grey_mole;
    }
}
