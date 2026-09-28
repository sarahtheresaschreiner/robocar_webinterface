package de.combinator.database;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;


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
                + "dauer INTEGER NOT NULL, "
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
    
    // code
    // log
    // fahrt
}
