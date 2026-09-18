package de.combinator.handlers;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.NotNull;

import io.javalin.http.Context;
import io.javalin.http.Handler;

public class FahrtenIdHTMLHandler implements Handler{

    @Override
    public void handle(@NotNull Context ctx) throws Exception {

        Map<String, Object> model = new HashMap<>();
        model.put("zweck", "Fahrten id, zeigt fahrt details an");
        ctx.render("fahrtenID.jte", model);
    }
}
