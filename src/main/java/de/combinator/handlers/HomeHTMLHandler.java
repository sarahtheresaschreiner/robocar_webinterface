package de.combinator.handlers;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.NotNull;

import io.javalin.http.Context;
import io.javalin.http.Handler;

public class HomeHTMLHandler implements Handler {

    @Override
    public void handle(@NotNull Context ctx) throws Exception {
        String[][] logListe = {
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

        Map<String, Object> model = new HashMap<>();
        model.put("verbunden", false);                  // ob das ESP mit dem Server verbunden ist
        model.put("status", "gruen");                   // fehler, warnung, gruen
        model.put("logs", logListe);
        ctx.render("home.jte", model);
    }
}
