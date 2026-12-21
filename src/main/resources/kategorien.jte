@param boolean verbunden
@param String[][] codes
@param String[][] kategorien

<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>RoboCar - Kategorien & Codes</title>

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
        .table-no-last-row-border tbody tr:last-child td {
            border-bottom: none;
        }
    </style>
</head>

<body class="h-screen">

    <!-- Navigation -->
    <nav class="fixed left-0 top-20 h-[calc(100vh-5rem)] w-50 border-r p-4 bg-cyan-200 text-white">
        <ul>
            <li class="mb-3"><a href="../" class="nav-link">Live Dashboard</a></li>
            <li class="mb-3"><a href="../fahrten" class="nav-link">Fahrten</a></li>
            <li class="mb-3 nav-link-shadow">Kategorien & Log-Codes</li>
        </ul>
    </nav>

    <!-- Header -->
    <header class="fixed left-0 right-0 top-0 h-20 bg-gray-600 p-4 flex justify-between">
        <h2 class="text-white text-xl font-bold">RoboCar - Kategorien & Log-Codes</h2>
        <div class="flex items-center justify-between">

            <form action="/kategorien/verbinden" method="post" data-connection-state="disconnected" style="${verbunden ? "display:none" : ""}">
                <button class="bg-purple-700 rounded-lg p-1 text-purple-100 font-bold w-32 flex items-center justify-center">
                    + Verbinden
                </button>
            </form>
            <div class="bg-green-400 p-2 ml-2 rounded-lg text-green-800 font-bold" data-connection-state="connected" style="${!verbunden ? "display:none" : ""}">
                ● Connected
            </div>
            <div class="bg-gray-200 p-1 ml-2 rounded-lg font-bold text-gray-700" data-connection-state="disconnected" style="${verbunden ? "display:none" : ""}">
                ● Disconnected
            </div>
        </div>
    </header>

    <!-- Hauptbereich -->
    <main class="ml-48 pt-20">
        <div class="p-6 mt-4 mb-4 mr-4 ml-6">
            <table class="table-no-last-row-border text-left w-full table-auto border border-separate border-spacing-0 rounded-xl border-purple-300 mb-6">
                <caption class="caption-top text-xl mb-2 font-bold">
                    Kategorien
                </caption>

                <thead>
                    <tr>
                        <th class="border-b border-gray-400 px-4 py-2">Prefix</th>
                        <th class="border-b border-gray-400 px-4 py-2">Bezeichnung</th>
                    </tr>
                </thead>

                <tbody>
                    @for(String[] k : kategorien)
                        <tr>
                            <td class="border-b border-gray-400 px-4 py-2">${k[0]}</td>
                            <td class="border-b border-gray-400 px-4 py-2">${k[1]}</td>
                        </tr>
                    @endfor
                </tbody>
            </table>

            <table class="table-no-last-row-border text-left w-full table-auto border border-separate border-spacing-0 rounded-xl border-purple-300">

                <caption class="caption-top text-xl pb-2 font-bold">
                    Codes
                </caption>

                <thead>
                    <tr>
                        <th class="border-b border-gray-400 px-4 py-2">Code</th>
                        <th class="border-b border-gray-400 px-4 py-2">Kategorie</th>
                        <th class="border-b border-gray-400 px-4 py-2">Bezeichnung</th>
                        <th class="border-b border-gray-400 px-4 py-2"></th>
                    </tr>
                </thead>

                <tbody>
                    @for(String[] c : codes)
                        <tr>
                            <td class="border-b border-gray-400 px-4 py-2">${c[0]}</td>
                            <td class="border-b border-gray-400 px-4 py-2">${c[1]}</td>
                            <td class="border-b border-gray-400 px-4 py-2">${c[2]}</td>
                            <td class="border-b border-gray-400 px-4 py-2"><form action="deleteCode/${c[3]}" method="post"><button class="bg-red-600 text-red-950 font-bold rounded-md px-6 py-4">X</button></form></td>
                        </tr>
                    @endfor
                </tbody>

            </table>

            <h2 class="caption-top text-xl mb-2 mt-4 font-bold" style="text-align: center;">Neuen Code hinzufügen</h2>
            <form action="/addCode" method="post" class="border border-purple-300 rounded-xl p-4">

                <div class="flex flex-col gap-2">
                    <input type="text" name="code" placeholder="Code"
                           class="border border-gray-400 rounded-lg px-4 py-2" required>

                    <input type="text" name="bezeichnung"  placeholder="Bezeichnung"
                           class="border border-gray-400 rounded-lg px-4 py-2" required>

                    <button type="submit"
                            class="bg-purple-700 rounded-lg p-2 text-purple-100 font-bold">
                        Hinzufügen
                    </button>
                </div>
            </form>
        </div>
    </main>
    
    <script src="/live-status.js"></script>
</body>
</html>