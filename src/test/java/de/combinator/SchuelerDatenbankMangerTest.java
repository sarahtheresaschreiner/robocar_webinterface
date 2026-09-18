package de.combinator;


import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import de.combinator.database.Databasesettings;
import de.combinator.database.SchuelerDatenbankManager;
import de.combinator.models.Schueler;
import java.io.File;
import java.util.ArrayList;

public class SchuelerDatenbankMangerTest {

    private SchuelerDatenbankManager dbManager;

    @Before
    public void setUp() {
        // Option 1: Delete the physical database file before each test for a clean state
        File dbFile = new File(Databasesettings.name);
        if (dbFile.exists()) {
            dbFile.delete();
        }
        dbManager = new SchuelerDatenbankManager();
    }

    @Test
    public void testAddAndGetSchueler() {
        Schueler s = new Schueler();
        s.vorname = "Max";
        s.nachname = "Mustermann";

        dbManager.addSchueler(s);
        
        Schueler retrieved = dbManager.getSchuelerById(1);
        assertNotNull(retrieved);
        assertEquals("Max", retrieved.vorname);
    }

    @Test
    public void testGetNumberOfSchueler() {
        assertEquals(0, dbManager.getNumberOfSchueler());

        Schueler s = new Schueler();
        s.vorname = "Test";
        s.nachname = "User";
        
        dbManager.addSchueler(s);
        assertEquals(1, dbManager.getNumberOfSchueler());
        
        dbManager.addSchueler(s);
        assertEquals(2, dbManager.getNumberOfSchueler());
    }

    @Test
    public void testGetAllSchueler() {
        Schueler s1 = new Schueler();
        s1.vorname = "Alice";
        s1.nachname = "Wonderland";
        
        Schueler s2 = new Schueler();
        s2.vorname = "Bob";
        s2.nachname = "Builder";

        dbManager.addSchueler(s1);
        dbManager.addSchueler(s2);

        ArrayList<Schueler> list = dbManager.getAllSchueler();
        assertEquals(2, list.size());
        assertEquals("Alice", list.get(0).vorname);
        assertEquals("Bob", list.get(1).vorname);
    }

    @Test
    public void testDeleteSchuelerById() {
        Schueler s = new Schueler();
        s.vorname = "To Be";
        s.nachname = "Deleted";
        dbManager.addSchueler(s);
        
        int idToDelete = 1;
        assertNotNull(dbManager.getSchuelerById(idToDelete));
        
        dbManager.deleteSchuelerById(idToDelete);
        
        assertNull("Schueler should be null after deletion", dbManager.getSchuelerById(idToDelete));
        assertEquals(0, dbManager.getNumberOfSchueler());
        
    }
}