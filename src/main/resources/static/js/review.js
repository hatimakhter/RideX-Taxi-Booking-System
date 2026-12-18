document.addEventListener("DOMContentLoaded", function () {

    initializeReviewForm();
    initializeReviewFilters();

});


/* =====================================
   CUSTOMER REVIEW FORM
===================================== */

function initializeReviewForm() {

    const form = document.getElementById("reviewForm");

    if (!form) {
        return;
    }

    const stars = form.querySelectorAll(".star-rating label");
    const ratingInputs = form.querySelectorAll(".star-rating input");
    const ratingText = document.getElementById("ratingText");
    const comment = document.getElementById("comment");
    const charCount = document.getElementById("charCount");
    const submitButton = document.getElementById("submitReview");

    const ratingMessages = {
        0: "Select your rating",
        1: "Very Poor",
        2: "Poor",
        3: "Average",
        4: "Good",
        5: "Excellent"
    };

    let submitting = false;


    // Get Selected Rating

    function getSelectedRating() {

        const selected = form.querySelector(
            ".star-rating input:checked"
        );

        return selected ? Number(selected.value) : 0;

    }


    // Highlight Stars

    function highlightStars(rating) {

        stars.forEach(function (star) {

            const value = Number(star.dataset.rating);

            star.classList.toggle(
                "selected",
                value <= rating
            );

        });

        ratingText.textContent = ratingMessages[rating];

    }


    // Star Hover Effect

    stars.forEach(function (star) {

        star.addEventListener("mouseenter", function () {

            highlightStars(Number(star.dataset.rating));

        });

        star.addEventListener("mouseleave", function () {

            highlightStars(getSelectedRating());

        });

    });


    // Rating Selection

    ratingInputs.forEach(function (input) {

        input.addEventListener("change", function () {

            highlightStars(getSelectedRating());

            submitButton.disabled =
                submitting || getSelectedRating() === 0;

        });

    });


    // Character Counter

    function updateCharacterCount() {

        const length = comment.value.length;

        charCount.textContent = length;

        charCount.style.color =
            length >= 1000
                ? "#dc2626"
                : "#6b7280";

    }

    comment.addEventListener("input", updateCharacterCount);


    // Review Submission

    form.addEventListener("submit", function (event) {

        const rating = getSelectedRating();

        if (rating < 1 || rating > 5) {

            event.preventDefault();

            ratingText.textContent =
                "Please select a valid rating";

            return;

        }

        if (submitting) {

            event.preventDefault();
            return;

        }

        submitting = true;

        submitButton.disabled = true;

        submitButton.innerHTML =
            '<i class="fa-solid fa-spinner fa-spin"></i> Submitting...';

    });


    // Initialize Form

    function resetSubmitState() {

        submitting = false;

        highlightStars(getSelectedRating());

        updateCharacterCount();

        submitButton.disabled =
            getSelectedRating() === 0;

        submitButton.innerHTML =
            '<i class="fa-solid fa-paper-plane"></i> Submit Review';

    }

    resetSubmitState();


    // Browser Back Navigation

    window.addEventListener("pageshow", function (event) {

        if (event.persisted) {

            resetSubmitState();

        }

    });

}


/* =====================================
   DRIVER AND ADMIN REVIEW FILTERS
===================================== */

function initializeReviewFilters() {

    const searchInput = document.getElementById("reviewSearch");

    const ratingFilter = document.getElementById("ratingFilter");

    const resetButton = document.getElementById("resetReviewFilter");

    const reviewCount = document.getElementById("reviewCount");

    const noMatchingReviews =
        document.getElementById("noMatchingReviews");

    const reviews = document.querySelectorAll(".review-item");


    if (!searchInput || !ratingFilter) {
        return;
    }


    // Filter Reviews

    function filterReviews() {

        const searchText =
            searchInput.value.trim().toLowerCase();

        const selectedRating = ratingFilter.value;

        let visibleCount = 0;


        reviews.forEach(function (review) {

            const reviewText =
                review.textContent.toLowerCase();

            const rating = review.dataset.rating;

            const matchesSearch =
                reviewText.includes(searchText);

            const matchesRating =
                selectedRating === "ALL" ||
                selectedRating === rating;

            const visible =
                matchesSearch && matchesRating;

            review.hidden = !visible;

            if (visible) {
                visibleCount++;
            }

        });


        // Update Review Count

        if (reviewCount) {

            reviewCount.textContent = visibleCount;

        }


        // Empty Filter Result

        if (noMatchingReviews) {

            noMatchingReviews.hidden =
                visibleCount !== 0 || reviews.length === 0;

        }

    }


    // Search Event

    searchInput.addEventListener("input", filterReviews);


    // Rating Filter Event

    ratingFilter.addEventListener("change", filterReviews);


    // Reset Filters

    if (resetButton) {

        resetButton.addEventListener("click", function () {

            searchInput.value = "";

            ratingFilter.value = "ALL";

            filterReviews();

        });

    }

    filterReviews();

}