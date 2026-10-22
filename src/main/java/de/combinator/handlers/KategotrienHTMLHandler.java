package de.combinator.handlers;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.NotNull;

import de.combinator.manager.SideManager;
import io.javalin.http.Context;
import io.javalin.http.Handler;

public class KategotrienHTMLHandler implements Handler{

    private SideManager sm;  

    public KategotrienHTMLHandler(SideManager sm) {
        this.sm = sm;
    }

    @Override
    public void handle(@NotNull Context ctx) throws Exception {

        Map<String, Object> model = new HashMap<>();
        model.put("verbunden", sm.isVerbunden());                  // ob das ESP mit dem Server verbunden ist
        model.put("kategorien", sm.getKategorien());
        model.put("codes", sm.getCodes());
        ctx.render("kategorien.jte", model);
    }
    
}
