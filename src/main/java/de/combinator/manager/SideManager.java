package de.combinator.manager;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import de.combinator.database.FahrtenDatenbankManager;
import de.combinator.models.Code;
import de.combinator.models.Fahrt;
import de.combinator.models.Kategorie;
import de.combinator.models.Log;
import io.javalin.websocket.WsContext;

public class SideManager{
    
    private int status = 0;
    private boolean verbunden = true;
    private boolean faehrt = false;
    private FahrtenDatenbankManager dbManager;

    private ArrayList<Log> currentLogs = new ArrayList<>();
    
    public static final int GRUEN = 0;
    public static final int WARNUNG = 1;
    public static final int FEHLER = 2;
    private WsContext ctx = null;

    public WsContext getCtx() {
        return ctx;
    }

    public void setCtx(WsContext ctx) {
        this.ctx = ctx;
    }

    public SideManager(){
        dbManager = new FahrtenDatenbankManager();
        addBeispielCurrentLogs();
    }

    private void addBeispielCurrentLogs() {
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 1, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 2, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 3, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 4, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 5, "Ohje ohje ohje"));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 1, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 2, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 3, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 4, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 5, "Ohje ohje ohje"));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 1, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 2, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 3, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 4, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 5, "Ohje ohje ohje"));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 1, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 2, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 3, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 4, null));
        addCurrentLog(new Log(-1, Long.toString(System.currentTimeMillis()), 5, "Ohje ohje ohje"));
    }

    public int getStatus() {
        return status;
    }

    public boolean isVerbunden() {
        return verbunden;
    }

    public String[][] getCurrentLogListeString() {
        String[][] logStrings = new String[currentLogs.size()][3];
        for (int i = 0; i < currentLogs.size(); i++) {
            logStrings[i] = prepareLogString(currentLogs.get(i));
        }
        return logStrings;
    }

    public void addCurrentLog(Log l){
        currentLogs.add(l);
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
        ctx.send("START");
    }

    public void fahrtStoppen(){
        if(!verbunden){
            return;
        }
        faehrt = false;
        ctx.send("STOP");
    }

    public boolean faehrt(){
        return faehrt;
    }

    public String[][] getFahrtenListe(){
        ArrayList<Fahrt> f = dbManager.getAllFahrt();
        String[][] fahrten = new String[f.size()][5];

        for (int i = 0; i < f.size(); i++) {
            fahrten[i][0] = "" + f.get(i).id;
            fahrten[i][1] = TimestampToDatum(f.get(i).startTimestamp);
            fahrten[i][2] = TimestampToUhrzeit(f.get(i).startTimestamp);
            fahrten[i][3] = SekundenToMinuten(f.get(i).dauer) + " min";
            if(f.get(i).erfolgreich){
                fahrten[i][4] = "Ja";
            }else{
                fahrten[i][4] = "Nein";
            } 
        }
        return fahrten;
    }

    public String SekundenToMinuten(int dauer) {
        String zeit = "" + (((dauer) - (dauer % 60))/60) + ":";
        int sekunden = dauer % 60;
        if(sekunden < 10){
            zeit += "0" + sekunden;
        }else{
            zeit += sekunden;
        }
        return zeit;
    }

    public String TimestampToDatum(String timestamp) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        String datum = Instant.ofEpochMilli(Long.parseLong(timestamp))
                .atZone(ZoneId.systemDefault())
                .format(formatter);
        return datum;
    }

    public Fahrt getFahrt(int id){
        Fahrt f = dbManager.getFahrtById(id);
        return f;
    }

    public String[][] getFahrtLogs(int id){
        ArrayList<Log> logs = dbManager.getLogByFahrtId(id);
        String[][] logStrings = new String[logs.size()][3];
        for (int i = 0; i < logs.size(); i++) {
            logStrings[i] = prepareLogString(logs.get(i));
        }
        return logStrings;
    }

    public String[] prepareLogString(Log log) {
        String[] l = new String[3];
        l[0] = "[" + TimestampToUhrzeit(log.timestamp) + "]";

        int code = log.codeId;
        Code c = dbManager.getCodeById(code);
        l[1] = dbManager.getKategorieById(c.kategorieId).bezeichnung;
        if(log.zusatz != null){
            l[2] = c.bezeichnung + "; " + log.zusatz;
        }else{
            l[2] = c.bezeichnung;
        }

        return l;
    }

    public String TimestampToUhrzeit(String timestamp){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String datum = Instant.ofEpochMilli(Long.parseLong(timestamp))
                .atZone(ZoneId.systemDefault())
                .format(formatter);
        return datum;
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

    public String calcCode(int codeNr, int kategorieId) {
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

    public int getPrefixCode(String code){
        return Integer.parseInt("" + code.charAt(0));
    }

    public int getSufixCode(String code){
        code = code.substring(1);
        while (code.startsWith("0")){
            code = code.substring(1);
        }
        return Integer.parseInt(code);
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

    public void sendCar(WsContext ctx) {
        boolean status = false;
        while(verbunden){
            if(status == faehrt){
                continue;
            }
            if(faehrt==true){
                ctx.send("START");
            }else if(faehrt==false){
                ctx.send("STOP");
            }
            status = faehrt;
        }
    }

}
