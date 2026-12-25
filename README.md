# 20243006980 – Assignment Two (Whack-a-Mole)

COMPX202 / Y05853 – Assignment Two. An Android implementation of the classic
Whack-a-Mole game, built from the UML class diagram, the UML state diagram and
the XML layout diagrams in the assignment specification.

* **Student ID:** 20243006980
* **Application ID:** `com.example.whackamole`
* **Language / tooling:** Java, Android Studio, Gradle (Kotlin DSL)
* **Minimum SDK:** 24 (Android 7.0) – **target SDK:** 36

## How to run

1. Clone the repository and open the folder in Android Studio.
2. Let Gradle sync (the project only needs `androidx.appcompat` and
   `androidx.constraintlayout`; both are pulled from Google Maven).
3. Run the `app` configuration on an emulator or a device running Android 7.0
   or newer.

Command line alternative:

```
./gradlew assembleDebug        # macOS / Linux
gradlew.bat assembleDebug      # Windows
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Screens

| Activity | Purpose |
| --- | --- |
| `MainActivity` | Banner plus the **Play Game** and **Leaderboard** buttons. |
| `GameActivity` | 3 × 3 grid of mole holes, a 30 second countdown and the running score. |
| `PlayerActivity` | Shows the final score, takes the player name and the avatar colour, then submits. |
| `LeaderboardActivity` | Top 5 scores, each row showing the avatar colour chosen by the player. |

Navigation follows the state diagram in the specification:

```
Main --Play--> Game --timer ends--> Player --Submit--> Leaderboard --Back--> Main
 |----------------Leaderboard---------------------------------------------------^
```

`GameActivity` and `PlayerActivity` call `finish()` when they hand over to the
next screen, so the system Back button always returns to `MainActivity` instead
of re-entering a finished game.

## Class design (Appendix D)

| Class | Responsibility |
| --- | --- |
| `Mole` | One hole: its index, the matching `ImageView`, and whether a mole is currently visible. |
| `Player` | A leaderboard entry: name, avatar `Drawable`, score (plus the avatar resource id, used to restore the entry from storage). |
| `GameLogic` | All game rules: the mole loop (`Handler` + `postDelayed`), the countdown (`CountDownTimer`), the score, and the hand-over to `PlayerActivity`. |
| `Leaderboard` | Singleton that keeps at most five players, sorted by score, and persists them with `SharedPreferences`. |

Two small, deliberate additions to the diagram are documented in the code:

* `GameLogic.onMoleTapped(int index)` – the class diagram shows the score being
  kept inside `GameLogic`, so the tap handling lives there too instead of in the
  activity.
* `GameLogic.dispose()` – cancels the `Handler` callbacks and the `CountDownTimer`
  in `onDestroy()` so a background game cannot keep running.

## Game rules

* The game lasts **30 seconds** (`CountDownTimer(30000, 1000)`).
* A mole appears in a random hole every 800 ms and hides again after that; the
  same hole is never used twice in a row.
* Tapping a visible mole scores **one point** and hides it immediately.
* When the timer reaches zero the game stops, the score is passed to
  `PlayerActivity` with an `Intent` extra, and the player can save the result.

## Leaderboard

* Only the **top five** scores are kept (`Leaderboard.MAX_LEADERBOARD_SIZE`),
  sorted from highest to lowest.
* Entries survive app restarts: name, score and avatar colour are stored in a
  `SharedPreferences` file (`whack_a_mole_leaderboard`) as JSON, so the list is
  rebuilt on the next launch.

## Project layout

```
app/src/main/java/com/example/whackamole/
    MainActivity.java  GameActivity.java  PlayerActivity.java  LeaderboardActivity.java
    GameLogic.java     Leaderboard.java   Mole.java            Player.java
    WhackAMoleApp.java        (Application subclass that gives Leaderboard a context)
app/src/main/res/
    layout/    activity_main.xml  activity_game.xml  activity_player.xml  activity_leaderboard.xml
    drawable/  banner, title, mole and hole images, button background
    values/    strings.xml  colors.xml  themes.xml
```

## Notes

* The purple used throughout the app is `#6750A4`, as specified in Appendix E.
* All strings live in `strings.xml`; no user-visible text is hard-coded in the
  layouts or in Java.
* Every major feature is a separate commit so the development history can be
  followed step by step.
