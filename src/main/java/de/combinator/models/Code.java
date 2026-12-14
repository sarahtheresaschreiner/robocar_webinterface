package de.combinator.models;

public class Code {
    public int id;
    public int kategorieId;
    public int codeNr;
    public String bezeichnung;
    
    public Code() {
    }
    
    public Code(int kategorieId, int codeNr, String bezeichnung) {
        this.kategorieId = kategorieId;
        this.codeNr = codeNr;
        this.bezeichnung = bezeichnung;
    }



    
    
}
