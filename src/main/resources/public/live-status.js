(() => {
    let wasConnected = document.body.dataset.initialConnected === "true";
    let reloadingMain = false;

    const setLight = (id, activeColor, isActive) => {
        const light = document.getElementById(id);
        if (!light) {
            return;
        }

        light.classList.remove("bg-gray-500", "bg-red-500", "bg-yellow-400", "bg-green-500");
        light.classList.add(isActive ? activeColor : "bg-gray-500");
    };

    const refreshStatus = async () => {
        try {
            const response = await fetch("/status", { cache: "no-store" });
            if (!response.ok) {
                throw new Error("Status request failed: " + response.status);
            }

            const state = await response.json();
            if (
                document.body.dataset.reloadMainOnConnectionChange === "true"
                && state.verbunden !== wasConnected
                && !reloadingMain
            ) {
                reloadingMain = true;
                window.location.reload();
                return;
            }
            wasConnected = state.verbunden;

            document.querySelectorAll("[data-connection-state]").forEach((element) => {
                element.style.display = element.dataset.connectionState === (state.verbunden ? "connected" : "disconnected") ? "" : "none";
            });

            const trafficLight = document.getElementById("traffic-light");
            if (trafficLight) {
                trafficLight.style.display = state.verbunden ? "" : "none";
                setLight("light-red", "bg-red-500", state.status === 2);
                setLight("light-yellow", "bg-yellow-400", state.status === 1);
                setLight("light-green", "bg-green-500", state.status === 0);

                const label = document.getElementById("traffic-label");
                if (state.status === 2) {
                    label.textContent = "Fehler";
                } else if (state.status === 1) {
                    label.textContent = "Warnung";
                } else if (state.status === 0) {
                    label.textContent = state.faehrt ? "Fahrzeug fährt" : "Bereit";
                } else {
                    label.textContent = "Unbekannter Status";
                }
            }
        } catch (error) {
            console.error("Could not refresh connection status", error);
        } finally {
            window.setTimeout(refreshStatus, 1000);
        }
    };

    window.setTimeout(refreshStatus, 1000);
})();
