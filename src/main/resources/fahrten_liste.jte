@param boolean verbunden
@param int status
@param String[][] fahrten

<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Arduino Dashboard</title>

    <script src="https://cdn.tailwindcss.com"></script>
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

<body class="h-screen overflow-hidden">

    <!-- Navigation -->
    <nav class="fixed left-0 top-20 h-[calc(100vh-5rem)] w-50 border-r p-4 bg-yellow-200 text-white">
        <ul>
            <li class="mb-3"><a href="../" class="nav-link">Übersicht</a></li>
            <li class="mb-3 nav-link-shadow">Fahrten</li>
            <li class="mb-3"><a href="../kategorien" class="nav-link">Kategorien & Log-Codes</a></li>
        </ul>
    </nav>

    <!-- Header -->
    <header class="fixed left-0 right-0 top-0 h-20 bg-gray-600 p-4 flex justify-between">
        <h2 class="text-white text-xl font-bold">RoboCar - Fahrten</h2>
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
                        <span class="text-green-500 font-bold">Running</span>
                    </div>
                @endif
                <!--Verbunden?-->
                <div class="bg-green-400 p-2 ml-2 rounded-lg text-green-800 font-bold">
                    ● Connected
                </div>
            @else
                <form action="/fahrten/verbinden" method="post">
                    <button type="submit" class="bg-purple-700 rounded-lg p-1 text-purple-100 font-bold w-32 flex items-center justify-center">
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
                        </tr>
                    @endfor
                </tbody>
            </table>
        </div>
    </main>
</body>
</html>