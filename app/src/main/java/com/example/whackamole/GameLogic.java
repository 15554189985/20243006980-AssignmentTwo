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
 * All of the rules of Whack-a-Mole live here.
 *
 * <p>The class owns the 30 second countdown, the loop that pops a mole out of a random hole and the
 * current score. It deliberately knows nothing about layouts: the activity hands it the nine
 * ImageViews and the two TextViews, and it keeps them up to date.</p>
 *
 * <p>Timing uses a {@link Handler} plus a {@link CountDownTimer} rather than {@code Thread.sleep()}
 * or a plain {@code Timer}, because both of those either block the UI thread or need extra
 * synchronisation to touch views safely.</p>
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

    /**
     * @param context      the running GameActivity, used to start the next screen when time is up
     * @param moleViews    the nine ImageViews of the 3 x 3 board, in reading order
     * @param scoreText    the TextView that shows "Score: n"
     * @param timerText    the TextView that shows "Timer: n"
     */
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

    /** Resets the score, starts the countdown and starts popping moles out of the holes. */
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

    /** Thirty ticks, one per second; when the last tick fires the game is over. */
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

    /** Schedules the repeating runnable that moves the mole from hole to hole. */
    public void startMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
        moleHandler.postDelayed(moleRunnable, FIRST_MOLE_DELAY);
    }

    /** Stops the mole loop; safe to call more than once. */
    public void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
    }

    /** Draws a mole in the given hole. */
    public void showMole(int index) {
        if (index < 0 || index >= moles.size()) {
            return;
        }
        Mole mole = moles.get(index);
        mole.getImageView().setImageResource(R.drawable.img_with_mole);
        mole.setVisible(true);
        currentMoleIndex = index;
    }

    /** Takes the mole off the board again, if there is one. */
    public void hideMole() {
        if (currentMoleIndex < 0 || currentMoleIndex >= moles.size()) {
            return;
        }
        Mole mole = moles.get(currentMoleIndex);
        mole.getImageView().setImageResource(R.drawable.img_without_mole);
        mole.setVisible(false);
        currentMoleIndex = -1;
    }

    /** Refreshes the score label; called every time the score changes. */
    public void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.score_format, currentScore));
    }

    /**
     * Called by the activity when the player touches one of the nine holes. Only a hole that
     * currently holds a mole scores a point.
     *
     * @param index the hole that was tapped, 0 to 8
     */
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

    /**
     * Stops every scheduled callback. The GameActivity calls this when it is destroyed so that a
     * finished screen can never keep posting mole updates.
     */
    public void dispose() {
        isGameRunning = false;
        stopMoleLoop();
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    /** Picks a hole at random, avoiding the hole the mole is standing in right now. */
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

    /** Stops the clocks, clears the board and hands the score over to the PlayerActivity. */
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
