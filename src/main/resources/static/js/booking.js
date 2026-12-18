"use strict";

/* =========================================
   INITIALIZE MAP
========================================= */

const map = L.map("map").setView(
    [25.5941, 85.1376], 12
);

L.tileLayer(
    "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
    {
        maxZoom: 19,
        attribution:
            '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }
).addTo(map);


/* =========================================
   VARIABLES
========================================= */

let pickup = null;
let drop = null;

let pickupMarker = null;
let dropMarker = null;
let routeLayer = null;

let routeDistance = 0;
let routeVersion = 0;

let fares = {};
let submitting = false;

const locationVersion = {
    pickup: 0,
    drop: 0
};

const get = (id) => document.getElementById(id);

const confirmButton = get("confirmBooking");
const message = get("mapMessage");
const bookingForm = get("bookingForm");

const originalConfirmContent = confirmButton.innerHTML;


/* =========================================
   STATUS MESSAGE
========================================= */

function showMessage(text, status = "info") {

    message.textContent = text;

    message.dataset.status = status;

}


/* =========================================
   BUTTON LOADING STATE
========================================= */

function setButtonLoading(button, loading, text = "") {

    if (loading) {

        button.dataset.originalContent = button.innerHTML;

        button.disabled = true;

        button.setAttribute("aria-busy", "true");

        const spinner = document.createElement("i");

        spinner.className = "fa-solid fa-spinner fa-spin";

        spinner.setAttribute("aria-hidden", "true");

        button.replaceChildren(spinner);

        if (text) {

            const label = document.createElement("span");

            label.textContent = text;

            button.appendChild(label);

        }

    } else {

        button.disabled = false;

        button.removeAttribute("aria-busy");

        if (button.dataset.originalContent !== undefined) {

            button.innerHTML = button.dataset.originalContent;

            delete button.dataset.originalContent;

        }

    }

}


/* =========================================
   RESET ROUTE
========================================= */

function resetRoute() {

    routeVersion++;

    routeDistance = 0;

    fares = {};

    get("distance").value = "";

    get("distanceText").textContent = "-- km";

    get("durationText").textContent = "-- min";

    get("totalFare").textContent = "₹0.00";

    get("miniFare").textContent = "₹--";

    get("sedanFare").textContent = "₹--";

    get("suvFare").textContent = "₹--";

    confirmButton.disabled = true;

    if (routeLayer) {

        map.removeLayer(routeLayer);

        routeLayer = null;

    }

}


/* =========================================
   VALIDATE COORDINATES
========================================= */

function validCoordinates(lat, lng) {

    return Number.isFinite(lat) &&
           Number.isFinite(lng) &&
           lat >= -90 &&
           lat <= 90 &&
           lng >= -180 &&
           lng <= 180;

}


/* =========================================
   SELECT LOCATION
========================================= */

function selectLocation(type, lat, lng, name) {

    if (lat == null || lng == null ||
        String(lat).trim() === "" ||
        String(lng).trim() === "") {

        showMessage("Invalid location coordinates.", "error");

        return;
    }

    const position = [
        Number(lat),
        Number(lng)
    ];

    if (!validCoordinates(position[0], position[1])) {

        showMessage("Invalid location coordinates.", "error");

        return;

    }

    locationVersion[type]++;

    resetRoute();

    if (type === "pickup") {

        pickup = position;

        get("pickupLocation").value = name;

        get("pickupLat").value = position[0];

        get("pickupLng").value = position[1];

        if (pickupMarker) {

            map.removeLayer(pickupMarker);

        }

        pickupMarker = L.marker(position)
            .addTo(map)
            .bindPopup("Pickup location");

        get("pickupResults").replaceChildren();

    } else {

        drop = position;

        get("dropLocation").value = name;

        get("dropLat").value = position[0];

        get("dropLng").value = position[1];

        if (dropMarker) {

            map.removeLayer(dropMarker);

        }

        dropMarker = L.marker(position)
            .addTo(map)
            .bindPopup("Destination");

        get("dropResults").replaceChildren();

    }

    if (pickup && drop) {

        map.fitBounds(
            L.latLngBounds([pickup, drop]),
            {
                padding: [40, 40],
                maxZoom: 15
            }
        );

        showMessage(
            "Locations selected. Calculate your route.",
            "success"
        );

    } else {

        map.setView(position, 14);

        showMessage(
            type === "pickup"
                ? "Pickup selected. Choose your destination."
                : "Destination selected. Choose your pickup.",
            "success"
        );

    }

}


/* =========================================
   SEARCH LOCATION
========================================= */

async function searchLocation(type) {

    const input = get(type + "Location");

    const results = get(type + "Results");

    const button = get(type + "Search");

    if (button.disabled || submitting) {

        return;

    }

    const query = input.value.trim();

    results.replaceChildren();

    if (query.length < 3) {

        showMessage(
            "Enter at least 3 characters.",
            "error"
        );

        return;

    }

    const currentVersion = ++locationVersion[type];

    setButtonLoading(button, true);

    showMessage("Searching location...", "loading");

    try {

        const response = await fetch(
            "/customer/map/search?location=" +
            encodeURIComponent(query)
        );

        if (!response.ok) {

            throw new Error("Location search unavailable");

        }

        const locations = await response.json();

        if (currentVersion !== locationVersion[type] ||
            input.value.trim() !== query) {

            return;

        }

        if (!Array.isArray(locations)) {

            throw new Error("Invalid location response");

        }

        if (locations.length === 0) {

            showMessage("No location found.", "error");

            return;

        }

        locations.forEach((location) => {

            const item = document.createElement("button");

            item.type = "button";

            item.className = "location-result";

            item.textContent = location.display_name;

            item.addEventListener("click", () => {

                selectLocation(
                    type,
                    location.lat,
                    location.lon,
                    location.display_name
                );

            });

            results.appendChild(item);

        });

        showMessage(
            "Select a location from the search results."
        );

    } catch (error) {

        if (currentVersion === locationVersion[type]) {

            showMessage(
                "Unable to search location. Please try again.",
                "error"
            );

        }

    } finally {

        setButtonLoading(button, false);

    }

}


/* =========================================
   SEARCH BUTTON EVENTS
========================================= */

get("pickupSearch").addEventListener("click", () => {

    searchLocation("pickup");

});

get("dropSearch").addEventListener("click", () => {

    searchLocation("drop");

});


/* =========================================
   LOCATION INPUT EVENTS
========================================= */

["pickup", "drop"].forEach((type) => {

    const input = get(type + "Location");

    // Search using Enter key

    input.addEventListener("keydown", (event) => {

        if (event.key === "Enter" && !event.isComposing) {

            event.preventDefault();

            searchLocation(type);

        }

    });


    // Reset coordinates when location is edited

    input.addEventListener("input", () => {

        locationVersion[type]++;

        resetRoute();

        get(type + "Lat").value = "";

        get(type + "Lng").value = "";

        get(type + "Results").replaceChildren();

        if (type === "pickup") {

            pickup = null;

            if (pickupMarker) {

                map.removeLayer(pickupMarker);

                pickupMarker = null;

            }

        } else {

            drop = null;

            if (dropMarker) {

                map.removeLayer(dropMarker);

                dropMarker = null;

            }

        }

        showMessage(
            "Search and select a location to continue."
        );

    });

});


/* =========================================
   CURRENT LOCATION USING GPS
========================================= */

get("currentLocation").addEventListener("click", () => {

    const button = get("currentLocation");

    if (button.disabled || submitting) {

        return;

    }

    if (!navigator.geolocation) {

        showMessage(
            "Geolocation is not supported by your browser.",
            "error"
        );

        return;

    }

    const currentVersion = ++locationVersion.pickup;

    get("pickupResults").replaceChildren();

    setButtonLoading(
        button,
        true,
        "Getting location..."
    );

    showMessage(
        "Getting your current location...",
        "loading"
    );

    navigator.geolocation.getCurrentPosition(

        (position) => {

            setButtonLoading(button, false);

            if (currentVersion !== locationVersion.pickup) {

                return;

            }

            const lat = position.coords.latitude;

            const lng = position.coords.longitude;

            selectLocation(
                "pickup",
                lat,
                lng,
                "Current Location (" +
                lat.toFixed(5) + ", " +
                lng.toFixed(5) + ")"
            );

        },

        () => {

            setButtonLoading(button, false);

            if (currentVersion !== locationVersion.pickup) {

                return;

            }

            showMessage(
                "Unable to access your location. Check browser permissions.",
                "error"
            );

        },

        {
            enableHighAccuracy: true,
            timeout: 10000,
            maximumAge: 0
        }

    );

});


/* =========================================
   CALCULATE FARE FROM BACKEND
========================================= */

async function loadFare(vehicleType, distance) {

    const response = await fetch(

        "/customer/calculate-fare?vehicleType=" +
        encodeURIComponent(vehicleType) +
        "&distance=" +
        encodeURIComponent(distance)

    );

    if (!response.ok) {

        throw new Error("Fare calculation failed");

    }

    const fare = Number(await response.json());

    if (!Number.isFinite(fare) || fare <= 0) {

        throw new Error("Invalid fare response");

    }

    return fare;

}


/* =========================================
   UPDATE SELECTED VEHICLE FARE
========================================= */

function updateSelectedFare() {

    const selected = document.querySelector(
        'input[name="vehicleType"]:checked'
    );

    if (!selected ||
        routeDistance <= 0 ||
        !Number.isFinite(fares[selected.value])) {

        get("totalFare").textContent = "₹0.00";

        confirmButton.disabled = true;

        return;

    }

    get("totalFare").textContent =
        "₹" + fares[selected.value].toFixed(2);

    confirmButton.disabled = submitting;

}


/* =========================================
   CALCULATE ROAD ROUTE
========================================= */

get("calculateRoute").addEventListener("click", async () => {

    const button = get("calculateRoute");

    if (button.disabled || submitting) {

        return;

    }

    if (!pickup || !drop) {

        showMessage(
            "Select pickup and destination first.",
            "error"
        );

        return;

    }

    resetRoute();

    const currentVersion = routeVersion;

    setButtonLoading(
        button,
        true,
        "Calculating route..."
    );

    showMessage(
        "Calculating your route and estimated fares...",
        "loading"
    );

    try {

        const params = new URLSearchParams({

            pickupLat: pickup[0],

            pickupLng: pickup[1],

            dropLat: drop[0],

            dropLng: drop[1]

        });

        const response = await fetch(
            "/customer/map/route?" + params
        );

        if (!response.ok) {

            throw new Error("Route unavailable");

        }

        const data = await response.json();

        if (currentVersion !== routeVersion) {

            return;

        }

        const distance = Number(data.distance);

        const duration = Number(data.duration);

        if (!Number.isFinite(distance) ||
            distance <= 0 ||
            !Number.isFinite(duration) ||
            duration < 0) {

            throw new Error("Invalid route response");

        }

        const geometry = JSON.parse(data.geometry);

        routeLayer = L.geoJSON(

            geometry,

            {
                style: {
                    color: "#2563eb",
                    weight: 6,
                    opacity: 0.9,
                    lineCap: "round",
                    lineJoin: "round"
                }
            }

        ).addTo(map);

        const bounds = routeLayer.getBounds();

        if (!bounds.isValid()) {

            throw new Error("Invalid route geometry");

        }

        map.fitBounds(bounds, {

            padding: [35, 35],

            maxZoom: 17

        });

        routeDistance = distance;

        get("distance").value = routeDistance;

        get("distanceText").textContent =
            routeDistance.toFixed(2) + " km";

        get("durationText").textContent =
            Math.ceil(duration) + " min";


        // Calculate fares using existing backend APIs

        const prices = await Promise.all([

            loadFare("MINI", distance),

            loadFare("SEDAN", distance),

            loadFare("SUV", distance)

        ]);

        if (currentVersion !== routeVersion) {

            return;

        }

        fares = {

            MINI: prices[0],

            SEDAN: prices[1],

            SUV: prices[2]

        };

        get("miniFare").textContent =
            "₹" + fares.MINI.toFixed(2);

        get("sedanFare").textContent =
            "₹" + fares.SEDAN.toFixed(2);

        get("suvFare").textContent =
            "₹" + fares.SUV.toFixed(2);

        updateSelectedFare();

        showMessage(
            "Route calculated. Choose your vehicle to continue.",
            "success"
        );

    } catch (error) {

        if (currentVersion === routeVersion) {

            resetRoute();

            showMessage(
                "Unable to calculate route. Please try again.",
                "error"
            );

        }

    } finally {

        setButtonLoading(button, false);

    }

});


/* =========================================
   VEHICLE CHANGE
========================================= */

document.querySelectorAll(

    'input[name="vehicleType"]'

).forEach((input) => {

    input.addEventListener("change", updateSelectedFare);

});


/* =========================================
   VALIDATE BOOKING BEFORE SUBMIT
========================================= */

bookingForm.addEventListener("submit", (event) => {

    const selected = document.querySelector(
        'input[name="vehicleType"]:checked'
    );

    if (submitting) {

        event.preventDefault();

        return;

    }

    if (!pickup ||
        !drop ||
        !selected ||
        routeDistance <= 0 ||
        !Number.isFinite(fares[selected.value]) ||
        confirmButton.disabled) {

        event.preventDefault();

        showMessage(
            "Calculate route and select a vehicle first.",
            "error"
        );

        return;

    }

    submitting = true;

    confirmButton.disabled = true;

    confirmButton.setAttribute("aria-busy", "true");

    const spinner = document.createElement("i");

    spinner.className = "fa-solid fa-spinner fa-spin";

    spinner.setAttribute("aria-hidden", "true");

    const label = document.createElement("span");

    label.textContent = "Confirming booking...";

    confirmButton.replaceChildren(spinner, label);

});


/* =========================================
   RESPONSIVE MAP
========================================= */

if ("ResizeObserver" in window) {

    const mapObserver = new ResizeObserver(() => {

        map.invalidateSize({
            pan: false
        });

    });

    mapObserver.observe(get("map"));

} else {

    window.addEventListener("resize", () => {

        map.invalidateSize();

    });

}


/* =========================================
   RESTORE PAGE AFTER BROWSER BACK
========================================= */

window.addEventListener("pageshow", (event) => {

    submitting = false;

    confirmButton.innerHTML = originalConfirmContent;

    confirmButton.removeAttribute("aria-busy");

    if (event.persisted) {

        // Require a fresh route after back navigation

        resetRoute();

        showMessage(
            "Calculate your route again before booking."
        );

    }

    updateSelectedFare();

    map.invalidateSize();

});


/* =========================================
   INITIAL STATE
========================================= */

// Do not trust restored distance without recalculation

resetRoute();

["pickup", "drop"].forEach((type) => {

    get(type + "Lat").value = "";

    get(type + "Lng").value = "";

});