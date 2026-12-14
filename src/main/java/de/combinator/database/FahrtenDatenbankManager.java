package de.combinator.database;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import de.combinator.models.Code;
import de.combinator.models.Fahrt;
import de.combinator.models.Kategorie;
import de.combinator.models.Log;


public class FahrtenDatenbankManager {

    private String name = Databasesettings.name;

    // Konstruktor: stellt beim ersten Aufruf sicher, dass die Tabelle existiert.
    public FahrtenDatenbankManager() {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.createStatement();
            String sql = "CREATE TABLE IF NOT EXISTS kategorie ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "bezeichnung TEXT NOT NULL, "
                + "nr INTEGER NOT NULL"
                + ");";
            stmt.execute(sql);

            sql = "CREATE TABLE IF NOT EXISTS code ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "kategorie INTEGER NOT NULL, "
                + "codeNr INTEGER NOT NULL, "
                + "bezeichnung TEXT NOT NULL, "
                + "FOREIGN KEY (kategorie) REFERENCES kategorie(id)"
                + ");";
            stmt.execute(sql);

            sql = "CREATE TABLE IF NOT EXISTS fahrt ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "dauerInSek INTEGER NOT NULL, "
                + "startTimestamp TEXT NOT NULL, "
                + "erfolgreich BOOLEAN NOT NULL CHECK (erfolgreich IN (0, 1))"
                + ");";
            stmt.execute(sql);

            sql = "CREATE TABLE IF NOT EXISTS log ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "fahrt INTEGER NOT NULL, "
                + "timestamp TEXT NOT NULL, "
                + "code INTEGER NOT NULL, "
                + "zusatz TEXT, "
                + "FOREIGN KEY (Fahrt) REFERENCES fahrt(id), "
                + "FOREIGN KEY (code) REFERENCES code(id)"
                + ");";
            stmt.execute(sql);

        } catch (SQLException e) {
            throw new RuntimeException("Initialisierung schlug fehl", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    private Connection getConnection() throws SQLException {
        String url = "jdbc:sqlite:" + name;
        Connection conn = DriverManager.getConnection(url);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            conn.close();
            throw e;
        }
        return conn;
    }

    // Schließt ResultSet, Statement und Connection in der richtigen Reihenfolge.
    private void closeResources(ResultSet rs, Statement stmt, Connection conn) {
        try { if (rs != null) rs.close(); } catch (SQLException e) { e.printStackTrace(); }
        try { if (stmt != null) stmt.close(); } catch (SQLException e) { e.printStackTrace(); }
        try { if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }
    }

    // kategorie
    public Kategorie getKategorieById(int id){
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            // ? ist ein Platzhalter – sicherer als den Wert direkt in den String zu schreiben.
            stmt = conn.prepareStatement("SELECT * FROM kategorie WHERE id = ?");
            stmt.setInt(1, id); // ersetzt das erste ? durch den Wert von id
            rs = stmt.executeQuery();
            // rs.next() springt zur ersten Zeile und gibt true zurück, wenn sie existiert.
            if (rs.next()) {
                Kategorie k = new Kategorie();
                k.id = rs.getInt("id");
                k.bezeichnung = rs.getString("bezeichnung");
                k.nr = rs.getInt("nr");
                return k;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen von ID: " + id, e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return null;
    }

    public int getKategorieByNr(int nr) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            // ? ist ein Platzhalter – sicherer als den Wert direkt in den String zu schreiben.
            stmt = conn.prepareStatement("SELECT * FROM kategorie WHERE nr = ?");
            stmt.setInt(1, nr); // ersetzt das erste ? durch den Wert von id
            rs = stmt.executeQuery();
            // rs.next() springt zur ersten Zeile und gibt true zurück, wenn sie existiert.
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen von ID: " + nr, e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return -1;
    }

    public void addKategorie(Kategorie k){
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("INSERT INTO kategorie (bezeichnung, nr) VALUES (?, ?)");
            stmt.setString(1, k.bezeichnung);
            stmt.setInt(2, k.nr);
            stmt.executeUpdate(); // executeUpdate() für INSERT/UPDATE/DELETE (kein ResultSet)
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Hinzufügen", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    public void deleteKategorieById(int id){
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("DELETE FROM kategorie WHERE id = ?");
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Löschen", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    public int getNumberOfKategorie() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("SELECT COUNT(*) AS count FROM kategorie");
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim zählen", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return 0;
    }

    public ArrayList<Kategorie> getAllKategorie() {
        ArrayList<Kategorie> list = new ArrayList<>(getNumberOfKategorie());

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("SELECT * FROM kategorie");
            rs = stmt.executeQuery(); // Ergebnis = eine Tabelle mit allen Zeilen

            // rs.next() springt zur nächsten Zeile und gibt true zurück, solange es eine gibt.
            // → Schleife läuft einmal pro Datenbankzeile.
            while (rs.next()) {
                Kategorie k = new Kategorie();
                k.id = rs.getInt("id");
                k.bezeichnung = rs.getString("bezeichnung");
                k.nr = rs.getInt("nr");
                list.add(k);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen aller", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return list;
    }
    // code
    public Code getCodeById(int id){   
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            // ? ist ein Platzhalter – sicherer als den Wert direkt in den String zu schreiben.
            stmt = conn.prepareStatement("SELECT * FROM code WHERE id = ?");
            stmt.setInt(1, id); // ersetzt das erste ? durch den Wert von id
            rs = stmt.executeQuery();
            // rs.next() springt zur ersten Zeile und gibt true zurück, wenn sie existiert.
            if (rs.next()) {
                Code c = new Code();
                c.id = rs.getInt("id");
                c.bezeichnung = rs.getString("bezeichnung");
                c.codeNr = rs.getInt("codeNr");
                c.kategorieId = rs.getInt("kategorie");
                return c;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen von ID: " + id, e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return null;
    }

    public int getCodeIdByNumber(int nr, int kId){   
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            // ? ist ein Platzhalter – sicherer als den Wert direkt in den String zu schreiben.
            stmt = conn.prepareStatement("SELECT * FROM code WHERE codeNr = ? AND kategorie = ?");
            stmt.setInt(1, nr); // ersetzt das erste ? durch den Wert von id
            stmt.setInt(2, kId);
            rs = stmt.executeQuery();
            // rs.next() springt zur ersten Zeile und gibt true zurück, wenn sie existiert.
            if (rs.next()) {
                
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen von ID: " + nr, e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return -1;
    }

    public void addCode(Code c){
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("INSERT INTO code (kategorie, codeNr, bezeichnung) VALUES (?, ?, ?)");
            stmt.setInt(1, c.kategorieId);
            stmt.setInt(2, c.codeNr);
            stmt.setString(3, c.bezeichnung);
            stmt.executeUpdate(); // executeUpdate() für INSERT/UPDATE/DELETE (kein ResultSet)
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Hinzufügen", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }


    public void deleteCodeById(int id) {
        Connection conn = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement deleteLogs =
                            conn.prepareStatement("DELETE FROM log WHERE code = ?");
                    PreparedStatement deleteCode =
                            conn.prepareStatement("DELETE FROM code WHERE id = ?")) {

                    deleteLogs.setInt(1, id);
                    deleteLogs.executeUpdate();

                    deleteCode.setInt(1, id);
                    deleteCode.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Löschen des Codes und seiner Logs", e);
        } finally {
            closeResources(null, null, conn);
        }
    }

    public int getNumberOfCode() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("SELECT COUNT(*) AS count FROM code");
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim zählen", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return 0;
    }

    public ArrayList<Code> getAllCode() {
        ArrayList<Code> list = new ArrayList<>(getNumberOfCode());

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("SELECT * FROM code");
            rs = stmt.executeQuery(); // Ergebnis = eine Tabelle mit allen Zeilen

            // rs.next() springt zur nächsten Zeile und gibt true zurück, solange es eine gibt.
            // → Schleife läuft einmal pro Datenbankzeile.
            while (rs.next()) {
                Code c = new Code();
                c.id = rs.getInt("id");
                c.bezeichnung = rs.getString("bezeichnung");
                c.codeNr = rs.getInt("codeNr");
                c.kategorieId = rs.getInt("kategorie");
                list.add(c);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen aller", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return list;
    }

    // Log
    public Log getLogById(int id){
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            // ? ist ein Platzhalter – sicherer als den Wert direkt in den String zu schreiben.
            stmt = conn.prepareStatement("SELECT * FROM log WHERE id = ?");
            stmt.setInt(1, id); // ersetzt das erste ? durch den Wert von id
            rs = stmt.executeQuery();
            // rs.next() springt zur ersten Zeile und gibt true zurück, wenn sie existiert.
            if (rs.next()) {
                Log l = new Log();
                l.id = rs.getInt("id");
                l.fahrtId = rs.getInt("fahrt");
                l.timestamp = rs.getString("timestamp");
                l.codeId = rs.getInt("code");
                l.zusatz = rs.getString("zusatz");
                return l;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen von ID: " + id, e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return null;
    }

    public void addLog(Log l){
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("INSERT INTO log (fahrt, timestamp, code, zusatz) VALUES (?, ?, ?, ?)");
            stmt.setInt(1, l.fahrtId);
            stmt.setString(2, l.timestamp);
            stmt.setInt(3, l.codeId);
            stmt.setString(4, l.zusatz);
            stmt.executeUpdate(); // executeUpdate() für INSERT/UPDATE/DELETE (kein ResultSet)
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Hinzufügen", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    public void deleteLogById(int id){
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("DELETE FROM log WHERE id = ?");
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Löschen", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    public int getNumberOfLog() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("SELECT COUNT(*) AS count FROM log");
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim zählen", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return 0;
    }

    public ArrayList<Log> getAllLog() {
        ArrayList<Log> list = new ArrayList<>(getNumberOfLog());

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("SELECT * FROM log");
            rs = stmt.executeQuery(); // Ergebnis = eine Tabelle mit allen Zeilen

            // rs.next() springt zur nächsten Zeile und gibt true zurück, solange es eine gibt.
            // → Schleife läuft einmal pro Datenbankzeile.
            while (rs.next()) {
                Log l = new Log();
                l.id = rs.getInt("id");
                l.fahrtId = rs.getInt("fahrt");
                l.timestamp = rs.getString("timestamp");
                l.codeId = rs.getInt("code");
                l.zusatz = rs.getString("zusatz");
                list.add(l);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen aller", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return list;
    }

    // Fahrt
    public Fahrt getFahrtById(int id){
                Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            // ? ist ein Platzhalter – sicherer als den Wert direkt in den String zu schreiben.
            stmt = conn.prepareStatement("SELECT * FROM fahrt WHERE id = ?");
            stmt.setInt(1, id); // ersetzt das erste ? durch den Wert von id
            rs = stmt.executeQuery();
            // rs.next() springt zur ersten Zeile und gibt true zurück, wenn sie existiert.
            if (rs.next()) {
                Fahrt f = new Fahrt();
                f.id = rs.getInt("id");
                f.dauer = rs.getInt("dauerInSek");
                f.startTimestamp = rs.getString("startTimestamp");
                f.erfolgreich = rs.getBoolean("erfolgreich");
                return f;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen von ID: " + id, e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return null;
    }

    public void addFahrt(Fahrt f){
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("INSERT INTO fahrt (dauerInSek, startTimestamp, erfolgreich) VALUES (?, ?, ?)");
            stmt.setInt(1, f.dauer);
            stmt.setString(2, f.startTimestamp);
            stmt.setBoolean(3, f.erfolgreich);
            stmt.executeUpdate(); // executeUpdate() für INSERT/UPDATE/DELETE (kein ResultSet)
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Hinzufügen", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    public void deleteFahrtById(int id){
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("DELETE FROM fahrt WHERE id = ?");
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Löschen", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    public int getNumberOfFahrt() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("SELECT COUNT(*) AS count FROM fahrt");
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim zählen", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return 0;
    }

    public ArrayList<Fahrt> getAllFahrt() {
        ArrayList<Fahrt> list = new ArrayList<>(getNumberOfFahrt());

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("SELECT * FROM fahrt");
            rs = stmt.executeQuery(); // Ergebnis = eine Tabelle mit allen Zeilen

            // rs.next() springt zur nächsten Zeile und gibt true zurück, solange es eine gibt.
            // → Schleife läuft einmal pro Datenbankzeile.
            while (rs.next()) {
                Fahrt f = new Fahrt();
                f.id = rs.getInt("id");
                f.dauer = rs.getInt("dauerInSek");
                f.startTimestamp = rs.getString("startTimestamp");
                f.erfolgreich = rs.getBoolean("erfolgreich");
                list.add(f);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen aller", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return list;
    }

    public ArrayList<Log> getLogByFahrtId(int id) {
        ArrayList<Log> list = new ArrayList<>(getNumberOfLog());

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("SELECT * FROM log WHERE fahrt = ?");
            stmt.setInt(1, id);
            rs = stmt.executeQuery(); // Ergebnis = eine Tabelle mit allen Zeilen

            // rs.next() springt zur nächsten Zeile und gibt true zurück, solange es eine gibt.
            // → Schleife läuft einmal pro Datenbankzeile.
            while (rs.next()) {
                Log l = new Log();
                l.id = rs.getInt("id");
                l.fahrtId = rs.getInt("fahrt");
                l.timestamp = rs.getString("timestamp");
                l.codeId = rs.getInt("code");
                l.zusatz = rs.getString("zusatz");
                list.add(l);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen aller", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return list;
    }

    public int getFahrtIdByStartTimestamp(String startTimestamp) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            // ? ist ein Platzhalter – sicherer als den Wert direkt in den String zu schreiben.
            stmt = conn.prepareStatement("SELECT * FROM fahrt WHERE startTimestamp = ?");
            stmt.setString(1, startTimestamp); // ersetzt das erste ? durch den Wert von id
            rs = stmt.executeQuery();
            // rs.next() springt zur ersten Zeile und gibt true zurück, wenn sie existiert.
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen von ID: " + startTimestamp, e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return -1;
    }
}
