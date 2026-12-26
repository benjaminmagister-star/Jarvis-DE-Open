# Änderungen der deutschen Fassung

Am 26. Dezember 2026 als eigenständiger Quellstand der deutschen Fassung V20 zusammengestellt. Grundlage ist [Jarvis von Mohammad Joud Julius](https://github.com/judejulius/jarvis) mit dem im Ausgangsarchiv genannten Stand `855bdd08be349218248a878b9124d2a02f5cbc4e`. Die Pflege dieser Fassung liegt bei [@benjaminmagister-star](https://github.com/benjaminmagister-star). Das ursprüngliche Projekt wird unabhängig davon betreut.

## Unterschiede zum Ausgangsprojekt

* Deutsche Ressourcen, deutsche Systemstimme und erweiterte deutsche Befehlsvarianten für Navigation, Medien und App-Start.
* Bei mehrdeutigen App-Namen kann eine Bestätigung erforderlich sein. Die Gestensteuerung prüft die Richtung und den Sperrzustand des Geräts.
* Die Konfiguration der Eingabehilfe schließt Fensterinhalte und Bildschirmaufnahmen aus. Kontaktzugriff, direktes Anrufen, Telefonstatus und der externe Termux-Befehl wurden aus dem Manifest entfernt. Für nicht direkt unterstützte Telefonbefehle ist der automatische Übergang zur modellgesteuerten Ausführung abgeschaltet.
* Ergänzungen für Rauschunterdrückung, lokale Stimmprofile und zeitlich begrenzte Aufgaben. Die letzten beiden Funktionen sind noch in Entwicklung.
* Anpassungen an den Tests für deutsche Meldungen und die Initialisierung von Sprache und Hintergrunddienst.

## Aufbereitung des Quellstands

Die zuvor beim Build erzeugten Änderungen sind direkt in den Quelldateien enthalten. Neutrale Beispielnamen, eine feste Prüfsumme für Gradle und Ausschlüsse für lokale Daten erleichtern die Weitergabe. Der Quellstand enthält keine früheren Arbeitsarchive, privaten Signierabläufe, Binärpakete der App oder vortrainierten Modelle. Der Gradle-Wrapper ist enthalten.

Der experimentelle Test der Sprechererkennung verwendet bei Bedarf das [3D-Speaker-Modell](https://github.com/k2-fsa/sherpa-onnx/releases/download/speaker-recongition-models/3dspeaker_speech_campplus_sv_en_voxceleb_16k.onnx) aus den sherpa-onnx-Veröffentlichungen. Der erwartete SHA-256-Wert lautet `98daf9bcf1c8abf3db374fec4c27a5eda7c58705bb3f180d057b085a72a88bb5`. Der lokale Zielpfad ist `app/src/main/assets/owner_voice/model.onnx`. Prüfe vor dem Bezug die Modellbedingungen. Für den normalen Debug-Build ist das Modell nicht erforderlich.
