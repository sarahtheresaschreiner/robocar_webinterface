package de.combinator.manager;

public class SideManager{
    
    private int status = 0;
    private boolean verbunden = false;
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
        verbunden = false;
    }

}
