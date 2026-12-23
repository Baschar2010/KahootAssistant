# Installation auf dem Redmi Note 14 Pro (MIUI / HyperOS)

## 1. APK installieren

1. `outputs/quiz-assistant-release.apk` auf das Gerät übertragen (Kabel, Downloads,
   Cloud-Link oder QR).
2. Beim Öffnen der Datei "Installation aus unbekannten Quellen zulassen" bestätigen.
3. App installieren und öffnen.

## 2. Berechtigungen in der App

Die App zeigt vier Zeilen. "Öffnen" führt jeweils zu den Systemeinstellungen:

1. **Bildschirmzugriff** → "Quiz Assistant (Bildschirmlesen)" aktivieren.
   Ohne diesen Dienst funktioniert weder Textauslesen noch Antippen.
2. **Benachrichtigungen** → erlauben (für den dauerhaften Vordergrunddienst).
3. **Schwebender Knopf** → "Über anderen Apps anzeigen" erlauben (optional).
4. **Bildschirmaufnahme** → beim ersten Start das Systemdialog bestätigen.
   Diese Zustimmung gilt pro Aufnahme-Sitzung und muss nach einem Neustart ggf. erneut
   bestätigt werden.

## 3. MIUI/HyperOS-Besonderheiten

Damit der Hintergrunddienst und das Overlay nicht beendet werden:

- **Einstellungen → Apps → App verwalten → Quiz Assistant → Energiesparen:**
  "Keine Einschränkungen" wählen.
- **Autostart** für die App erlauben.
- Nach einem Systemupdate Berechtigungen prüfen — MIUI setzt Accessibility gelegentlich zurück.
- Wenn der schwebende Knopf nicht sichtbar ist: App neu öffnen und Overlay erneut erlauben.

## 4. Erste Nutzung

1. **Start** in der App drücken (oder den schwebenden Knopf benutzen).
2. Kahoot im geteilten Modus bzw. nach dem Verlassen der App öffnen.
3. Die Live-Anzeige zeigt erkannte Frage, Optionen und Lösungsvorschlag.
4. Automatisches Antippen erst einschalten, wenn die Erkennung zuverlässig funktioniert.

## 5. Deinstallation

Zuerst in den Android-Einstellungen den Accessibility-Service deaktivieren, dann die App
deinstallieren. Der schwebende Knopf verschwindet beim Deinstallieren automatisch.
