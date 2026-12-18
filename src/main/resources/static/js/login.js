"use strict";

document.addEventListener("DOMContentLoaded", function () {

    const loginForm =
        document.getElementById("loginForm");

    const loginButton =
        document.getElementById("loginButton");


    // Validate Required Elements

    if (!loginForm || !loginButton) {

        return;
    }


    let isSubmitting = false;


    // ==================================
    // LOGIN FORM SUBMISSION
    // ==================================

    loginForm.addEventListener("submit", function (event) {

        // Prevent Duplicate Submission

        if (isSubmitting) {

            event.preventDefault();

            return;
        }


        // Validate Form

        if (!loginForm.checkValidity()) {

            event.preventDefault();

            loginForm.reportValidity();

            return;
        }


        // Set Loading State

        isSubmitting = true;

        loginButton.disabled = true;

        loginButton.setAttribute(
            "aria-busy",
            "true"
        );

        loginButton.innerHTML = `

            <i class="fa-solid fa-spinner fa-spin"
               aria-hidden="true"></i>

            Logging in...

        `;

    });


    // ==================================
    // RESET BUTTON STATE
    // ==================================

    window.addEventListener("pageshow", function () {

        isSubmitting = false;

        loginButton.disabled = false;

        loginButton.setAttribute(
            "aria-busy",
            "false"
        );

        loginButton.textContent = "Login";

    });

});