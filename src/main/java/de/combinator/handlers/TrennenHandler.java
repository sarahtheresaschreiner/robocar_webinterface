package de.combinator.handlers;

import org.jetbrains.annotations.NotNull;

import de.combinator.manager.SideManager;
import io.javalin.http.Context;
import io.javalin.http.Handler;

/**
 * VerbindenHandler
 */
public class TrennenHandler implements Handler{

    private SideManager sm;
    
    public TrennenHandler(SideManager sm) {
        this.sm = sm;
    }

    @Override
    public void handle(@NotNull Context ctx) throws Exception {
        sm.trennen();
        ctx.redirect("/");
    }
}
