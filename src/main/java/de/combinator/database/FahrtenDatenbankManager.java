package de.combinator.database;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import de.combinator.models.Schueler;

public class FahrtenDatenbankManager {

    private String name = Databasesettings.name;

    // Konstruktor: stellt beim ersten Aufruf sicher, dass die Tabelle existiert.
    public FahrtenDatenbankManager() {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = getConnection();
            String sql = "CREATE TABLE IF NOT EXISTS schueler (\n"
                    + "	id integer PRIMARY KEY AUTOINCREMENT,\n"
                    + "	vorname text NOT NULL,\n"
                    + "	nachname text NOT NULL,\n"
                    + " klasse text NOT NULL\n"
                    + ");";
            stmt = conn.createStatement();
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Initialisierung schlug fehl", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    private Connection getConnection() throws SQLException {
        String url = "jdbc:sqlite:" + name;
        return DriverManager.getConnection(url);
    }

    public Schueler getSchuelerById(int id) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            // ? ist ein Platzhalter – sicherer als den Wert direkt in den String zu schreiben.
            stmt = conn.prepareStatement("SELECT * FROM schueler WHERE id = ?");
            stmt.setInt(1, id); // ersetzt das erste ? durch den Wert von id
            rs = stmt.executeQuery();
            // rs.next() springt zur ersten Zeile und gibt true zurück, wenn sie existiert.
            if (rs.next()) {
                Schueler s = new Schueler();
                s.id = rs.getInt("id");
                s.vorname = rs.getString("vorname");
                s.nachname = rs.getString("nachname");
                return s;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen von ID: " + id, e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return null;
    }

    public void addSchueler(Schueler s) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("INSERT INTO schueler (vorname, nachname, klasse) VALUES (?, ?, ?)");
            stmt.setString(1, s.vorname);
            stmt.setString(2, s.nachname);
            stmt.setString(3, s.klasse);
            stmt.executeUpdate(); // executeUpdate() für INSERT/UPDATE/DELETE (kein ResultSet)
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Hinzufügen", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    public void deleteSchuelerById(int id) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("DELETE FROM schueler WHERE id = ?");
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Löschen", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    public int getNumberOfSchueler() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("SELECT COUNT(*) AS count FROM schueler");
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

    public ArrayList<Schueler> getAllSchueler() {
        ArrayList<Schueler> list = new ArrayList<>(getNumberOfSchueler());

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement("SELECT * FROM schueler");
            rs = stmt.executeQuery(); // Ergebnis = eine Tabelle mit allen Zeilen

            // rs.next() springt zur nächsten Zeile und gibt true zurück, solange es eine gibt.
            // → Schleife läuft einmal pro Datenbankzeile.
            while (rs.next()) {
                Schueler s = new Schueler();
                s.id = rs.getInt("id");            // Wert der Spalte "id" aus der aktuellen Zeile
                s.vorname = rs.getString("vorname");
                s.nachname = rs.getString("nachname");
                s.klasse = rs.getString("klasse");
                list.add(s);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Abrufen aller", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        return list;
    }

    // Schließt ResultSet, Statement und Connection in der richtigen Reihenfolge.
    private void closeResources(ResultSet rs, Statement stmt, Connection conn) {
        try { if (rs != null) rs.close(); } catch (SQLException e) { e.printStackTrace(); }
        try { if (stmt != null) stmt.close(); } catch (SQLException e) { e.printStackTrace(); }
        try { if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }
    }
}
