@param boolean verbunden
@param int status
@param String[][] logs
@param boolean faehrt

<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>RoboCar Dashboard</title>

    <link href="/tailwind.css" rel="stylesheet">
    <style>
        .nav-link {
            text-shadow: 0 1px 2px rgb(0 0 0 / 35%);
            transition: text-shadow 300ms;
        }

        .nav-link:hover {
            text-shadow: 0 0 8px rgb(0 0 0 / 80%);
        }

        .nav-link-shadow {
            text-shadow: 0 0 12px rgb(0 0 0 / 100%), 0 0 4px rgb(0 0 0 / 100%);
        }
    </style>
</head>

<body class="h-screen overflow-hidden">

    <!-- Navigation -->
    <nav class="fixed left-0 top-20 h-[calc(100vh-5rem)] w-50 border-r p-4 bg-purple-300 text-white">
        <ul>
            <li class="mb-3 nav-link-shadow">Live Dashboard</li>
            <li class="mb-3"><a href="/fahrten" class="nav-link">Fahrten</a></li>
            <li class="mb-3"><a href="/kategorien" class="nav-link">Kategorien & Log-Codes</a></li>
        </ul>
    </nav>

    <!-- Header -->
    <header class="fixed left-0 right-0 top-0 h-20 bg-gray-600 p-4 flex justify-between">
        <h2 class="text-white text-xl font-bold">RoboCar - Dashboard</h2>
        <div class="flex items-center justify-between">

            @if (verbunden)
                @if (status==2)
                    <div class="flex items-center gap-2 rounded-lg bg-gray-300 p-1 pr-3 w-24">
                        <div class="flex flex-col gap-1">
                            <span class="h-3 w-3 rounded-full bg-red-500"></span>
                            <span class="h-3 w-3 rounded-full bg-gray-500"></span>
                            <span class="h-3 w-3 rounded-full bg-gray-500"></span>
                        </div>
                        <span class="text-red-600 font-bold">Fehler</span>
                    </div>
                @endif
                @if (status==1)
                    <div class="flex items-center gap-2 rounded-lg bg-gray-300 p-1 pr-3 w-24">
                        <div class="flex flex-col gap-1">
                            <span class="h-3 w-3 rounded-full bg-gray-500"></span>
                            <span class="h-3 w-3 rounded-full bg-yellow-400"></span>
                            <span class="h-3 w-3 rounded-full bg-gray-500"></span>
                        </div>
                        <span class="text-yellow-600 font-bold">Warnung</span>
                    </div>
                @endif
                @if (status==0)
                    <div class="flex items-center gap-2 rounded-lg bg-gray-300 p-1 pr-3 w-24">
                        <div class="flex flex-col gap-1">
                            <span class="h-3 w-3 rounded-full bg-gray-500"></span>
                            <span class="h-3 w-3 rounded-full bg-gray-500"></span>
                            <span class="h-3 w-3 rounded-full bg-green-500"></span>
                        </div>
                        <span class="text-green-500 font-bold">
                            @if (faehrt)
                            Fahrzeug fährt
                            @endif
                            @if (!faehrt)
                            Bereit
                            @endif
                        </span>
                    </div>
                @endif

                <!--Verbunden?-->
                <div class="bg-green-400 p-2 ml-2 rounded-lg text-green-800 font-bold">
                    ● Connected
                </div>

            @else
                <form action="/verbinden" method="post">
                    <button class="bg-purple-700 rounded-lg p-1 text-purple-100 font-bold w-32 flex items-center justify-center">
                        + Verbinden
                    </button>
                </form>
                <!--Verbunden?-->
                <div class="bg-gray-200 p-1 ml-2 rounded-lg font-bold text-gray-700">
                    ● Disconnected
                </div>
            @endif

        </div>
    </header>


    <!-- Hauptbereich -->
    <main class="ml-48 pt-20">
        @if (verbunden)
        <div class="flex justify-between pl-6 pr-6 pt-4">
            @if (!faehrt)
            <form action="\fahrt_starten" method="post">
                <button class="bg-green-400  p-1 ml-2 rounded-lg font-bold text-green-800">
                    Fahrt starten
                </button>
            </form>
            @endif
            @if (faehrt)
            <form action="\fahrt_stoppen" method="post">
                <button class="bg-red-200 p-1 ml-2 rounded-lg font-bold text-red-600">
                    Fahrt STOPPEN
                </button>
            </form>
            @endif
            <form action="\trennen" method="post">
                <button class="bg-gray-200 p-1 ml-2 rounded-lg font-bold text-gray-700">
                    Trennen
                </button>
            </form>
        </div>
        
        <div class="p-6 mt-4 mb-4 mr-4 ml-6 border rounded-xl border-purple-300">
            <div class="flex items-center justify-between">
                <h2 class="text-purple-700 text-xl font-bold">Logs</h2>
                <select id="log-filter" class="border rounded-lg p-2">
                    <option value="alle">Alle</option>
                    <option value="INFO">Info</option>
                    <option value="WARNUNG">Warnung</option>
                    <option value="FEHLER">Fehler</option>
                </select>
            </div>

            <div id="log-output" class="mt-4 h-[calc(100vh-16rem)] max-h-[calc(100vh-16rem)] min-h-48 overflow-auto bg-black p-4 text-white">
                @for (String[] log : logs)
                    <div class="mb-1 grid grid-cols-[6rem_5rem_1fr] gap-2 font-mono" data-level="${log[1]}">
                        <span class="text-gray-400">${log[0]}</span>
                        <span class="font-bold">${log[1]}</span>
                        <span>${log[2]}</span>
                    </div>
                @endfor
            </div>
        </div>
        @endif
    </main>

    <script>
        // Verweise auf die Log-Ausgabe und das Filter-Auswahlfeld speichern.
        const logOutput = document.getElementById("log-output");
        const filter = document.getElementById("log-filter");

        // Die Live-Aktualisierung wird nur ausgeführt, wenn beide Elemente existieren.
        if (logOutput && filter) {
            // Merkt sich die Anzahl der bereits angezeigten Logs für den Parameter "after".
            let displayedLogCount = logOutput.children.length;

            // Scrollt die Log-Ausgabe automatisch ganz nach unten.
            const scrollLogsToBottom = () => {
                logOutput.scrollTop = logOutput.scrollHeight;
            };

            // Blendet Zeilen anhand der ausgewählten Log-Stufe ein oder aus.
            const applyLogFilter = () => {
                logOutput.querySelectorAll("[data-level]").forEach((row) => {
                    const matchesFilter = filter.value === "alle" || row.dataset.level === filter.value;
                    row.style.display = matchesFilter ? "grid" : "none";
                });
                scrollLogsToBottom();
            };

            // Fragt neue Logs ab und fügt sie an die bestehende Ausgabe an.
            const refreshLogs = async () => {
                try {
                    // Nur Logs ab dem bereits angezeigten Index werden vom Server angefordert.
                    const response = await fetch("/logs?after=" + displayedLogCount);
                    if (!response.ok) {
                        throw new Error("Log request failed: " + response.status);
                    }

                    // HTML-Antwort parsen, ohne sie direkt als aktive Seitennavigation einzufügen.
                    const template = document.createElement("template");
                    template.innerHTML = await response.text();

                    // Nur gerenderte Elemente mit einer Log-Stufe werden übernommen.
                    const newRows = template.content.querySelectorAll("[data-level]");
                    newRows.forEach((row) => {
                        logOutput.appendChild(row);
                        displayedLogCount++;
                    });

                    // Neue Zeilen direkt nach dem aktuellen Filter anzeigen.
                    if (newRows.length > 0) {
                        applyLogFilter();
                    }
                } catch (error) {
                    console.error("Could not refresh logs", error);
                } finally {
                    // Auch nach einem Fehler wird die Abfrage in einer Sekunde wiederholt.
                    window.setTimeout(refreshLogs, 1000);
                }
            };

            // Filteränderungen sofort anwenden und beim Laden den Ausgangszustand setzen.
            filter.addEventListener("change", applyLogFilter);
            applyLogFilter();

            // Die erste Aktualisierung wird eine Sekunde nach dem Laden der Seite gestartet.
            window.setTimeout(refreshLogs, 1000);

            // Fällt die Log-Ausgabe durch andere Änderungen kürzer oder länger, wird nach unten gescrollt.
            new MutationObserver(scrollLogsToBottom).observe(logOutput, {
                childList: true,
                subtree: true,
                characterData: true
            });
        }
    </script>

</body>
</html>