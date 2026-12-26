# Jarvis DE Open

Ein deutschsprachiger Sprachassistent für Android ab Version 8. Diese eigenständige Weiterentwicklung von [judejulius/jarvis](https://github.com/judejulius/jarvis) konzentriert sich auf kurze deutsche Sprachbefehle und eine eingeschränkte Telefonsteuerung.

**Stand vom 26. Dezember 2026** · V20 (0.20.0) · Entwicklungsstand · GPL-3.0-only

## Sprachbefehle ausprobieren

| Gesprochener Befehl | Gewünschte Aktion |
| --- | --- |
| „Öffne die App Kalender“ | Eine installierte App über ihren Namen suchen und öffnen |
| „Gehe zurück“ | Android-Zurück auslösen |
| „Weiter“ | Nach links wischen, etwa zum nächsten Bild |
| „Scrolle runter“ | Die Seite nach unten bewegen |
| „Pause“ | Die Medienwiedergabe pausieren |
| „Wie voll ist der Akku?“ | Den Akkustand ansagen |

Die Erkennung der deutschen Befehle steht in [GermanCommands.kt](app/src/main/java/com/jarvis/assistant/router/GermanCommands.kt). Wie eine App auf eine Geste reagiert, hängt von der jeweiligen Oberfläche ab.

## Datenschutz und Grenzen

* Aktiviere die optionale Eingabehilfe „Jarvis Telefonsteuerung“ nur für Gesten und Navigation. Der Dienst kann Gesten auslösen. In der [Konfiguration](app/src/main/res/xml/accessibility_service_config.xml) sind das Lesen von Fensterinhalten und Bildschirmaufnahmen deaktiviert.
* Die deutsche Spracherkennung verwendet den Android-Sprachdienst und kann eine Internetverbindung benötigen. Je nach gewähltem Dienst können Sprache oder Anfragen an externe Anbieter gehen. Verwende für Tests keine vertraulichen Inhalte.
* Die Bausteine für lokale Stimmprofile und mehrstufige Aufgaben sind experimentell. Sie sind in diesem Stand noch nicht vollständig in die Bedienoberfläche eingebunden. Der Quellcode enthält keine Sprachproben, persönlichen Profile oder Modellgewichte.
* Einzelne Texte sind weiterhin englisch. Es gibt keine Freigabe für einen bestimmten Gerätetyp oder eine Zusage, dass alle Befehle funktionieren.

## Projekt bauen

Öffne das Projektverzeichnis in Android Studio. Der Build ist auf JDK 21, Android SDK Platform 35, Build Tools 35.0.0 und den enthaltenen Gradle-Wrapper 8.11.1 ausgelegt. Beim ersten Start lädt Gradle Abhängigkeiten und das Projekt die geprüfte sherpa-onnx-Bibliothek herunter.

Unter Windows in PowerShell im Projektordner ausführen

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
~~~

Unter Linux oder macOS

~~~sh
sh gradlew :app:testDebugUnitTest :app:assembleDebug
~~~

Die Debug-APKs entstehen in `app/build/outputs/apk/debug/`. Die App verwendet dieselbe Paket-ID wie das Ausgangsprojekt. Signaturen können abweichen. Verwende für Tests ein separates Gerät oder einen Emulator mit gesicherten Testdaten.

Für die optionale lokale Textgenerierung benötigt der Build zusätzlich Android NDK, CMake und Git. Setze `ANDROID_NDK_HOME` auf den NDK-Ordner und rufe unter Linux vor dem Build `bash scripts/build-llama-android.sh arm64-v8a` für ein ARM64-Gerät auf. Das Skript bezieht den Quellcode von [llama.cpp](https://github.com/ggml-org/llama.cpp). Sprach- und Textmodelle werden separat benötigt.

## Mitwirken

Die deutsche Fassung betreut [@benjaminmagister-star](https://github.com/benjaminmagister-star). Hilfreich sind reproduzierbare Fehlerberichte mit Android-Version, gesprochenem Beispiel und erwartetem Verhalten. Anonymisiere Namen und verwende Beispieldaten. Bitte weder Audioaufnahmen noch Schlüssel, private Bildschirmfotos oder vollständige Protokolle veröffentlichen. Ergänze bei Änderungen an der Befehlszuordnung möglichst einen Test in `app/src/test/`.

## Herkunft und Lizenz

Die Anpassungen sind in [Änderungen](AENDERUNGEN.md) dokumentiert. Das Projekt steht unter [GPL-3.0-only](LICENSE). Die [ursprünglichen Hinweise](NOTICE) einschließlich der MIT-Hinweise bleiben erhalten. Für den Gradle-Wrapper gilt die [Apache-Lizenz 2.0](LICENSES/Apache-2.0.txt). Bibliotheken und separat bezogene Modelle behalten ihre jeweiligen Lizenzen.

## Acknowledgements
Jarvis is built on these open-source projects and models. Each keeps its own licence.

| Project | Used for | Licence |
|---|---|---|
| [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) | On-device wake word, speech recognition and text-to-speech engine | Apache-2.0 |
| [Kokoro-82M](https://huggingface.co/hexgrad/Kokoro-82M) | The voice | Apache-2.0 |
| [Zipformer keyword spotter](https://k2-fsa.github.io/sherpa/onnx/kws/index.html) (gigaspeech 3.3M) | "Hey Jarvis" detection | See model page |
| [Kroko streaming Zipformer](https://github.com/k2-fsa/sherpa-onnx/releases/tag/asr-models) | Speech recognition | See model page |
| [Anthropic Java SDK](https://github.com/anthropics/anthropic-sdk-java) | Claude API | MIT |
| [OkHttp](https://github.com/square/okhttp) | OpenAI-compatible APIs | Apache-2.0 |
| [Apache Commons Compress](https://commons.apache.org/proper/commons-compress/) | Unpacking model downloads | Apache-2.0 |
| [Material Components](https://github.com/material-components/material-components-android) | UI | Apache-2.0 |

The voice and speech models aren't included in this repository. The app downloads them from the sherpa-onnx releases on first use.

*Jarvis is an independent project. It is not affiliated with or endorsed by Marvel, Disney, Anthropic, OpenAI or Google.*
