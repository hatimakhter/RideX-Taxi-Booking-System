
"use strict";

document.addEventListener("DOMContentLoaded", () => {

    initializeRideStatistics();
    initializeRideFilters();
    initializeRideActions();

});


/* ========================================
   RIDE STATISTICS
======================================== */

function initializeRideStatistics() {

    const cards = Array.from(
        document.querySelectorAll(".history-card")
    );

    const activeRideCount =
        document.getElementById("activeRideCount");

    const completedRideCount =
        document.getElementById("completedRideCount");

    const paidRideFare =
        document.getElementById("paidRideFare");

    if (!activeRideCount ||
        !completedRideCount ||
        !paidRideFare) {

        return;

    }

    let active = 0;
    let completed = 0;
    let paidPaise = 0;

    cards.forEach((card) => {

        const status = card.dataset.status;
        const payment = card.dataset.payment;
        const fare = Number(card.dataset.fare);

        if (status === "ACCEPTED" ||
            status === "IN_PROGRESS") {

            active++;

        }

        if (status === "COMPLETED") {

            completed++;

            if (payment === "PAID" &&
                Number.isFinite(fare) &&
                fare >= 0) {

                paidPaise += Math.round(fare * 100);

            }

        }

    });

    activeRideCount.textContent = active;

    completedRideCount.textContent = completed;

    paidRideFare.textContent = new Intl.NumberFormat(
        "en-IN",
        {
            style: "currency",
            currency: "INR",
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        }
    ).format(paidPaise / 100);

}


/* ========================================
   SEARCH AND FILTERS
======================================== */

function initializeRideFilters() {

    const cards = Array.from(
        document.querySelectorAll(".driver-ride-card")
    );

    const search =
        document.getElementById("rideSearch");

    const statusFilter =
        document.getElementById("statusFilter");

    const paymentFilter =
        document.getElementById("paymentFilter");

    const rideCount =
        document.getElementById("rideCount");

    const noMatchingRides =
        document.getElementById("noMatchingRides");

    const resetFilters =
        document.getElementById("resetRideFilters");

    const clearFilters =
        document.getElementById("clearRideFilters");

    if (!search) {
        return;
    }

    const activeStatuses = [
        "ACCEPTED",
        "IN_PROGRESS"
    ];

    function filterRides() {

        const query = search.value
            .trim()
            .toLowerCase();

        const selectedStatus = statusFilter
            ? statusFilter.value
            : "ALL";

        const selectedPayment = paymentFilter
            ? paymentFilter.value
            : "ALL";

        let visibleCount = 0;

        cards.forEach((card) => {

            const text = card.textContent
                .toLowerCase()
                .replace(/\s+/g, " ");

            const status = card.dataset.status;

            const payment = card.dataset.payment;

            const matchesSearch =
                text.includes(query);

            const matchesStatus =
                selectedStatus === "ALL" ||
                selectedStatus === status ||
                (
                    selectedStatus === "ACTIVE" &&
                    activeStatuses.includes(status)
                );

            const matchesPayment =
                selectedPayment === "ALL" ||
                selectedPayment === payment;

            const visible =
                matchesSearch &&
                matchesStatus &&
                matchesPayment;

            card.hidden = !visible;

            if (visible) {
                visibleCount++;
            }

        });

        if (rideCount) {

            rideCount.textContent =
                `${visibleCount} of ${cards.length} rides`;

        }

        if (noMatchingRides) {

            noMatchingRides.hidden =
                visibleCount !== 0;

        }

    }

    function resetRideFilters() {

        search.value = "";

        if (statusFilter) {
            statusFilter.value = "ALL";
        }

        if (paymentFilter) {
            paymentFilter.value = "ALL";
        }

        filterRides();

    }

    search.addEventListener("input", filterRides);

    if (statusFilter) {

        statusFilter.addEventListener(
            "change",
            filterRides
        );

    }

    if (paymentFilter) {

        paymentFilter.addEventListener(
            "change",
            filterRides
        );

    }

    if (resetFilters) {

        resetFilters.addEventListener(
            "click",
            resetRideFilters
        );

    }

    if (clearFilters) {

        clearFilters.addEventListener(
            "click",
            resetRideFilters
        );

    }

    filterRides();

}


/* ========================================
   RIDE ACTIONS
======================================== */

function initializeRideActions() {

    const forms = Array.from(
        document.querySelectorAll("form[data-ride-action]")
    );

    let submitting = false;

    const buttons = forms
        .map(form => form.querySelector("button[type='submit']"))
        .filter(Boolean);

    const originalContent = new Map();

    buttons.forEach((button) => {

        originalContent.set(
            button,
            button.innerHTML
        );

    });

    forms.forEach((form) => {

        form.addEventListener("submit", (event) => {

            if (submitting) {

                event.preventDefault();

                return;

            }

            const message = form.dataset.confirm;

            if (message && !window.confirm(message)) {

                event.preventDefault();

                return;

            }

            const button = form.querySelector(
                "button[type='submit']"
            );

            submitting = true;

            // Prevent other ride actions during submission

            buttons.forEach((item) => {

                item.disabled = true;

            });

            if (button) {

                button.setAttribute("aria-busy", "true");

                button.innerHTML = `
                    <i class="fa-solid fa-spinner fa-spin"></i>
                    Processing...
                `;

            }

        });

    });

    // Restore buttons after browser back navigation

    window.addEventListener("pageshow", () => {

        submitting = false;

        buttons.forEach((button) => {

            button.disabled = false;

            button.removeAttribute("aria-busy");

            button.innerHTML =
                originalContent.get(button);

        });

    });

}
