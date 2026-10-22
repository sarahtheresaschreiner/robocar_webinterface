# Bauplan ROBOCAR-Webinterface

## Projektbasis

- [x] Javalin-Projekt anlegen
- [x] Git-Repo anlegen und verbinden
- [x] `AppConfig`: Seiten anlegen
- [x] Handler anlegen
- [x] HTML-Landing-Seiten erstellen
- [x] HTML-Seiten im Handler verbinden

## Datenbank

- [] Tabellen in SQL anlegen (`Databasesettings.java`)
- [x] DatenbankManager (`.java`) erstellen
    - [x] Konstruktor
- [x] Fahrt fertig planen
- [x] + im Konstruktor verwirklichen
- [x] Java-Modell
    - [x] Fahrt
    - [x] Log
    - [x] Kategorie
    - [x] Code
- [x] Datenbank-Funktionen in `DatenbankManager.java` (`INSERT`, `SELECT`, `DELETE`)
    - [x] Methoden für Kategorie
    - [x] ... für Log
    - [x] ... für Code
    - [x] ... für Fahrt

## HTML-Seiten

- [x] Home-Seite
    - [x] Schön-Design
    - [x] Dummy-Funktion/Daten
- [x] Fahrten
    - [x] Schön-Design
    - [x] Dummy-Funktion/Daten
- [x] Fahrten/{id}
    - [x] Design
- [x] Kategorien
    - [x] Design

## Datenbank-Funktionen auf die Webseite bringen

- Zusätzliche Funktionen für die Seiten
    - [] Zusätzliche Funktionen Home
    - [] ... Fahrten
    - [] ... Fahrten/{id}
    - [] ... Kategorien
- [] Datenbankfunktionen anwenden
    - []

## ESP-Connection

- [] Verbindung aufbauen
- []
- []

## Anleitung: SQLite-Tabellen anlegen und Musterdaten ersetzen

### Aktueller Stand

1. Als SQLite-Treiber wird die Abhängigkeit `org.xerial:sqlite-jdbc` aus der `pom.xml` verwendet.
2. `Databasesettings.java` enthält momentan nur den Dateinamen:
    `public static final String name = "database.sqlite";`.
3. Die Datei `database.sqlite` wird beim ersten Öffnen der Datenbank automatisch angelegt. Sie liegt im aktuellen Arbeitsordner, in der Regel im Projekt-Hauptordner.
4. Die Tabelle `schueler` wird im Konstruktor von `SchuelerDatenbankManager` bzw. `FahrtenDatenbankManager` mit `CREATE TABLE IF NOT EXISTS` angelegt.
5. Es existiert bisher noch keine echte Tabelle für Fahrten. Die Route `/fahrten` zeigt deshalb aktuell nur Text aus dem Handler und liest keine Datenbankdaten.

### Vorgehen für eine neue Tabelle

1. **Datenmodell festlegen**
    Vor dem SQL festlegen, welche Werte eine Fahrt braucht, zum Beispiel `id`, `ziel`, `datum`, `kilometer` und `zweck`. Für jede Spalte den Java-Typ, den SQL-Typ und `NULL`/`NOT NULL` entscheiden.

2. **Tabelle im zuständigen Datenbank-Manager anlegen**
    Im Konstruktor von `FahrtenDatenbankManager` direkt nach der Verbindung ein weiteres `CREATE TABLE IF NOT EXISTS` ergänzen. Beispiel:

    ```java
    String sql = "CREATE TABLE IF NOT EXISTS fahrten ("
              + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
              + "ziel TEXT NOT NULL, "
              + "datum TEXT NOT NULL, "
              + "kilometer INTEGER NOT NULL, "
              + "zweck TEXT NOT NULL"
              + ");";
    stmt = conn.createStatement();
    stmt.execute(sql);
    ```

    `IF NOT EXISTS` verhindert, dass die Tabelle bei jedem Serverstart erneut angelegt wird. Werden später Spalten geändert, reicht das nicht aus; dann eine Migration schreiben oder die lokale Datenbankdatei neu erzeugen.

3. **Nur einen zuständigen Manager verwenden**
    `SchuelerDatenbankManager` und `FahrtenDatenbankManager` enthalten momentan dasselbe `schueler`-Schema. Für Schüler den `SchuelerDatenbankManager`, für Fahrten den `FahrtenDatenbankManager` verwenden. Die doppelten Tabellen-Definitionen später zusammenführen oder eine davon entfernen, damit Änderungen nicht nur an einer Stelle landen.

4. **Java-Modell erstellen oder erweitern**
    Für die neue Tabelle eine Klasse wie `Fahrt` unter `src/main/java/de/combinator/models/` anlegen. Die Felder müssen zu den Spalten passen, zum Beispiel `int id`, `String ziel`, `String datum`, `int kilometer` und `String zweck`.

5. **Datenbankfunktionen ergänzen**
    Im Manager mindestens diese Methoden ergänzen:
    - `addFahrt(...)` mit `INSERT INTO fahrten (...) VALUES (?, ...)`
    - `getFahrtById(int id)` mit `SELECT ... WHERE id = ?`
    - `getAllFahrten()` mit `SELECT * FROM fahrten`
    - `deleteFahrtById(int id)` mit `DELETE FROM fahrten WHERE id = ?`

    Für Werte immer `PreparedStatement` und Platzhalter (`?`) verwenden. Nach `INSERT`, `UPDATE` oder `DELETE` `executeUpdate()` benutzen; für `SELECT` `executeQuery()`.

6. **Pflichtwerte beim Einfügen setzen**
    Jede Spalte mit `NOT NULL` muss vor `executeUpdate()` gesetzt werden. Das gilt auch für `Schueler.klasse`: In den aktuellen Tests wird `klasse` nicht gesetzt, obwohl die Tabelle die Spalte als `NOT NULL` definiert. Beim echten Einfügen deshalb immer `vorname`, `nachname` und `klasse` befüllen.

7. **Route mit der Datenbank verbinden**
    Im `FahrtenListeHTMLHandler` einen `FahrtenDatenbankManager` erzeugen, `getAllFahrten()` aufrufen und die Liste an das Template übergeben. In `fahrten_liste.jte` anschließend über diese Liste iterieren. Die aktuelle Variable `zweck` ist nur Musterausgabe und ersetzt keine Datenbankabfrage.

8. **Musterdaten entfernen**
    Die Namen in `SchuelerDatenbankMangerTest.java` (`Max Mustermann`, `Alice Wonderland` usw.) sind Testdaten und werden nicht dauerhaft in die Anwendung eingefügt. Für eine saubere lokale Datenbank die Datei `database.sqlite` bei beendetem Server löschen. Beim nächsten Erzeugen eines Managers werden die Tabellen automatisch neu angelegt.

9. **`Databasesettings.java` anpassen (optional)**
    Für die erste Tabelle ist dort keine weitere Änderung nötig. Nur den Dateinamen ändern, wenn eine andere Datenbankdatei gewünscht ist, zum Beispiel:

    ```java
    public static final String name = "robocar.sqlite";
    ```

    Danach wird eine neue Datei verwendet. Tabellen-Definitionen gehören nicht in `Databasesettings.java`, sondern in den Datenbank-Manager oder später in separate SQL-Migrationen.

10. **Testen**
     Mit `mvn test` die Datenbanktests ausführen. Vor jedem Test löscht `SchuelerDatenbankMangerTest` die Datei `database.sqlite`; das ist absichtlich so, damit jeder Test mit einer leeren Datenbank startet. Für Fahrten analog Tests für Anlegen, Auslesen, Auflisten und Löschen schreiben.

### Checkliste für jede neue Tabelle

- [] Tabelle und Spalten fachlich festgelegt
- [] `CREATE TABLE IF NOT EXISTS` im richtigen Manager ergänzt
- [] Java-Modell angelegt
- [] `INSERT`, `SELECT`, `DELETE` und benötigte weitere Methoden ergänzt
- [] Pflichtfelder vor dem Insert gesetzt
- [] Handler und JTE-Template mit echten Daten verbunden
- [] Musterdaten aus der Anzeige entfernt
- [] Datenbankdatei bei Schemaänderung gelöscht oder Migration ausgeführt
- [] `mvn test` erfolgreich ausgeführt
