# 20243006980 – Assignment Two: Whack-a-Mole

Android version of the Whack-a-Mole game for COMPX202. Java, `com.example.whackamole`,
minSdk 24, targetSdk 36.

## Running it

Open the folder in Android Studio and run the `app` configuration, or from the command
line:

```
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The only dependencies are `androidx.appcompat` and `androidx.constraintlayout`.

## Screens

* **MainActivity** – banner, Play Game and Leaderboard buttons.
* **GameActivity** – 3x3 holes, 30 second timer and the score.
* **PlayerActivity** – shows the final score, asks for a name and an avatar colour, Submit.
* **LeaderboardActivity** – top five results, best first.

Back from the leaderboard goes to Main; Game and Player call `finish()` when they move on,
so Back never reopens a finished game.

## Classes

* `Mole` – one hole: index, ImageView, whether a mole is visible.
* `Player` – one result: name, avatar drawable, score, plus the drawable id for saving.
* `GameLogic` – countdown (`CountDownTimer`), mole loop (`Handler` + `postDelayed`), score,
  and the hand-over to `PlayerActivity` when time is up.
* `Leaderboard` – singleton holding five players, sorted by score and saved with
  `SharedPreferences`.

`GameLogic` also has `onMoleTapped(int)` (tap handling belongs with the score) and
`dispose()` (cancels the handler and timer from `onDestroy`). Both are noted in the code.

## Game rules

30 seconds, one mole every 800 ms in a random hole (never the same hole twice in a row),
one point per hit, top five kept on disk.
