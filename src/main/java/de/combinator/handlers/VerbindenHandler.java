package de.combinator.handlers;

import org.jetbrains.annotations.NotNull;

import de.combinator.manager.SideManager;
import io.javalin.http.Context;
import io.javalin.http.Handler;

/**
 * VerbindenHandler
 */
public class VerbindenHandler implements Handler{

    private final String redirectRoute;
    private SideManager sm;
    
    public VerbindenHandler(String redirectRoute, SideManager sm) {
        this.redirectRoute = redirectRoute;
        this.sm = sm;
    }

    @Override
    public void handle(@NotNull Context ctx) throws Exception {
        sm.verbinden();
        if (redirectRoute.contains("{id}")) {
            ctx.redirect(redirectRoute.replace("{id}", ctx.pathParam("id")));
            return;
        }
        ctx.redirect(redirectRoute);
    }
}
