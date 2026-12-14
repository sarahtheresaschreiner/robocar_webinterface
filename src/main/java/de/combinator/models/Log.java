package de.combinator.models;

public class Log {
    public int id;
    public int fahrtId;
    public String timestamp;
    public int codeId;
    public String zusatz;

    public Log() {
    }
    
    public Log(int fahrtId, String timestamp, int codeId, String zusatz) {
        this.fahrtId = fahrtId;
        this.timestamp = timestamp;
        this.codeId = codeId;
        this.zusatz = zusatz;
    }

    

    
}
