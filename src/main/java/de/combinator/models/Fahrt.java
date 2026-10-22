package de.combinator.models;

public class Fahrt {
    public int id;
    public int dauer;
    public String startTimestamp;
    public boolean erfolgreich;

    public Fahrt(int dauer, String startTimestamp, boolean erfolgreich) {
        this.dauer = dauer;
        this.startTimestamp = startTimestamp;
        this.erfolgreich = erfolgreich;
    }

    public Fahrt(){
        
    }

    public Fahrt(int id, int dauer, String startTimestamp, boolean erfolgreich) {
        this.id = id;
        this.dauer = dauer;
        this.startTimestamp = startTimestamp;
        this.erfolgreich = erfolgreich;
    }
    

    
}
