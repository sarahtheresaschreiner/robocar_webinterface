package de.combinator.handlers;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.NotNull;

import de.combinator.manager.SideManager;
import io.javalin.http.Context;
import io.javalin.http.Handler;


public class FahrtenListeHTMLHandler implements Handler{

    private SideManager sm;

    public FahrtenListeHTMLHandler(SideManager sm) {
        this.sm = sm;
    }

    @Override
    public void handle(@NotNull Context ctx) throws Exception {

        Map<String, Object> model = new HashMap<>(); 
        model.put("verbunden", sm.isVerbunden());                  // ob das ESP mit dem Server verbunden ist
        model.put("status", sm.getStatus());                   // fehler, warnung, gruen
        model.put("fahrten", sm.getFahrtenListe());
        ctx.render("fahrten_liste.jte", model);
    }
}
