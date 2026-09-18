package de.combinator;

// >>> START: docs/start.md <<<
// Hier werden alle Routen registriert.
// Neue Route hinzufügen: config.routes.get("/meine-url", new MeinHandler());

import java.nio.file.Path;
import java.util.function.Consumer;
import de.combinator.handlers.*;
import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.resolve.DirectoryCodeResolver;
import io.javalin.config.JavalinConfig;
import io.javalin.rendering.template.JavalinJte;

public class AppConfig implements Consumer<JavalinConfig>
{
    public void accept(JavalinConfig config)
    {
        config.routes.get("/", new HomeHTMLHandler());
        config.routes.get("/fahrten", new FahrtenListeHTMLHandler());
        config.routes.get("/fahrten/id", new FahrtenIdHTMLHandler());
        config.routes.get("/kategorien", new KategotrienHTMLHandler());

        // GET/POST
        /* config.routes.get("/schueler/add", new SchuelerAddHandler());
        config.routes.post("/schueler/add", new SchuelerAddHandler()); */

        // Template-Engine konfigurieren (nicht anfassen)
        TemplateEngine templateEngine = TemplateEngine.create(
            new DirectoryCodeResolver(Path.of("src/main/resources")),
            ContentType.Html
        );
        config.fileRenderer(new JavalinJte(templateEngine));
    }
}
