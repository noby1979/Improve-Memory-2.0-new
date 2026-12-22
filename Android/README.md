# Improve Memory 2 - Android edition

A native Android port of **Improve Memory 2.0** (School of Phenomenal Memory),
rebuilt from the original Windows application in this folder.

## What it does

The app trains memorization the same way the Windows program does: a series of
elements (text, numbers, pictures or playing cards) is shown one by one, you
memorize them, optionally solve a few arithmetic exercises, and then repeat the
elements in their original order.

- **Introductory Test** - 20 elements, 6 seconds each, exercises, recall.
- **Training** - same flow with your own options, no total time limit.
- **Exam** - a two-minute limit to view all elements, then graded results.
- **Cards Test** - memorize one or more shuffled decks, then pick the cards in order.
- **Test kinds** - Text and Digits, Pictures, or All Modules.
- **Options** - stored per test and per test kind, mirroring the original
  `Options.ini` (elements, timer, number range, modules, repeats, serial
  numbers, exercises).
- **Statistics** - every finished test is saved locally with a chart and history.

The word modules (`Modules/*.txt`), the pictures (`Pictures/*.jpg`) and the
welcome artwork come from the original application. The help content was ported
from the original `Improve_Memory_2.chm` manual.

Internet competition is **not** included: it depended on a server that no longer
exists. Everything else works completely offline.

## Install the APK

`ImproveMemory2.apk` is the ready-to-install build (debug-signed).

- On the phone: copy the APK over, tap it, allow "install unknown apps" for the
  file manager/browser when asked.
- With a connected device: `adb install -r ImproveMemory2.apk`

Requires Android 8.0 (API 26) or newer.

## Build from source

Open the `Android` folder in Android Studio and press Run, or from a terminal:

```
gradlew assembleDebug
```

The APK ends up in `app/build/outputs/apk/debug/app-debug.apk`.

The project uses plain Android Views (AppCompat), Java, and AGP 9.4.1. All
dependencies are ordinary AndroidX libraries.

## Project layout

```
app/src/main/java/com/sopm/improvememory/
  MainActivity, SetupActivity, MemorizeActivity, MathActivity,
  RecallActivity, ResultsActivity, StatisticsActivity,
  OptionsActivity, HelpActivity
  Element, TestKind, TestType, TestSettings, Options, Modules,
  ContentGenerator, Session, StatsRepo, PictureLoader,
  TimerRingView, BarChartView
app/src/main/assets/
  Modules/   word lists copied from the Windows app
  Pictures/  pictures copied from the Windows app
  PM.jpg     original welcome artwork
```

Package: `com.sopm.improvememory` - Application ID: `com.sopm.improvememory`
