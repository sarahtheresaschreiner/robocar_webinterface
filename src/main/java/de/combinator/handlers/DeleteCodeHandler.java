package de.combinator.handlers;

import org.jetbrains.annotations.NotNull;

import de.combinator.manager.SideManager;
import io.javalin.http.Context;
import io.javalin.http.Handler;

public class DeleteCodeHandler implements Handler{

    private SideManager sm;

    public DeleteCodeHandler(SideManager sm) {
        this.sm = sm;
    }

    @Override
    public void handle(@NotNull Context ctx) throws Exception {
        sm.deleteCodeById(ctx.pathParam("id"));
        ctx.redirect("/kategorien");
    }
}
