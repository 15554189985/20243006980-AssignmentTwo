package com.example.whackamole;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

/**
 * Game rules: the countdown, the mole loop and the score. The activity passes in the nine
 * ImageViews and the two TextViews, so this class never touches a layout.
 */
public class GameLogic {

    private static final long MOLE_DISPLAY_TIME = 800L;
    private static final long GAME_DURATION = 30000L;
    private static final long FIRST_MOLE_DELAY = 400L;

    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex;
    private final Handler moleHandler;
    private final Runnable moleRunnable;
    private CountDownTimer gameTimer;
    private final Random random;
    private final ArrayList<Mole> moles;
    private final TextView scoreTextView;
    private final TextView timerTextView;
    private boolean isGameRunning;
    private final Context context;

    public GameLogic(Context context, ArrayList<ImageView> moleViews, TextView scoreText,
                     TextView timerText) {
        this.context = context;
        this.scoreTextView = scoreText;
        this.timerTextView = timerText;
        this.moles = new ArrayList<>();
        for (int i = 0; i < moleViews.size(); i++) {
            Mole mole = new Mole(i, moleViews.get(i));
            mole.getImageView().setImageResource(R.drawable.img_without_mole);
            mole.getImageView().setContentDescription(
                    context.getString(R.string.mole_hole_description, i + 1));
            moles.add(mole);
        }
        this.currentMoleIndex = -1;
        this.random = new Random();
        this.moleHandler = new Handler(Looper.getMainLooper());
        this.moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isGameRunning) {
                    return;
                }
                hideMole();
                showMole(pickRandomIndex());
                moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
            }
        };
    }

    // Reset the score, start the countdown and start the mole loop.
    public void startGame() {
        currentScore = 0;
        isGameRunning = true;
        currentMoleIndex = -1;
        hideAllMoles();
        updateScoreText();
        timeRemaining = (int) (GAME_DURATION / 1000);
        updateTimerText();
        startTimer();
        startMoleLoop();
    }

    // 30 seconds, one tick per second.
    public void startTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
        }
        gameTimer = new CountDownTimer(GAME_DURATION, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) Math.ceil(millisUntilFinished / 1000.0);
                updateTimerText();
            }

            @Override
            public void onFinish() {
                timeRemaining = 0;
                updateTimerText();
                endGame();
            }
        };
        gameTimer.start();
    }

    // Start the loop that moves the mole from hole to hole.
    public void startMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
        moleHandler.postDelayed(moleRunnable, FIRST_MOLE_DELAY);
    }

    // Removing the same callback twice is harmless.
    public void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
    }

    // Show the mole in one hole.
    public void showMole(int index) {
        if (index < 0 || index >= moles.size()) {
            return;
        }
        Mole mole = moles.get(index);
        mole.getImageView().setImageResource(R.drawable.img_with_mole);
        mole.setVisible(true);
        currentMoleIndex = index;
    }

    // Hide whichever mole is currently up.
    public void hideMole() {
        if (currentMoleIndex < 0 || currentMoleIndex >= moles.size()) {
            return;
        }
        Mole mole = moles.get(currentMoleIndex);
        mole.getImageView().setImageResource(R.drawable.img_without_mole);
        mole.setVisible(false);
        currentMoleIndex = -1;
    }

    // Refresh the score label.
    public void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.score_format, currentScore));
    }

    // Tapping a hole only scores if a mole is actually in it.

    public void onMoleTapped(int index) {
        if (!isGameRunning || index < 0 || index >= moles.size()) {
            return;
        }
        if (!moles.get(index).isVisible()) {
            return;
        }
        currentScore++;
        updateScoreText();
        hideMole();
    }

    public boolean isGameRunning() {
        return isGameRunning;
    }

    // Called from GameActivity.onDestroy so a dead screen cannot keep posting updates.

    public void dispose() {
        isGameRunning = false;
        stopMoleLoop();
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    // Pick a hole, never the one that is already occupied.
    private int pickRandomIndex() {
        int index = random.nextInt(moles.size());
        if (moles.size() > 1 && index == currentMoleIndex) {
            index = (index + 1 + random.nextInt(moles.size() - 1)) % moles.size();
        }
        return index;
    }

    private void hideAllMoles() {
        for (Mole mole : moles) {
            mole.getImageView().setImageResource(R.drawable.img_without_mole);
            mole.setVisible(false);
        }
        currentMoleIndex = -1;
    }

    private void updateTimerText() {
        timerTextView.setText(context.getString(R.string.timer_format, timeRemaining));
    }

    // Stop everything, then pass the score to PlayerActivity.
    private void endGame() {
        isGameRunning = false;
        stopMoleLoop();
        hideMole();
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
        Intent intent = new Intent(context, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_FINAL_SCORE, currentScore);
        context.startActivity(intent);
        if (context instanceof Activity) {
            ((Activity) context).finish();
        }
    }
}
