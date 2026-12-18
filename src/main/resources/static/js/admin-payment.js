document.addEventListener("DOMContentLoaded", function () {

    // =====================================
    // GET DOM ELEMENTS
    // =====================================

    const searchInput = document.getElementById("paymentSearch");

    const statusFilter = document.getElementById("statusFilter");

    const methodFilter = document.getElementById("methodFilter");

    const resetButton = document.getElementById("resetFilters");

    const paymentTable = document.getElementById("paymentTable");

    const recordCount = document.getElementById("paymentRecordCount");

    const noResults = document.getElementById("noPaymentResults");


    // =====================================
    // VALIDATE REQUIRED ELEMENTS
    // =====================================

    if (!searchInput ||
        !statusFilter ||
        !methodFilter ||
        !resetButton ||
        !recordCount ||
        !noResults) {

        return;
    }


    // =====================================
    // HANDLE EMPTY TRANSACTIONS
    // =====================================

    if (!paymentTable) {

        recordCount.textContent = "Showing 0 transactions";

        searchInput.disabled = true;

        statusFilter.disabled = true;

        methodFilter.disabled = true;

        resetButton.disabled = true;

        noResults.hidden = true;

        return;
    }


    // =====================================
    // GET TRANSACTION ROWS
    // =====================================

    const rows = Array.from(
        paymentTable.querySelectorAll("tbody tr")
    );

    const totalRecords = rows.length;


    // =====================================
    // NORMALIZE SEARCH TEXT
    // =====================================

    function normalizeText(value) {

        return String(value ?? "")
            .trim()
            .toLowerCase()
            .replace(/\s+/g, " ");
    }


    // =====================================
    // CACHE TRANSACTION DATA
    // =====================================

    const transactions = rows.map(function (row) {

        return {

            element: row,

            text: normalizeText(row.textContent),

            status: row.dataset.status || "UNKNOWN",

            method: row.dataset.method || "UNKNOWN"

        };

    });


    // =====================================
    // FILTER TRANSACTIONS
    // =====================================

    function filterPayments() {

        const searchValue =
            normalizeText(searchInput.value);

        const selectedStatus =
            statusFilter.value;

        const selectedMethod =
            methodFilter.value;

        let visibleCount = 0;


        transactions.forEach(function (transaction) {


            // Search Matching

            const matchesSearch =
                transaction.text.includes(searchValue);


            // Status Matching

            const matchesStatus =
                selectedStatus === "ALL" ||
                transaction.status === selectedStatus;


            // Payment Method Matching

            const matchesMethod =
                selectedMethod === "ALL" ||
                transaction.method === selectedMethod;


            // Combined Filter

            const isVisible =
                matchesSearch &&
                matchesStatus &&
                matchesMethod;


            // Show Or Hide Transaction

            transaction.element.hidden = !isVisible;


            // Count Visible Transactions

            if (isVisible) {

                visibleCount++;

            }

        });


        // =====================================
        // UPDATE RECORD COUNT
        // =====================================

        recordCount.textContent =
            `Showing ${visibleCount} of ${totalRecords} transactions`;


        // =====================================
        // HANDLE NO MATCHING RESULTS
        // =====================================

        noResults.hidden = visibleCount !== 0;


        // =====================================
        // UPDATE RESET BUTTON
        // =====================================

        const hasActiveFilters =
            searchInput.value !== "" ||
            selectedStatus !== "ALL" ||
            selectedMethod !== "ALL";

        resetButton.disabled = !hasActiveFilters;

    }


    // =====================================
    // RESET ALL FILTERS
    // =====================================

    function resetFilters() {

        searchInput.value = "";

        statusFilter.value = "ALL";

        methodFilter.value = "ALL";

        filterPayments();

        searchInput.focus();

    }


    // =====================================
    // SEARCH EVENT
    // =====================================

    searchInput.addEventListener(
        "input",
        filterPayments
    );


    // =====================================
    // STATUS FILTER EVENT
    // =====================================

    statusFilter.addEventListener(
        "change",
        filterPayments
    );


    // =====================================
    // METHOD FILTER EVENT
    // =====================================

    methodFilter.addEventListener(
        "change",
        filterPayments
    );


    // =====================================
    // RESET BUTTON EVENT
    // =====================================

    resetButton.addEventListener(
        "click",
        resetFilters
    );


    // =====================================
    // ESCAPE KEY TO RESET FILTERS
    // =====================================

    searchInput.addEventListener("keydown", function (event) {

        if (event.key === "Escape") {

            resetFilters();

        }

    });


    // =====================================
    // INITIALIZE PAYMENT FILTERS
    // =====================================

    filterPayments();

});