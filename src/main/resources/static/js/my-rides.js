"use strict";

document.addEventListener("DOMContentLoaded", () => {

    /* =========================================
       ELEMENTS
    ========================================= */

    const rideCards = Array.from(
        document.querySelectorAll(".ride-card")
    );

    const filterButtons = document.querySelectorAll(
        ".filter-btn"
    );

    const rideSearch = document.getElementById("rideSearch");

    const rideCount = document.getElementById("rideCount");

    const noFilterResults = document.getElementById(
        "noFilterResults"
    );

    const clearFilters = document.getElementById(
        "clearFilters"
    );

    const activeStatuses = new Set([
        "PENDING",
        "ACCEPTED",
        "IN_PROGRESS"
    ]);

    let currentFilter = "ALL";


    /* =========================================
       CALCULATE RIDE STATISTICS
    ========================================= */

    function updateStatistics() {

        const total = rideCards.length;

        const active = rideCards.filter(card =>
            activeStatuses.has(card.dataset.status)
        ).length;

        const completed = rideCards.filter(card =>
            card.dataset.status === "COMPLETED"
        ).length;

        const cancelled = rideCards.filter(card =>
            card.dataset.status === "CANCELLED"
        ).length;

        document.getElementById("totalRides")
            .textContent = total;

        document.getElementById("activeRides")
            .textContent = active;

        document.getElementById("completedRides")
            .textContent = completed;

        document.getElementById("cancelledRides")
            .textContent = cancelled;

    }


    /* =========================================
       FILTER AND SEARCH RIDES
    ========================================= */

    function filterRides() {

        const query = rideSearch
            ? rideSearch.value.trim().toLowerCase()
            : "";

        let visibleCount = 0;

        rideCards.forEach(card => {

            const status = card.dataset.status;

            const rideText = card.textContent.toLowerCase();

            let matchesStatus = false;

            if (currentFilter === "ALL") {

                matchesStatus = true;

            } else if (currentFilter === "ACTIVE") {

                matchesStatus = activeStatuses.has(status);

            } else {

                matchesStatus = status === currentFilter;

            }

            const matchesSearch = rideText.includes(query);

            const visible = matchesStatus && matchesSearch;

            card.hidden = !visible;

            if (visible) {

                visibleCount++;

            }

        });

        if (rideCount) {

            rideCount.textContent =
                visibleCount + (visibleCount === 1 ? " ride" : " rides");

        }

        if (noFilterResults) {

            noFilterResults.hidden =
                visibleCount !== 0 || rideCards.length === 0;

        }

    }


    /* =========================================
       SELECT FILTER
    ========================================= */

    function selectFilter(filter) {

        currentFilter = filter;

        filterButtons.forEach(button => {

            const selected = button.dataset.filter === filter;

            button.classList.toggle("active", selected);

            button.setAttribute(
                "aria-pressed",
                String(selected)
            );

        });

        filterRides();

    }


    /* Filter Button Events */

    filterButtons.forEach(button => {

        button.addEventListener("click", () => {

            selectFilter(button.dataset.filter);

        });

    });


    /* Search Event */

    if (rideSearch) {

        rideSearch.addEventListener("input", filterRides);

    }


    /* Clear Filters */

    if (clearFilters) {

        clearFilters.addEventListener("click", () => {

            if (rideSearch) {

                rideSearch.value = "";

            }

            selectFilter("ALL");

        });

    }


    /* =========================================
       CANCELLATION DIALOG
    ========================================= */

    const cancelDialog = document.getElementById(
        "cancelDialog"
    );

    const cancelTitle = document.getElementById(
        "cancelTitle"
    );

    const keepRide = document.getElementById(
        "keepRide"
    );

    const confirmCancel = document.getElementById(
        "confirmCancel"
    );

    const cancelForms = document.querySelectorAll(
        ".cancel-ride-form"
    );

    let selectedForm = null;

    let approvedForm = null;

    let submitting = false;


    /* =========================================
       SUBMISSION LOADING STATE
    ========================================= */

    function startCancellation(form) {

        submitting = true;

        const button = form.querySelector(
            'button[type="submit"]'
        );

        if (button) {

            button.disabled = true;

            button.setAttribute("aria-busy", "true");

            button.innerHTML = `
                <i class="fa-solid fa-spinner fa-spin"
                   aria-hidden="true"></i>
                <span>Cancelling...</span>
            `;

        }

    }


    /* =========================================
       CANCEL FORM EVENTS
    ========================================= */

    cancelForms.forEach(form => {

        form.addEventListener("submit", event => {

            if (submitting) {

                event.preventDefault();

                return;

            }

            // Allow confirmed submission

            if (approvedForm === form) {

                approvedForm = null;

                startCancellation(form);

                return;

            }

            event.preventDefault();

            // Fallback for unsupported browsers

            if (!cancelDialog ||
                typeof cancelDialog.showModal !== "function") {

                const confirmed = window.confirm(
                    "Are you sure you want to cancel this ride?"
                );

                if (confirmed) {

                    approvedForm = form;

                    form.requestSubmit();

                }

                return;

            }

            selectedForm = form;

            cancelTitle.textContent =
                "Cancel ride #RX" + form.dataset.rideId + "?";

            cancelDialog.showModal();

            keepRide.focus();

        });

    });


    /* =========================================
       KEEP RIDE
    ========================================= */

    if (keepRide) {

        keepRide.addEventListener("click", () => {

            selectedForm = null;

            cancelDialog.close();

        });

    }


    /* =========================================
       CONFIRM CANCELLATION
    ========================================= */

    if (confirmCancel) {

        confirmCancel.addEventListener("click", () => {

            if (!selectedForm || submitting) {

                return;

            }

            const form = selectedForm;

            selectedForm = null;

            approvedForm = form;

            cancelDialog.close();

            // Preserve POST request and CSRF token

            form.requestSubmit();

        });

    }


    /* =========================================
       DIALOG CLOSE EVENTS
    ========================================= */

    if (cancelDialog) {

        cancelDialog.addEventListener("close", () => {

            selectedForm = null;

        });

        cancelDialog.addEventListener("click", event => {

            if (event.target !== cancelDialog) {

                return;

            }

            const rect = cancelDialog.getBoundingClientRect();

            const outside =
                event.clientX < rect.left ||
                event.clientX > rect.right ||
                event.clientY < rect.top ||
                event.clientY > rect.bottom;

            if (outside) {

                cancelDialog.close();

            }

        });

    }


    /* =========================================
       RESTORE PAGE AFTER BROWSER BACK
    ========================================= */

    window.addEventListener("pageshow", () => {

        submitting = false;

        selectedForm = null;

        approvedForm = null;

        cancelForms.forEach(form => {

            const button = form.querySelector(
                'button[type="submit"]'
            );

            if (button) {

                button.disabled = false;

                button.removeAttribute("aria-busy");

                button.innerHTML = `
                    <i class="fa-solid fa-xmark"></i>
                    <span>Cancel ride</span>
                `;

            }

        });

        if (cancelDialog && cancelDialog.open) {

            cancelDialog.close();

        }

        filterRides();

    });


    /* =========================================
       INITIALIZE PAGE
    ========================================= */

    updateStatistics();

    filterRides();

});