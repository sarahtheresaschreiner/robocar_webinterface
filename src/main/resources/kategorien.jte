@param boolean verbunden
@param int status

<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Arduino Dashboard</title>

    <script src="https://cdn.tailwindcss.com"></script>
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
    <nav class="fixed left-0 top-20 h-[calc(100vh-5rem)] w-50 border-r p-4 bg-cyan-200 text-white">
        <ul>
            <li class="mb-3"><a href="../" class="nav-link">Übersicht</a></li>
            <li class="mb-3"><a href="../fahrten" class="nav-link">Fahrten</a></li>
            <li class="mb-3 nav-link-shadow">Kategorien & Log-Codes</li>
        </ul>
    </nav>

    <!-- Header -->
    <header class="fixed left-0 right-0 top-0 h-20 bg-gray-600 p-4 flex justify-between">
        <h2 class="text-white text-xl font-bold">RoboCar - Kategorien & Log-Codes</h2>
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
                <form action="/kategorien/verbinden" method="post">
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
        <div class="p-6 mt-4 mb-4 mr-4 ml-6 border rounded-xl border-purple-300">
            inhalt Kategorien
            <!-- <table>
                <thead>
                    <tr>
                        <th>Datum</th>
                        <th>Uhrzeit</th>
                        <th>Dauer</th>
                        <th>Ziel erreicht</th>
                    </tr>
                </thead>
                <tbody>
                    @for(String[] fahrt : fahrten)
                        <tr>
                            <td>${fahrt[0]}</td>
                            <td>${fahrt[1]}</td>
                            <td>${fahrt[2]}</td>
                            <td>${fahrt[3]}</td>
                        </tr>
                    @endfor
                </tbody>
            </table> -->
        </div>
    </main>
</body>
</html>