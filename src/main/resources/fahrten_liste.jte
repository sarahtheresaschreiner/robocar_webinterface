@param boolean verbunden
@param int status
@param String[][] fahrten

<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>RoboCar - Fahrtenübersicht</title>

    <link href="/tailwind.css" rel="stylesheet">
    <style>
        .nav-link {
            text-shadow: 0 1px 3px rgb(0 0 0 / 60%);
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

<body class="h-screen">

    <!-- Navigation -->
    <nav class="fixed left-0 top-20 h-[calc(100vh-5rem)] w-50 border-r p-4 bg-yellow-200 text-white">
        <ul>
            <li class="mb-3"><a href="../" class="nav-link">Live Dashboard</a></li>
            <li class="mb-3 nav-link-shadow">Fahrten</li>
            <li class="mb-3"><a href="../kategorien" class="nav-link">Kategorien & Log-Codes</a></li>
        </ul>
    </nav>

    <!-- Header -->
    <header class="fixed left-0 right-0 top-0 h-20 bg-gray-600 p-4 flex justify-between">
        <h2 class="text-white text-xl font-bold">RoboCar - Fahrten-Übersicht</h2>
        <div class="flex items-center justify-between">

            <form action="/fahrten/verbinden" method="post" data-connection-state="disconnected" style="${verbunden ? "display:none" : ""}">
                <button type="submit" class="bg-purple-700 rounded-lg p-1 text-purple-100 font-bold w-32 flex items-center justify-center">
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
        <div class="p-6 mt-4 mb-4 mr-4 ml-6 border rounded-xl border-purple-300">
            <table class="text-left w-full table-auto border-collapse">
                <thead>
                    <tr>
                        <th class="border-b border-gray-400 px-4 py-2">Datum</th>
                        <th class="border-b border-gray-400 px-4 py-2">Uhrzeit</th>
                        <th class="border-b border-gray-400 px-4 py-2">Dauer</th>
                        <th class="border-b border-gray-400 px-4 py-2">Ziel erreicht</th>
                    </tr>
                </thead>
                <tbody>
                    @for(String[] fahrt : fahrten)
                        <tr class="hover:bg-purple-50" role="link" onclick="window.location.href='/fahrten/${fahrt[0]}'">
                            <td class="border-b border-gray-400 px-4 py-2">${fahrt[1]}</td>
                            <td class="border-b border-gray-400 px-4 py-2">${fahrt[2]}</td>
                            <td class="border-b border-gray-400 px-4 py-2">${fahrt[3]}</td>
                            <td class="border-b border-gray-400 px-4 py-2">${fahrt[4]}</td>
                            <!-- fahrt[0] = id -->
                        </tr>
                    @endfor
                </tbody>
            </table>
        </div>
    </main>
    <script src="/live-status.js"></script>
</body>
</html>