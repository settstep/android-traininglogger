# TrainingLogger

[Deutsche Version](#deutsch)

An Android app for logging your workouts. You put exercises together into training plans, start a plan and record your sets. The app works offline and has no internet permission.

The app is at an early stage of development (before 1.0.0). Its user interface is currently in German only.

## Features

- **Exercises:** create, edit and delete exercises with a name and a description.
- **Training plans:** create, edit and delete plans, and choose the order of their exercises.
- **Training:** start a saved plan and record sets with repetitions, weight, time, distance and notes.
- **History:** look at past trainings with all their sets.
- **Export:** save all exercises, plans and trainings as one JSON file, for example to analyse them in Python.

## Planned

These features are not available yet:

- Sets, repetitions, time, colour, warm-up and rest for each exercise in a plan
- Guided training with a countdown
- Correcting sets in past trainings
- Voice announcements and sounds
- Exporting only the trainings of selected plans
- Selecting several exercises at once, and importing and exporting exercises

## Installation

The app requires Android 10 or newer. There is no ready-made app file (APK) yet, so you have to build the app yourself:

1. Clone this repository and open it in Android Studio.
2. Connect your phone with USB debugging enabled, or start an emulator.
3. Run the `app` configuration.

To build and test on the command line, you need the Android SDK and a Java installation:

```sh
sh gradlew assembleDebug
sh gradlew testDebugUnitTest
```

The app is written in Kotlin with Jetpack Compose and stores its data in a local Room database.

## License

[MIT](LICENSE)

---

## Deutsch

Eine Android-App zum Aufzeichnen deiner Trainings. Du stellst Übungen zu Trainingsplänen zusammen, startest einen Plan und trägst deine Sätze ein. Die App funktioniert offline und hat keine Internet-Berechtigung.

Die App ist in einem frühen Entwicklungsstand (vor 1.0.0). Die Oberfläche gibt es bisher nur auf Deutsch.

### Funktionen

- **Übungen:** Übungen mit Name und Beschreibung anlegen, bearbeiten und löschen.
- **Trainingspläne:** Pläne anlegen, bearbeiten und löschen und die Reihenfolge der Übungen festlegen.
- **Training:** Einen gespeicherten Plan starten und Sätze mit Wiederholungen, Gewicht, Zeit, Distanz und Notizen eintragen.
- **Verlauf:** Bisherige Trainings mit allen Sätzen ansehen.
- **Export:** Alle Übungen, Pläne und Trainings als eine JSON-Datei speichern, zum Beispiel zur Auswertung in Python.

### Geplant

Diese Funktionen gibt es noch nicht:

- Sätze, Wiederholungen, Zeit, Farbe, Aufwärmphase und Pause für jede Übung im Plan
- Geführtes Training mit Countdown
- Sätze in bisherigen Trainings korrigieren
- Sprachansagen und Töne
- Nur die Trainings ausgewählter Pläne exportieren
- Mehrere Übungen auf einmal auswählen sowie Übungen importieren und exportieren

### Installation

Die App benötigt Android 10 oder neuer. Eine fertige App-Datei (APK) gibt es noch nicht, du musst die App also selbst bauen:

1. Klone dieses Repository und öffne es in Android Studio.
2. Schließe dein Handy mit aktiviertem USB-Debugging an oder starte einen Emulator.
3. Starte die Konfiguration `app`.

Zum Bauen und Testen auf der Kommandozeile brauchst du das Android SDK und eine Java-Installation:

```sh
sh gradlew assembleDebug
sh gradlew testDebugUnitTest
```

Die App ist in Kotlin mit Jetpack Compose geschrieben und speichert ihre Daten in einer lokalen Room-Datenbank.

### Lizenz

[MIT](LICENSE)
