"use strict";

document.addEventListener("DOMContentLoaded", () => {

    initializeMobileMenu();

    initializeRecordManagement();

    initializeRatingDistribution();

    initializeAccountActions();

});


/* ========================================
   MOBILE SIDEBAR
======================================== */

function initializeMobileMenu() {

    const menu = document.getElementById("mobileMenu");

    const openButton = document.getElementById("menuBtn");

    const closeButton = document.getElementById("closeMenu");

    if (!menu || !openButton || !closeButton) {
        return;
    }

    openButton.addEventListener("click", () => {

        if (!menu.open) {

            menu.showModal();

            document.body.classList.add("menu-open");

            openButton.setAttribute("aria-expanded", "true");

        }

    });

    closeButton.addEventListener("click", () => {

        menu.close();

    });

    menu.addEventListener("close", () => {

        document.body.classList.remove("menu-open");

        openButton.setAttribute("aria-expanded", "false");

        if (openButton.offsetWidth) {

            openButton.focus();

        }

    });

    menu.addEventListener("click", event => {

        const rect = menu.getBoundingClientRect();

        const outside =
            event.clientX < rect.left ||
            event.clientX > rect.right ||
            event.clientY < rect.top ||
            event.clientY > rect.bottom;

        if (event.target === menu && outside) {

            menu.close();

        }

    });

    window.matchMedia("(min-width: 1024px)")
        .addEventListener("change", event => {

            if (event.matches && menu.open) {

                menu.close();

            }

        });

}


/* ========================================
   SEARCH, FILTER AND PAGINATION
======================================== */

function initializeRecordManagement() {

    const sections = document.querySelectorAll("[data-records]");

    sections.forEach(section => {

        const rows = Array.from(
            section.querySelectorAll("tbody tr")
        );

        const search = section.querySelector("[data-search]");

        const filters = Array.from(
            section.querySelectorAll("[data-filter]")
        );

        const reset = section.querySelector("[data-reset]");

        const previous = section.querySelector("[data-prev]");

        const next = section.querySelector("[data-next]");

        const count = section.querySelector("[data-count]");

        const pageLabel = section.querySelector("[data-page]");

        const empty = section.querySelector("[data-empty]");

        const table = section.querySelector(".table-wrap");

        if (!search || !reset || !previous || !next ||
            !count || !pageLabel || !empty || !table) {

            return;

        }

        let currentPage = 1;

        const pageSize = 10;


        /* Normalize Text */

        function normalize(value) {

            return String(value || "")
                .toLowerCase()
                .replace(/\s+/g, " ")
                .trim();

        }


        /* Cache Search Text */

        const rowTexts = new Map(

            rows.map(row => [

                row,

                normalize(row.textContent)

            ])

        );


        /* Render Records */

        function renderRecords() {

            const searchValue = normalize(search.value);

            const matchingRows = rows.filter(row => {

                const matchesSearch =
                    rowTexts.get(row).includes(searchValue);

                const matchesFilters = filters.every(filter => {

                    const filterType = filter.dataset.filter;

                    const selectedValue = filter.value;

                    return !selectedValue ||
                        row.dataset[filterType] === selectedValue;

                });

                return matchesSearch && matchesFilters;

            });


            /* Pagination */

            const totalPages = Math.max(

                1,

                Math.ceil(matchingRows.length / pageSize)

            );

            currentPage = Math.min(

                Math.max(currentPage, 1),

                totalPages

            );

            const start = (currentPage - 1) * pageSize;

            const end = start + pageSize;

            const visibleRows = new Set(

                matchingRows.slice(start, end)

            );


            /* Update Table */

            rows.forEach(row => {

                row.hidden = !visibleRows.has(row);

            });


            /* Update Record Count */

            count.textContent =
                `${matchingRows.length} of ${rows.length} records`;

            pageLabel.textContent =
                `Page ${currentPage} of ${totalPages}`;


            /* Empty State */

            empty.hidden = matchingRows.length > 0;

            empty.textContent = rows.length
                ? "No matching records found."
                : "No records available yet.";

            table.hidden = matchingRows.length === 0;


            /* Pagination Buttons */

            previous.disabled = currentPage <= 1;

            next.disabled = currentPage >= totalPages;

        }


        /* Reset Page */

        function refreshRecords() {

            currentPage = 1;

            renderRecords();

        }


        /* Search Event */

        search.addEventListener("input", refreshRecords);


        /* Filter Events */

        filters.forEach(filter => {

            filter.addEventListener("change", refreshRecords);

        });


        /* Reset Filters */

        reset.addEventListener("click", () => {

            search.value = "";

            filters.forEach(filter => {

                filter.value = "";

            });

            refreshRecords();

        });


        /* Previous Page */

        previous.addEventListener("click", () => {

            currentPage--;

            renderRecords();

        });


        /* Next Page */

        next.addEventListener("click", () => {

            currentPage++;

            renderRecords();

        });


        /* Initial Render */

        renderRecords();

    });

}


/* ========================================
   REVIEW RATING DISTRIBUTION
======================================== */

function initializeRatingDistribution() {

    const container = document.querySelector("[data-rating-bars]");

    if (!container) {

        return;

    }

    const reviews = Array.from(

        document.querySelectorAll("tbody tr[data-rating]")

    );

    const totalReviews = reviews.length;

    container.replaceChildren();

    for (let star = 5; star >= 1; star--) {

        const count = reviews.filter(review => {

            return Number(review.dataset.rating) === star;

        }).length;


        /* Rating Row */

        const row = document.createElement("div");

        row.className = "bar-row";


        /* Rating Label */

        const label = document.createElement("span");

        label.textContent = `${star} Stars`;


        /* Progress Bar */

        const progress = document.createElement("progress");

        progress.max = totalReviews || 1;

        progress.value = count;

        progress.setAttribute(

            "aria-label",

            `${star} star reviews`

        );


        /* Rating Count */

        const value = document.createElement("strong");

        value.textContent = String(count);


        /* Append Elements */

        row.append(label, progress, value);

        container.appendChild(row);

    }

}


/* ========================================
   ENABLE AND DISABLE ACCOUNTS
======================================== */

function initializeAccountActions() {

    const forms = Array.from(

        document.querySelectorAll("[data-account-action]")

    );

    let submitting = false;

    forms.forEach(form => {

        form.addEventListener("submit", event => {

            if (submitting) {

                event.preventDefault();

                return;

            }

            const enabledInput = form.querySelector(

                'input[name="enabled"]'

            );

            if (!enabledInput) {

                event.preventDefault();

                return;

            }

            const enable = enabledInput.value === "true";

            const action = enable ? "Enable" : "Disable";

            const confirmed = window.confirm(

                `${action} this account?`

            );

            if (!confirmed) {

                event.preventDefault();

                return;

            }

            submitting = true;

            forms.forEach(accountForm => {

                const button = accountForm.querySelector(

                    'button[type="submit"]'

                );

                if (button) {

                    button.disabled = true;

                }

            });

        });

    });


    /* Restore Buttons On Browser Back */

    window.addEventListener("pageshow", () => {

        submitting = false;

        forms.forEach(form => {

            const button = form.querySelector(

                'button[type="submit"]'

            );

            if (button) {

                button.disabled = false;

            }

        });

    });

}