package de.combinator.handlers;

import org.jetbrains.annotations.NotNull;

import de.combinator.manager.SideManager;
import io.javalin.http.Context;
import io.javalin.http.Handler;

public class FahrtStoppenHandler implements Handler {
    private SideManager sm;

    public FahrtStoppenHandler(SideManager sm){
        this.sm = sm;
    }

    @Override
    public void handle(@NotNull Context ctx) throws Exception {
        sm.fahrtStoppen(false);
        ctx.redirect("/");
    }
}


