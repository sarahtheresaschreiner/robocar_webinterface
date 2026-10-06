package de.combinator.handlers;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.NotNull;

import io.javalin.http.Context;
import io.javalin.http.Handler;


public class FahrtenListeHTMLHandler implements Handler{

    @Override
    public void handle(@NotNull Context ctx) throws Exception {

        Map<String, Object> model = new HashMap<>(); 
        model.put("verbunden", false);                  // ob das ESP mit dem Server verbunden ist
        model.put("status", "gruen");                   // fehler, warnung, gruen
        ctx.render("fahrten_liste.jte", model);
    }
}
