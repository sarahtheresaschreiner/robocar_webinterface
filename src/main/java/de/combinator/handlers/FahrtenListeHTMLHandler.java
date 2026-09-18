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
        model.put("zweck", "Hier ist eine Liste aller Fahrten");

        ctx.render("fahrten_liste.jte", model);
    }
}
