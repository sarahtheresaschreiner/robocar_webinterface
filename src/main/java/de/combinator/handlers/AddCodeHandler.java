package de.combinator.handlers;

import org.jetbrains.annotations.NotNull;


import de.combinator.manager.SideManager;
import io.javalin.http.Context;
import io.javalin.http.Handler;

public class AddCodeHandler implements Handler{

    private SideManager sm;

    public AddCodeHandler(SideManager sm) {
        this.sm = sm;
    }

    @Override
    public void handle(@NotNull Context ctx) throws Exception {
        String code = ctx.formParam("code"); 
        String bezeichnung = ctx.formParam("bezeichnung");

        sm.addCode(code, bezeichnung);

        ctx.redirect("/kategorien");
        return;
    }
}
