package de.combinator;

// >>> START: docs/start.md <<<
// Hier werden alle Routen registriert.
// Neue Route hinzufügen: config.routes.get("/meine-url", new MeinHandler());

import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;
import de.combinator.handlers.*;
import de.combinator.manager.SideManager;
import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.resolve.DirectoryCodeResolver;
import io.javalin.config.JavalinConfig;
import io.javalin.rendering.template.JavalinJte;

public class AppConfig implements Consumer<JavalinConfig>{

    SideManager sm;

    public AppConfig(SideManager sm){
        this.sm = sm;
    }

    public void accept(JavalinConfig config)
    {
        config.staticFiles.add("public", io.javalin.http.staticfiles.Location.CLASSPATH);

        config.routes.get("/", new HomeHTMLHandler(sm));

        config.routes.get("/logs", ctx -> {               
            int after = ctx.queryParamAsClass("after", Integer.class).getOrDefault(0);
            ctx.render("logs.jte", Map.of("logs", sm.getCurrentLogListeString(after)));
        });                         // wird von home.html  regelmäßigm aufgerufen um live neue Logs anzuzeigen

        config.routes.get("/status", ctx -> {
            ctx.json(Map.of(
                "verbunden", sm.isVerbunden(),
                "status", sm.getStatus(),
                "faehrt", sm.faehrt()
            ));
        });         // wird von javascript  regelmäßigm aufgerufen um live den Status anzuzeigen

        config.routes.get("/fahrten", new FahrtenListeHTMLHandler(sm));
        config.routes.get("/fahrten/{id}", new FahrtenIdHTMLHandler(sm));
        config.routes.get("/kategorien", new KategotrienHTMLHandler(sm));

        config.routes.post("/verbinden", new VerbindenHandler("/", sm));
        config.routes.post("/fahrten/verbinden", new VerbindenHandler("/fahrten", sm));
        config.routes.post("/kategorien/verbinden", new VerbindenHandler("/kategorien", sm));
        config.routes.post("/trennen", new TrennenHandler(sm));
        config.routes.post("/fahrt_starten", new FahrtStartenHandler(sm));
        config.routes.post("/fahrt_stoppen", new FahrtStoppenHandler(sm));
        config.routes.post("/fahrten/{id}/verbinden", new VerbindenHandler("/fahrten/{id}", sm));
        config.routes.post("/deleteCode/{id}", new DeleteCodeHandler(sm));
        config.routes.post("/addCode", new AddCodeHandler(sm));

        config.routes.ws("/car", ws -> {                                // für die Websocket-Verbindung
            CarWebSocketHandler handler = new CarWebSocketHandler(sm);

            ws.onConnect(handler::onConnect);
            ws.onMessage(handler::onMessage);
            ws.onClose(handler::onClose);
            ws.onError(handler::onError);
        });

        // Template-Engine konfigurieren (nicht anfassen)
        TemplateEngine templateEngine = TemplateEngine.create(
            new DirectoryCodeResolver(Path.of("src/main/resources")),
            ContentType.Html
        );
        config.fileRenderer(new JavalinJte(templateEngine));
    }
}
