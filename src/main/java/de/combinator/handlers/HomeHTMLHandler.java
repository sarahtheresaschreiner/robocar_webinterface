package de.combinator.handlers;

// >>> LEVEL 002: docs/level-002.md <<<

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.NotNull;

import io.javalin.http.Context;
import io.javalin.http.Handler;

public class HomeHTMLHandler implements Handler {

    @Override
    public void handle(@NotNull Context ctx) throws Exception {

        Map<String, Object> model = new HashMap<>();
        model.put("zweck", "Home-Seite");
        ctx.render("home.jte", model);
    }
}
