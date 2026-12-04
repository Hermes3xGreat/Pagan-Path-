# Pagan Path

An Android app about the pre-Christian religions of Europe: Norse & Germanic, Celtic, Hellenic, Slavic and Roman.

## Features (v0.1)
- First-launch questionnaire that suggests a tradition (retake any time from Home or About).
- For each tradition: overview and history, an evidence note (historical vs. modern reconstruction), gods, step-by-step rituals, festivals and sacred texts, with sources.
- Festival calendar across all five traditions, sorted from today, with filters.
- Hymns & prayers library with search and filters (public-domain translations, credited).
- 25 spiritual teachers (Pythagoras, Plato, the Stoics, the Neoplatonists, the Druids, the Völva...) with key teachings and quotations.
- The Rite of Honors (Eric Claussen), a modern Platonist liturgy, rendered with speaker parts.
- Optional "Read more on Plato Scroll" links.
- An introduction to paganism (and how the old religions were demonised) and a Common Misconceptions page (`intro.json`, `misconceptions.json`).

## Editing content
All content is plain JSON in `app/src/main/assets/content/`:
- `norse.json`, `celtic.json`, `hellenic.json`, `slavic.json`, `roman.json`: one file per tradition.
- `teachers.json`: the spiritual teachers.
- `quiz.json`: onboarding questions; each answer adds weights to tradition ids.
- `links.json`: "Read more" links, keyed by text id or teacher id. Delete an entry to hide its button.

Ritual and festival `basis` is one of `historical`, `reconstructed` or `modern`.
A ritual `script` uses `## Heading`, `[direction]`, `OFFICIANT: ...` and `ALL: ...` lines.

## Building
Open the folder in Android Studio (Ladybug or newer) and press Run, or from a terminal:

    ./gradlew assembleDebug

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
The included GitHub Actions workflow builds the same APK on every push.

Tech: Kotlin 2.0, Jetpack Compose (Material 3), Navigation Compose, kotlinx.serialization. minSdk 26, targetSdk 34.

## Rights
Texts are public domain or newly written for this app, as credited on each page.
The Rite of Honors is © Eric Claussen and is included with credit; get the author's permission before distributing the app publicly.
