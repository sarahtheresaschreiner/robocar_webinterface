package de.combinator;

import de.combinator.manager.SideManager;

// >>> START: docs/start.md <<<

import io.javalin.Javalin;

public class App
{
    public static void main(String[] args)
    {
        // Javalin-Server erstellen und AppConfig übergeben (dort stehen alle Routen).
        SideManager sm = new SideManager();
        Javalin app = Javalin.create(new AppConfig(sm));
        // sm.addBeispielDaten();
        // serverStarten(app);
        // Server auf Port 7070 starten → http://localhost:7070
        app.start(7070);
    }

/*     private static void serverStarten(Javalin app) {
        

        app.ws("/car", ws -> {
            ws.onConnect(ctx -> {
                System.out.println("Auto verbunden!");
            });

            ws.onMessage(ctx -> {
                System.out.println("ESP32: " + ctx.message());
            });
        });

        app.start("0.0.0.0", 8080);
    } */
}
