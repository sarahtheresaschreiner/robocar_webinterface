# Dokumentation RoboCar WebInterface

## Idee

Die Idee war eine Webseite zu bauen, die sich mit einem ESP-32 verbindet. Der ESP-32 ist in einem autonomen RoboCar verbaut. Auf der Webseite werden live Log-Daten des Fahrzeugs angezeigt und gespeichert. Außerdem wird von der Webseite aus das Fahrzeug neu gestartet. Die Daten werden in einer Datenbank gespeichert.

## Ausblick

Eine weitere Funktionalität die man Hinzufügen könnte, wäre das Anzeigen von Telemetrie-Daten der Fahrt. Außerdem könnte man durch die Geschwindigkeit und die Lenk-Manöver eine Karte zeichnen.

## Das RoboCar

Das RoboCar ist ein autonomes Fahrzeug, das von einem ESP-32 gesteuert wird. Es fährt selbstständig zu einem hellen Licht und weicht dabei Hindernissen aus.

## Kommunikation

Das ESP-32 ist mit dem Rechner über ein Socket verbunden. Der ESP-32 schickt Informationen, die kategorisiert sind und in Form von Zahlen-Codes kommen. Dabei ist die erste Ziffer die Kategorie. Kategorien sind z.B. Warnung, Fehler, Fahrtdaten, Car-Status etc.

## Zweck

Die Webseite soll zum einen beim Debugging des RoboCars helfen. Zum anderen soll sie die Blackbox Micro-Controller lüften, indem sie die Entscheidungen des Fahrzeugs anzeigt.

## Nutzungs/Demonstrations Limitationen

- Das Verbinden mit einem Fahrzeug funktioniert nur auf Windows
- Außerdem muss das WLAN-Profil "AutoWLAN" gespeichert sein

- Die Funktion der Live-Auslesung von gesendeten Log-Daten sowie ein Großteil der entsprechenden Seite "Live Dashboard" sind nur dann zu sehen, wenn ein Fahrzeug verbunden ist.
- Alte Fahrten sind zu jedem Zeitpunkt einzusehen.

## Erklärung zur KI-Nutzung zur Entwicklung

- JavaScript sowie die dazugehörigen Stellen im HTML wurden nach meiner Idee von KI umgesetzt. Dabei geht es vor allem darum, neue Logs und Status-Änderungen live anzuzeigen.
- Außerdem wurden die Methoden zum Verbinden, die auch das Windows-Terminal verwenden, von KI realisiert. Die Idee was passieren soll ist allerdings meine.
- Die restlichen Sachen wurden von mir selbst entwickelt und implementiert. KI wurde teilweise dafür genutzt, Fehler in meinem Code zu identifizieren oder um neue Funktionen/Methoden, die ich nutzen wollte, zu finden und zu verstehen.
- Außerdem wurde diese Dokumentation ab der nächsten Überschrift, nach meinen Vorstellungen, mit KI umgesetzt.

## Datenbank

FAHRT(id, dauerInSek, startTimestamp, erfolgreich)
LOG(id, fahrt, timestamp, code, zusatz)
KATEGORIE(id, bezeichnung, nr)
CODE(id, kategorie, codeNr, bezeichnung)

- Verwendet wird SQLite mit der Datei `database.sqlite`.
- Beim Erstellen des `SideManager` initialisiert der `FahrtenDatenbankManager` die Tabellen, falls sie noch nicht existieren.
- `LOG.fahrt` verweist auf `FAHRT.id`, `LOG.code` auf `CODE.id` und `CODE.kategorie` auf `KATEGORIE.id`.
- Die Fremdschlüsselprüfung wird bei jeder Datenbankverbindung eingeschaltet.
- Fahrt- und Log-Zeitstempel werden als Text gespeichert. Die Zeitwerte werden für die Anzeige in Datum und Uhrzeit umgewandelt.

## Seiten

- `/` – Live Dashboard
- `/fahrten` – Übersicht gespeicherter Fahrten
- `/fahrten/{id}` – Details und Logs einer Fahrt
- `/kategorien` – Kategorien und Log-Codes

### Home ("Live Dashboard")

- Button verbinden
- Indikator verbunden
- Indikator fährt
- Ampel-Indikator Status Fahrzeug
- Laufende Log-Ausgabe mit Zeit, Kategorie und Beschreibung
- Filter für die Logs nach Kategorie
- Buttons zum Starten und Stoppen einer Fahrt sowie zum Trennen

### Fahrten

- Liste der gespeicherten Fahrten, neueste zuerst
- Angezeigt werden Datum, Uhrzeit, Dauer und ob das Ziel erreicht wurde
- Durch Anklicken einer Fahrt werden deren Details und Logs geöffnet

### Fahrten\id

- Einzelne Fahrt
- Datum, Dauer und Erfolg der Fahrt sowie zugehörige Logs anschauen
- Logs können nach Info-, Warnungs- und Fehlerkategorie gefiltert werden

### Kategorien

- Liste der Kategorien/Codes und ihrer Nummern (als Cheatsheet)
- Formular zum Hinzufügen neuer Codes
- Button zum Löschen des Codes

## Technische Umsetzung der Anwendung

### Server und Routen

- `App.main()` erstellt den `SideManager`, startet Javalin und übergibt die Routen-Konfiguration aus `AppConfig`.
- Der Webserver läuft auf Port `7070`; die Anwendung ist lokal unter `http://localhost:7070` erreichbar.
- Die Handler verarbeiten HTTP-Anfragen, holen die benötigten Daten aus dem `SideManager` und rendern die passenden JTE-Templates.
- `GET /status` liefert Verbindungsstatus, Fahrzeugstatus und Fahrzustand als JSON.
- `GET /logs?after=N` liefert die Log-Zeilen ab dem angegebenen Index als gerendertes HTML zurück.
- `POST /verbinden`, `/fahrten/verbinden`, `/fahrten/{id}/verbinden` und `/kategorien/verbinden` starten den Verbindungsversuch und leiten anschließend auf die jeweilige Seite zurück.
- `POST /trennen` trennt die Verbindung und leitet zum Dashboard zurück.
- `POST /fahrt_starten` und `POST /fahrt_stoppen` starten beziehungsweise beenden eine Fahrt.
- `POST /addCode` fügt einen Log-Code hinzu; `POST /deleteCode/{id}` löscht ihn.

### Darstellung und Live-Aktualisierung

- Die Seiten werden mit JTE-Templates aus `src/main/resources` gerendert. Die jeweiligen HTML-Handler übergeben dafür Werte wie Verbindungsstatus, Fahrten, Kategorien und Logs.
- Das JavaScript `live-status.js` fragt `/status` einmal pro Sekunde ab und aktualisiert Verbindungsanzeige und Ampel.
- Auf dem Dashboard fragt eingebettetes JavaScript `/logs` ebenfalls regelmäßig ab. Der Parameter `after` sorgt dafür, dass nur neue Logs angefordert und angehängt werden.
- Die Log-Filter blenden Zeilen anhand ihrer Kategorie ein oder aus. 
- Das Layout und die Gestaltung verwenden Tailwind CSS, es liegt lokal, damit es nicht beim Trennen des WLANs verloren geht.

### Verbindung und Fahrtsteuerung

- Beim Verbinden versucht `SideManager` unter Windows, mit `netsh wlan` das gespeicherte WLAN-Profil `AutoWLAN` zu aktivieren und sich damit zu verbinden. Die eigentliche Fahrzeugverbindung wird anschließend über den WebSocket-Endpunkt `/car` hergestellt.
- Beim Trennen wird eine gegebenenfalls laufende Fahrt als nicht erfolgreich beendet, eine Abschiedsnachricht gesendet und die WLAN-Verbindung getrennt. Der Verbindungsstatus wird beim Schließen des WebSockets aktualisiert.
- Beim manuellen Fahrtstart wird die bisherige aktuelle Log-Liste geleert, ein Startzeitpunkt gespeichert und `"START"` an das Fahrzeug gesendet.
- Beim Fahrtende wird die Dauer berechnet und die Fahrt mit ihrem Erfolg gespeichert. Die während der Fahrt gesammelten Logs erhalten die Fahrt-ID und werden ebenfalls in der Datenbank gespeichert.
- Die vom Fahrzeug empfangenen Statuscodes setzen den Ampelstatus: `0` für Info/Grün, `1` für Warnung und `2` für Fehler. Die Codes `0005`, `0006` und `0007` stehen für Fahrtbeginn, erfolgreiches Fahrtende und Fahrtende wegen eines Fehlers.
- Ein Stopp kann vom Fahrzeug sowie vom Dashboard ausgesprochen werden.

### Kategorien und Log-Codes

- Ein Log-Code setzt sich aus einem Kategorie-Prefix und einer Code-Nummer zusammen.
- Beim Hinzufügen zerlegt `SideManager` den eingegebenen Code in Prefix und Nummer, sucht damit die Kategorie und speichert den Code samt Bezeichnung.
- Beim Empfang eines Logs wird der Code in der Datenbank nachgeschlagen, damit auf der Oberfläche Kategorie und Beschreibung angezeigt werden können. Ein optionaler Zusatz aus der Fahrzeugnachricht wird am Log gespeichert und angezeigt.

## WebSocket Verbindung

- Beim Verbinden wird das Fahrzeug als verbunden markiert
- Nachrichten des Fahrzeugs werden in Echtzeit empfangen und zunächst für die aktuelle Fahrt gesammelt
- Beim Trennen wird die Verbindungsanzeige auf getrennt gesetzt
- Die Verbindung wird außerdem über die Live-Status-Abfrage "/status" überwacht, um Änderungen live anzuzeigen.

### Technische Umsetzung

- In `AppConfig` wird der WebSocket-Endpunkt `/car` registriert. Dort werden die Ereignisse Verbinden, Nachricht, Trennen und Fehler an den `CarWebSocketHandler` weitergeleitet.
- Der `CarWebSocketHandler` leitet die Ereignisse an den `SideManager` weiter. Beim Verbinden speichert dieser den WebSocket-Kontext und sendet `"Welcome."` an das Fahrzeug. Beim Trennen setzt er den Verbindungsstatus zurück.
- Eingehende Nachrichten werden in `SideManager.addLog()` verarbeitet. Der Nachrichtencode und ein optionaler Zusatz werden ausgelesen; daraus wird ein `Log` mit Zeitstempel erstellt und der aktuellen Log-Liste hinzugefügt.
- Codes aktualisieren außerdem den Fahrzeugstatus. Die Codes `0005`, `0006` und `0007` markieren Fahrtstart beziehungsweise Fahrtende und werden entsprechend verarbeitet.
- Beim Fahrtende wird eine neue `Fahrt` in der Datenbank angelegt und die während der Fahrt gesammelten Logs werden dieser Fahrt zugeordnet und gespeichert.
- Die Oberfläche fragt `/status` regelmäßig nach Verbindungs- und Fahrzeugstatus ab. Neue Log-Einträge werden separat über `/logs` abgerufen.
