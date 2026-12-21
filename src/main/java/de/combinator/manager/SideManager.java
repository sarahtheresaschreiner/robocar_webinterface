package de.combinator.manager;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.io.IOException;

import de.combinator.database.FahrtenDatenbankManager;
import de.combinator.models.Code;
import de.combinator.models.Fahrt;
import de.combinator.models.Kategorie;
import de.combinator.models.Log;
import io.javalin.websocket.WsContext;
/* 
TODO:
- [x] START/STOPP des Autos erkennen und handlen 
- [x] fehler/warnung/info erkennen -> status setzen
- [ ] reloaden wenn getrennt/verbunden, status änderung
*/
public class SideManager{

    private volatile int status = 0;
    private volatile boolean verbunden = false;
    private volatile boolean faehrt = false;
    private String startTimestamp = null;
    private FahrtenDatenbankManager dbManager;

    private ArrayList<Log> currentLogs = new ArrayList<>();
    
    public static final int GRUEN = 0;
    public static final int WARNUNG = 1;
    public static final int FEHLER = 2;
    private WsContext ctx = null;   


    public SideManager(){
        dbManager = new FahrtenDatenbankManager();
    }

    public int getStatus() {
        return status;
    }

    public boolean isVerbunden() {
        return verbunden;
    }

    public String[][] getCurrentLogListeString() {
        return getCurrentLogListeString(0);
    }

    public String[][] getCurrentLogListeString(int fromIndex) {

        ArrayList<Log> snapshot;
        synchronized (currentLogs) {
            snapshot = new ArrayList<>(currentLogs);
        }

        int startIndex = Math.max(0, Math.min(fromIndex, snapshot.size()));           // setzt startIndex auf fromIndex
                                                                                        // 0, wenn fromIndex < 0
                                                                                        // Länge der LogListe, wenn fromIndex größer als die Länge ist
                                                                                        // nicht size()-1 weil es die obergrenze ist und man nicht den letzten will, weil der sonst doppelt auftaucht
        String[][] logStrings = new String[snapshot.size() - startIndex][3];
        for (int i = startIndex; i < snapshot.size(); i++) {                            // von startIndex bis ende der Liste
            logStrings[i - startIndex] = prepareLogString(snapshot.get(i));
        }
        return logStrings;
    }

    public void addCurrentLog(Log l, String log){
        synchronized (currentLogs) {
            currentLogs.add(l);
        }
        log = log.split(" ")[0]; // falls der code einen zusatz hat

        if (log.startsWith(GRUEN + "")) {
            status = GRUEN;
        }else if (log.startsWith(WARNUNG + "")){
            status = WARNUNG;
        }else if (log.startsWith(FEHLER + "")){
            status = FEHLER;
        }

        if (log.equals("0005")) {            // start
            faehrt = true;
        }else if (log.equals("0006")) {     // stopp, Ziel erreicht
            fahrtStoppen(true);
        }else if (log.equals("0007")) {    // stopp, aufgrund von Fehler
            fahrtStoppen(false);
        }      
    }

    public void verbinden(){ // versucht, dass Windows sich mit dem WLAN-Profil "AutoWLAN" verbindet (muss in Windows gespeichert sein)
        if (verbunden) {
            return;
        }
        try {
            testBetriebssystemIsWindows();                                      // throws Fehlermeldung
            executeNetsh(
                "Windows konnte die automatische WLAN-Auswahl für „AutoWLAN“ nicht aktivieren.",
                "set", "profileparameter", "name=AutoWLAN", "connectionmode=auto"
            );
            executeNetsh(
                "Windows konnte das gespeicherte WLAN-Profil „AutoWLAN“ nicht verbinden.",
                "connect", "name=AutoWLAN"
            );
        } catch (IOException e) {
            e.printStackTrace();
            return;
        } catch (InterruptedException e) {
            e.printStackTrace();
            return;
        }
    }

    private void testBetriebssystemIsWindows() throws IOException {
        if (!System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("windows")) {
            throw new IOException("Der automatische WLAN-Wechsel wird nur unter Windows unterstützt.");
        }
    }

    private void executeNetsh(String errorMessage, String... arguments) throws IOException, InterruptedException {
        String[] command = new String[arguments.length + 2];
        command[0] = "netsh";
        command[1] = "wlan";
        System.arraycopy(arguments, 0, command, 2, arguments.length);

        Process process = new ProcessBuilder(command)
        
            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
            .redirectError(ProcessBuilder.Redirect.DISCARD)
            .start();
        boolean completed;
        try {
            completed = process.waitFor(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            process.destroyForcibly();
            Thread.currentThread().interrupt();
            throw e;
        }
        if (!completed) {
            process.destroyForcibly();
            throw new IOException("Der Windows-WLAN-Wechsel hat nicht rechtzeitig geantwortet.");
        }
        if (process.exitValue() != 0) {
            throw new IOException(errorMessage);
        }
    }

    public void carDisconnected(WsContext ctx) {
        verbunden = false;
        this.ctx = null;
        status = 0;
    }

    public void carConnected(WsContext ctx) {
        verbunden = true;
        this.ctx = ctx;
        ctx.send("Welcome.");
        status = 0;
    }


    public void trennen() throws IOException, InterruptedException {
        
        if (!verbunden) {
            return;
        }

        if(verbunden){
            if(faehrt){
                fahrtStoppen(false);
            }
            ctx.send("Bye.");
        }
        

        testBetriebssystemIsWindows();
        executeNetsh(
            "Windows konnte die automatische Verbindung zu „AutoWLAN“ nicht deaktivieren.",
            "set", "profileparameter", "name=AutoWLAN", "connectionmode=manual"
        );
        executeNetsh(
            "Windows konnte die WLAN-Verbindung nicht trennen.",
            "disconnect"
        );
        //verbunden = false;
        currentLogs.clear();
    }

    public void fahrtStarten(){
        if(!verbunden){
            return;
        }
        synchronized (currentLogs) {
            currentLogs.clear();
        }
        startTimestamp = Long.toString(System.currentTimeMillis());
        faehrt = true;
        status = WARNUNG;
        ctx.send("START");
    }

    public void fahrtStoppen(Boolean erfolgreich){ // speichert die Fahrt auch
        String now = Long.toString(System.currentTimeMillis());
        if(!verbunden){
            return;
        }

        if(faehrt){
             ctx.send("STOPP");
        }

        faehrt = false;

        int dauer = berechneDauer(startTimestamp, now);
        Fahrt f = new Fahrt(dauer, startTimestamp, erfolgreich);
        dbManager.addFahrt(f);
        int idFahrt = dbManager.getFahrtIdByStartTimestamp(startTimestamp);

        ArrayList<Log> logsToSave;

        synchronized (currentLogs) {
            logsToSave = new ArrayList<>(currentLogs);
            
        }

        for (Log log : logsToSave) {
            log.fahrtId = idFahrt;
            dbManager.addLog(log);
        }
        startTimestamp = null;
    }

    private int berechneDauer(String start, String now) {
        long dauerMillis = Long.parseLong(now) - Long.parseLong(start);
        return Math.toIntExact(Math.round(dauerMillis / 1000.0));
    }

    public boolean faehrt(){
        return faehrt;
    }

    public String[][] getFahrtenListe(){
        ArrayList<Fahrt> f = dbManager.getAllFahrt();
        String[][] fahrten = new String[f.size()][5];

        for (int i = 0; i < f.size(); i++) {
            Fahrt fahrt = f.get(f.size() - 1 - i);
            fahrten[i][0] = "" + fahrt.id;
            fahrten[i][1] = TimestampToDatum(fahrt.startTimestamp);
            fahrten[i][2] = TimestampToUhrzeit(fahrt.startTimestamp);
            fahrten[i][3] = SekundenToMinuten(fahrt.dauer) + " min";
            if(fahrt.erfolgreich){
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

    public String[] prepareLogString(Log log) {  // verwandelt den log in String[] der dann im HTML angezeigt werden kann
        String[] l = new String[3];
        l[0] = "[" + TimestampToUhrzeit(log.timestamp) + "]";

        int code = log.codeId;
        Code c = dbManager.getCodeById(code);
        l[1] = dbManager.getKategorieById(c.kategorieId).bezeichnung;
        if(log.zusatz != null && !(log.zusatz.equals(""))){
            l[2] = c.bezeichnung + ": " + log.zusatz;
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
        String[][] codes = new String[c.size()][4];

        for (int i = 0; i < c.size(); i++) {
            codes[i][0] = calcCode(c.get(i).codeNr, c.get(i).kategorieId);
            codes[i][1] = dbManager.getKategorieById(c.get(i).kategorieId).bezeichnung;
            codes[i][2] = c.get(i).bezeichnung;
            codes[i][3] = c.get(i).id + "";
        }

        for(int i = 0; i < codes.length-1; i++){
            for (int j = 0; j < codes.length-1; j++) {
                if(Integer.parseInt(codes[j][0]) > Integer.parseInt(codes[j+1][0])){
                    String[] a = codes[j];
                    String[] b = codes[j + 1];
                    codes[j] = b;
                    codes[j+1] = a;
                }
            }
        }

        return codes;
    }

    public String calcCode(int codeNr, int kategorieId) {  // gibt den Code als String zurück und baut ihn aus den Werten der Datenbank zusammen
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

    public int getPrefixCode(String code){              // gibt den Anfang/die nr der Kategorie
        return Integer.parseInt("" + code.charAt(0));
    }

    public int getSufixCode(String code){               // gibt das ende/die nr des Codes
        code = code.substring(1);
        while (code.startsWith("0")){
            code = code.substring(1);
        }
        return Integer.parseInt(code);
    }

    public void addLog(String msg) {               // nimmt die Nachricht des WebSockets entgegen und fügt sie hinzu
        addCurrentLog(createLogFromString(msg), msg);
    }

    public Log createLogFromString(String msg){     // erstellt einen Log aus der String-Nachricht
        Log l;
        String zusatz = null;
        String[] split = msg.split(" ");
        if(split.length > 1){
            zusatz = split[1];
        }
        String code = split[0];
        int kId = dbManager.getKategorieByNr(getPrefixCode(code));
        int cId = dbManager.getCodeIdByNumber(getSufixCode(code), kId);
        l = new Log(-1, Long.toString(System.currentTimeMillis()), cId, zusatz);
        return l;
    }

    public void deleteCodeById(String id) {
        dbManager.deleteCodeById(Integer.parseInt(id));
    }

    public void addCode(String code, String bezeichnung) {
        Code c = new Code();
        c.bezeichnung = bezeichnung;
        c.codeNr = getSufixCode(code);
        c.kategorieId = dbManager.getKategorieByNr(getPrefixCode(code));
        dbManager.addCode(c);
    }
}
