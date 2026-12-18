
"use strict";

document.addEventListener("DOMContentLoaded", () => {

    initializeDriverReviews();

});


/* ========================================
   DRIVER REVIEW MANAGEMENT
======================================== */

function initializeDriverReviews() {

    const feedbackList =
        document.getElementById("feedbackList");

    const searchInput =
        document.getElementById("reviewSearch");

    const ratingFilter =
        document.getElementById("ratingFilter");

    const reviewSort =
        document.getElementById("reviewSort");

    const resetButton =
        document.getElementById("resetReviewFilter");

    const clearButton =
        document.getElementById("clearReviewFilters");

    const reviewCount =
        document.getElementById("reviewCount");

    const noMatchingReviews =
        document.getElementById("noMatchingReviews");


    // Stop if reviews are not available

    if (!feedbackList ||
        !searchInput ||
        !ratingFilter ||
        !reviewSort) {

        return;

    }


    const reviewCards = Array.from(
        feedbackList.querySelectorAll(".review-item")
    );


    /* ========================================
       NORMALIZE SEARCH TEXT
    ======================================== */

    function normalizeText(value) {

        return String(value || "")
            .trim()
            .toLowerCase()
            .replace(/\s+/g, " ");

    }


    /* ========================================
       GET REVIEW DATE
    ======================================== */

    function getReviewDate(card) {

        const timestamp = Date.parse(
            card.dataset.date || ""
        );

        return Number.isFinite(timestamp)
            ? timestamp
            : 0;

    }


    /* ========================================
       GET REVIEW RATING
    ======================================== */

    function getReviewRating(card) {

        const rating = Number(card.dataset.rating);

        return Number.isFinite(rating)
            ? rating
            : 0;

    }


    /* ========================================
       SORT REVIEWS
    ======================================== */

    function sortReviews() {

        const selectedSort = reviewSort.value;

        const sortedCards = [...reviewCards];

        sortedCards.sort((first, second) => {

            const firstRating =
                getReviewRating(first);

            const secondRating =
                getReviewRating(second);

            const firstDate =
                getReviewDate(first);

            const secondDate =
                getReviewDate(second);


            switch (selectedSort) {

                case "OLDEST":

                    return firstDate - secondDate;


                case "HIGHEST":

                    return (
                        secondRating - firstRating ||
                        secondDate - firstDate
                    );


                case "LOWEST":

                    return (
                        firstRating - secondRating ||
                        secondDate - firstDate
                    );


                case "NEWEST":

                default:

                    return secondDate - firstDate;

            }

        });


        const fragment =
            document.createDocumentFragment();

        sortedCards.forEach((card) => {

            fragment.appendChild(card);

        });

        feedbackList.appendChild(fragment);

    }


    /* ========================================
       SEARCH AND RATING FILTER
    ======================================== */

    function filterReviews() {

        const searchValue =
            normalizeText(searchInput.value);

        const selectedRating =
            ratingFilter.value;

        let visibleCount = 0;


        reviewCards.forEach((card) => {

            const reviewText =
                normalizeText(card.textContent);

            const rating =
                card.dataset.rating;


            const matchesSearch =
                reviewText.includes(searchValue);


            const matchesRating =
                selectedRating === "ALL" ||
                selectedRating === rating;


            const visible =
                matchesSearch && matchesRating;


            card.hidden = !visible;


            if (visible) {

                visibleCount++;

            }

        });


        // Update Review Count

        if (reviewCount) {

            reviewCount.textContent =
                `Showing ${visibleCount} of ${reviewCards.length} reviews`;

        }


        // Show Empty Filter Result

        if (noMatchingReviews) {

            noMatchingReviews.hidden =
                visibleCount !== 0;

        }

    }


    /* ========================================
       RESET FILTERS
    ======================================== */

    function resetFilters() {

        searchInput.value = "";

        ratingFilter.value = "ALL";

        reviewSort.value = "NEWEST";

        sortReviews();

        filterReviews();

    }


    /* ========================================
       EVENT LISTENERS
    ======================================== */

    searchInput.addEventListener(
        "input",
        filterReviews
    );


    ratingFilter.addEventListener(
        "change",
        filterReviews
    );


    reviewSort.addEventListener("change", () => {

        sortReviews();

        filterReviews();

    });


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


    // Initialize Reviews

    sortReviews();

    filterReviews();

}
