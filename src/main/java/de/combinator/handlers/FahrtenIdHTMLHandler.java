package de.combinator.handlers;


import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.NotNull;

import de.combinator.manager.SideManager;
import de.combinator.models.Fahrt;
import io.javalin.http.Context;
import io.javalin.http.Handler;

public class FahrtenIdHTMLHandler implements Handler{

    private SideManager sm;

    public FahrtenIdHTMLHandler(SideManager sm) {
        this.sm = sm;
    }

    @Override
    public void handle(@NotNull Context ctx) throws Exception {
        Map<String, Object> model = new HashMap<>();
        int id = Integer.parseInt(ctx.pathParam("id"));
        Fahrt mFahrt = sm.getFahrt(id);
        String[][] fahrtLogs = sm.getFahrtLogs(id);

        String dauer = "" + (((mFahrt.dauer) - (mFahrt.dauer % 60))/60) + ":" + (mFahrt.dauer % 60) + "min";

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        String datum = Instant.ofEpochMilli(Long.parseLong(mFahrt.startTimestamp))
                .atZone(ZoneId.systemDefault())
                .format(formatter);

        String erfolgreich;
        if(mFahrt.erfolgreich){
            erfolgreich = "Ja";
        }else{
            erfolgreich = "Nein";
        }

        model.put("dauer", dauer);
        model.put("datum", datum);
        model.put("erfolgreich", erfolgreich);
        model.put("fahrtId", ctx.pathParam("id"));
        model.put("logs", fahrtLogs);
        model.put("verbunden", sm.isVerbunden());

        ctx.render("fahrtenID.jte", model);
    }
}
