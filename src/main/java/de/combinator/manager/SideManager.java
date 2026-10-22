package de.combinator.manager;

import java.util.ArrayList;

import de.combinator.database.FahrtenDatenbankManager;
import de.combinator.models.Code;
import de.combinator.models.Fahrt;
import de.combinator.models.Kategorie;
import de.combinator.models.Log;

public class SideManager{
    
    private int status = 0;
    private boolean verbunden = false;
    private boolean faehrt = false;
    private FahrtenDatenbankManager dbManager;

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

    public SideManager(){
        dbManager = new FahrtenDatenbankManager();
    }

    public int getStatus() {
        return status;
    }

    public boolean isVerbunden() {
        return verbunden;
    }

    public String[][] getLogListe() {
        return logListe;
    }

    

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
        ArrayList<Kategorie> k = dbManager.getAllKategorie();
        String[][] kategorien = new String[k.size()][2];

        for (int i = 0; i < k.size(); i++) {
            kategorien[i][0] = "" + (k.get(i).nr);
            kategorien[i][1] = k.get(i).bezeichnung;
        }

        return kategorien;
    }

    public String[][] getCodes(){
        ArrayList<Code> c = dbManager.getAllCode();
        String[][] codes = new String[c.size()][3];

        for (int i = 0; i < c.size(); i++) {
            codes[i][0] = calcCode(c.get(i).codeNr, c.get(i).kategorieId);
            codes[i][1] = dbManager.getKategorieById(c.get(i).kategorieId).bezeichnung;
            codes[i][2] = c.get(i).bezeichnung;
        }

        return codes;
    }

    private String calcCode(int codeNr, int kategorieId) {
        String code = dbManager.getKategorieById(kategorieId).nr + "";
        if(codeNr<10){
            code += "00" + codeNr;
        }else if(codeNr<100){
            code += "0" + codeNr;
        }else{
            code += "" + codeNr;
        }
        return code;
    }

    public void addBeispielDaten(){
        addBeispielKategorie();
        addBeispielCodes();
        addBeispielFahrtenMitLogs();
    }

    private void addBeispielCodes() {
        dbManager.addCode(new Code(1,1,"Hallo"));
        dbManager.addCode(new Code(1,2,"Chö mit Ö"));
        dbManager.addCode(new Code(1,3,"Chicken Nuggets sind panierter Tofu"));
        dbManager.addCode(new Code(2,1,"Also wenn du mich fragst"));
        dbManager.addCode(new Code(3,1,"ALARM, ALARM!!!"));
    }

    private void addBeispielKategorie() {
        dbManager.addKategorie(new Kategorie("INFO", 0));
        dbManager.addKategorie(new Kategorie("WARNUNG", 1));
        dbManager.addKategorie(new Kategorie("FEHLER", 2));
    }

    private void addBeispielFahrtenMitLogs() {
        dbManager.addFahrt(new Fahrt(150, Long.toString(System.currentTimeMillis()), true));
        dbManager.addFahrt(new Fahrt(180, Long.toString(System.currentTimeMillis()), false));
        dbManager.addFahrt(new Fahrt(120, Long.toString(System.currentTimeMillis()), true));
        dbManager.addFahrt(new Fahrt(140, Long.toString(System.currentTimeMillis()), true));

        for (int i = 1; i <= 4; i++) {       //fahrten
            for (int j = 1; j <= 5; j++) {   //codes
                dbManager.addLog(new Log(i, Long.toString(System.currentTimeMillis()), j, null));
            }
        }  
    }

}
