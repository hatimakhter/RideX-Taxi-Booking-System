document.addEventListener("DOMContentLoaded", function () {

    const cards = Array.from(
        document.querySelectorAll(".tx-card")
    );

    const searchInput =
        document.getElementById("transactionSearch");

    const statusFilter =
        document.getElementById("statusFilter");

    const methodFilter =
        document.getElementById("methodFilter");

    const resetButton =
        document.getElementById("resetFilters");

    const clearButton =
        document.getElementById("clearTransactionFilters");

    const transactionCount =
        document.getElementById("transactionCount");

    const noMatchingTransactions =
        document.getElementById("noMatchingTransactions");

    const totalPaidElement =
        document.getElementById("totalPaid");

    const pendingAmountElement =
        document.getElementById("pendingAmount");

    const successfulPaymentsElement =
        document.getElementById("successfulPayments");


    /* =====================================
       FORMAT INDIAN CURRENCY
    ===================================== */

    function formatCurrency(amount) {

        return new Intl.NumberFormat("en-IN", {

            style: "currency",
            currency: "INR",
            minimumFractionDigits: 2,
            maximumFractionDigits: 2

        }).format(amount);

    }


    /* =====================================
       CALCULATE PAYMENT SUMMARY
    ===================================== */

    function calculateSummary() {

        let totalPaidPaise = 0;
        let pendingPaise = 0;
        let successfulPayments = 0;

        cards.forEach(function (card) {

            const amount = Number(card.dataset.amount);
            const status = card.dataset.status;

            if (!Number.isFinite(amount) || amount < 0) {
                return;
            }

            const paise = Math.round(amount * 100);

            if (status === "PAID") {

                totalPaidPaise += paise;
                successfulPayments++;

            } else if (status === "PENDING") {

                pendingPaise += paise;

            }

        });

        if (totalPaidElement) {

            totalPaidElement.textContent =
                formatCurrency(totalPaidPaise / 100);

        }

        if (pendingAmountElement) {

            pendingAmountElement.textContent =
                formatCurrency(pendingPaise / 100);

        }

        if (successfulPaymentsElement) {

            successfulPaymentsElement.textContent =
                successfulPayments;

        }

    }


    /* =====================================
       SEARCH AND FILTER
    ===================================== */

    function filterTransactions() {

        const searchText = searchInput
            ? searchInput.value.trim().toLowerCase()
            : "";

        const selectedStatus = statusFilter
            ? statusFilter.value
            : "ALL";

        const selectedMethod = methodFilter
            ? methodFilter.value
            : "ALL";

        let visibleCount = 0;

        cards.forEach(function (card) {

            const cardText =
                card.textContent.toLowerCase();

            const matchesSearch =
                cardText.includes(searchText);

            const matchesStatus =
                selectedStatus === "ALL" ||
                selectedStatus === card.dataset.status;

            const matchesMethod =
                selectedMethod === "ALL" ||
                selectedMethod === card.dataset.method;

            const visible =
                matchesSearch &&
                matchesStatus &&
                matchesMethod;

            card.hidden = !visible;

            if (visible) {
                visibleCount++;
            }

        });

        if (transactionCount) {

            transactionCount.textContent = visibleCount;

        }

        if (noMatchingTransactions) {

            noMatchingTransactions.hidden =
                visibleCount !== 0 || cards.length === 0;

        }

    }


    /* =====================================
       RESET FILTERS
    ===================================== */

    function resetFilters() {

        if (searchInput) {
            searchInput.value = "";
        }

        if (statusFilter) {
            statusFilter.value = "ALL";
        }

        if (methodFilter) {
            methodFilter.value = "ALL";
        }

        filterTransactions();

    }


    /* =====================================
       EVENT LISTENERS
    ===================================== */

    if (searchInput) {

        searchInput.addEventListener(
            "input",
            filterTransactions
        );

    }

    if (statusFilter) {

        statusFilter.addEventListener(
            "change",
            filterTransactions
        );

    }

    if (methodFilter) {

        methodFilter.addEventListener(
            "change",
            filterTransactions
        );

    }

    if (resetButton) {

        resetButton.addEventListener(
            "click",
            resetFilters
        );

    }

    if (clearButton) {

        clearButton.addEventListener(
            "click",
            resetFilters
        );

    }


    /* =====================================
       INITIALIZE PAGE
    ===================================== */

    calculateSummary();
    filterTransactions();

});