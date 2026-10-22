package de.combinator.manager;

import de.combinator.models.Fahrt;

public class SideManager{
    
    private int status = 0;
    private boolean verbunden = false;
    private boolean faehrt = false;

    private String[][] logListe = {
                {"[15:00:00]", "INFO", "Server gestartet"},
                {"[15:00:01]", "INFO", "Verbindung zum RoboCar hergestellt"},
                {"[15:00:03]", "INFO", "Sensoren initialisiert"},
                {"[15:00:05]", "WARNUNG", "Akkustand unter 30 Prozent"},
                {"[15:00:08]", "INFO", "Fahrt gestartet"},
                {"[15:00:12]", "FEHLER", "Hindernis erkannt - Fahrt gestoppt"},
                {"[15:00:14]", "INFO", "Warte auf neuen Fahrbefehl"},
                {"[15:00:01]", "INFO", "Verbindung zum RoboCar hergestellt"},
                {"[15:00:03]", "INFO", "Sensoren initialisiert"},
                {"[15:00:05]", "WARNUNG", "Akkustand unter 30 Prozent"},
                {"[15:00:08]", "INFO", "Fahrt gestartet"},
                {"[15:00:12]", "FEHLER", "Hindernis erkannt - Fahrt gestoppt"},
                {"[15:00:14]", "INFO", "Warte auf neuen Fahrbefehl"},
                {"[15:00:01]", "INFO", "Verbindung zum RoboCar hergestellt"},
                {"[15:00:03]", "INFO", "Sensoren initialisiert"},
                {"[15:00:05]", "WARNUNG", "Akkustand unter 30 Prozent"},
                {"[15:00:08]", "INFO", "Fahrt gestartet"},
                {"[15:00:12]", "FEHLER", "Hindernis erkannt - Fahrt gestoppt"},
                {"[15:00:14]", "INFO", "Warte auf neuen Fahrbefehl"}
    };
    
    public static final int GRUEN = 0;
    public static final int WARNUNG = 1;
    public static final int FEHLER = 2;

    public int getStatus() {
        return status;
    }

    public boolean isVerbunden() {
        return verbunden;
    }

    public String[][] getLogListe() {
        return logListe;
    }

    public SideManager(){}

    public void verbinden(){
        verbunden = true;
    }

    public void trennen(){
        fahrtStoppen();
        verbunden = false;
        
    }

    public void fahrtStarten(){
        if(!verbunden){
            return;
        }
        faehrt = true;
    }

    public void fahrtStoppen(){
        if(!verbunden){
            return;
        }
        faehrt = false;
    }

    public boolean faehrt(){
        return faehrt;
    }

    public String[][] getFahrten(){
        String[][] fahrten = {
            {"0", "10.10.2026", "15:10:09", "1:45 min", "Ja"},
            {"1", "11.10.2026", "15:10:09", "1:45 min", "Ja"},
            {"2", "12.10.2026", "15:10:09", "1:45 min", "Ja"},
            {"3", "13.10.2026", "15:10:09", "1:45 min", "Ja"},
            {"4", "14.10.2026", "15:10:09", "1:45 min", "Ja"},
        };
        return fahrten;
    }

    public Fahrt getFahrt(int id){
        return new Fahrt(id, 150, Long.toString(System.currentTimeMillis()), true);
    }

    public String[][] getFahrtLogs(int id){
        return logListe;
    }

    public String[][] getKategorien(){
        String[][] kategorien = {{"0", "INFO"}, {"1", "WARNUNG"}, {"2", "FEHLER"}};
        return kategorien;
    }

    public String[][] getCodes(){
        String[][] codes = {
                {"0001", "INFO", "Hallo"},
                {"0002", "INFO", "Chö mit Ö"},
                {"0003", "INFO", "Chicken Nuggets sind panierter Tofu"},
                {"1001", "WARNUNG", "Also wenn du mich fragst"},
                {"2001", "FEHLER", "ALARM, ALARM!!!"}
            };
        return codes;
    }

}
