# Tutorial: Mit einem Button eine Java-Methode auslösen

In dieser Anwendung wird die Seite mit JTE gerendert und der Webserver läuft mit
Javalin. Ein Button in der Webseite kann Java-Code nicht direkt aufrufen. Der
Browser sendet stattdessen eine HTTP-Anfrage an den Server. Eine Javalin-Route
nimmt die Anfrage entgegen und ruft dort die gewünschte Java-Methode auf.

Der Ablauf ist:

1. Der Benutzer klickt auf den Button.
2. Ein HTML-Formular sendet eine `POST`-Anfrage an eine URL.
3. Javalin leitet die Anfrage an einen Handler weiter.
4. Der Handler ruft die Java-Methode auf.
5. Der Server leitet den Browser zurück zur Seite.

## 1. Den bisherigen `div`-Bereich durch ein Formular ersetzen

In `src/main/resources/home.jte` steht der Bereich „+ Verbinden“ innerhalb des
`@else`-Zweigs. Ersetze dort das bisherige `div` durch ein Formular mit einem
echten Button:

```html
<form action="/verbinden" method="post">
    <button
        type="submit"
        class="bg-purple-700 rounded-lg p-1 text-purple-100 font-bold w-32 flex items-center justify-center cursor-pointer">
        + Verbinden
    </button>
</form>
```

`action="/verbinden"` ist die URL, an die der Browser die Anfrage sendet.
`method="post"` sagt, dass eine `POST`-Anfrage verwendet wird. `type="submit"`
lässt den Button das Formular absenden.

## 2. Die POST-Route in Javalin registrieren

Öffne `src/main/java/de/combinator/AppConfig.java` und füge bei den anderen
Routen diese Zeile hinzu:

```java
config.routes.post("/verbinden", new VerbindenHandler());
```

`post` muss zur Formularmethode `POST` passen. Eine mit `get` registrierte Route
würde diese Formularanfrage nicht bearbeiten.

## 3. Einen Handler mit der Java-Methode erstellen

Erstelle `src/main/java/de/combinator/handlers/VerbindenHandler.java`:

```java
package de.combinator.handlers;

import org.jetbrains.annotations.NotNull;

import io.javalin.http.Context;
import io.javalin.http.Handler;

public class VerbindenHandler implements Handler {

    @Override
    public void handle(@NotNull Context ctx) {
        verbinden();
        ctx.redirect("/");
    }

    private void verbinden() {
        System.out.println("Verbindungsversuch gestartet");
        // Hier den echten Verbindungsaufruf einfügen.
    }
}
```

Wenn der Browser das Formular absendet, führt Javalin `handle` aus. Die Zeile
`verbinden();` ruft dann die Methode `verbinden` auf. Im Beispiel wird nur eine
Nachricht im Server-Terminal ausgegeben. Ersetze diese Beispielaktion durch
den Aufruf deiner Verbindungslogik, zum Beispiel einer Methode in einer
separaten Service-Klasse.

`ctx.redirect("/")` schickt den Browser nach der Aktion zurück auf die
Startseite. Damit führt ein Neuladen nicht direkt denselben Formular-POST
erneut aus.

## 4. Prüfen

1. Starte die Anwendung.
2. Öffne `http://localhost:7070`.
3. Klicke auf „+ Verbinden“.
4. Prüfe das Server-Terminal: Dort sollte „Verbindungsversuch gestartet“
   erscheinen. Anschließend sollte der Browser wieder auf `/` sein.

## Wichtig: Verbindungstatus aktualisieren

Der Handler oben löst die Methode aus, ändert aber noch nicht den Status auf
der Webseite. In `HomeHTMLHandler` wird `verbunden` derzeit bei jedem Aufruf
fest auf `false` gesetzt. Damit der Status nach einem erfolgreichen
Verbindungsversuch als „Connected“ angezeigt wird, muss der Verbindungsstatus
in einer gemeinsam genutzten Komponente oder einem Service gespeichert und
beim Rendern der Startseite daraus gelesen werden. Die tatsächliche
Roboter-/ESP-Verbindung gehört in die Java-Logik auf dem Server, nicht in den
HTML-Button.

## Warum nicht einfach `onclick`?

Ein JavaScript-`onclick` läuft im Browser. Es kann nicht direkt eine Java-Methode
im Javalin-Server aufrufen. Für eine einfache Aktion ist ein Formular mit
`POST` der direkte Weg. Wenn die Seite später ohne Neuladen reagieren soll,
kann JavaScript stattdessen per `fetch` eine `POST`-Anfrage an dieselbe Route
senden; die Java-Methode wird weiterhin auf dem Server ausgeführt.
