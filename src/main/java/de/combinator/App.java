package de.combinator;

// >>> START: docs/start.md <<<

import io.javalin.Javalin;

public class App
{
    public static void main(String[] args)
    {
        // Javalin-Server erstellen und AppConfig übergeben (dort stehen alle Routen).
        Javalin app = Javalin.create(new AppConfig());

        // Server auf Port 7070 starten → http://localhost:7070
        app.start(7070);
    }
}
