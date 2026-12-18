document.addEventListener("DOMContentLoaded", function () {

    /* =====================================
       SHOW / HIDE PASSWORD
    ===================================== */

    const passwordToggles = document.querySelectorAll(
        "[data-password-toggle]"
    );

    passwordToggles.forEach(function (toggle) {

        const passwordId = toggle.dataset.passwordToggle;

        const passwordInput = document.getElementById(passwordId);

        const icon = toggle.querySelector("i");

        if (!passwordInput) {
            return;
        }

        toggle.addEventListener("click", function () {

            const isHidden = passwordInput.type === "password";

            passwordInput.type = isHidden ? "text" : "password";

            if (icon) {

                icon.classList.toggle("fa-eye", !isHidden);

                icon.classList.toggle("fa-eye-slash", isHidden);

            }

            toggle.setAttribute(
                "aria-label",
                isHidden ? "Hide password" : "Show password"
            );

            toggle.setAttribute(
                "aria-pressed",
                String(isHidden)
            );

        });

    });


    /* =====================================
       PHONE NUMBER VALIDATION
    ===================================== */

    const phone = document.getElementById("phone");

    if (phone) {

        phone.addEventListener("input", function () {

            this.value = this.value
                .replace(/[^0-9]/g, "")
                .slice(0, 10);

        });

    }


    /* =====================================
       REGISTER PASSWORD VALIDATION
    ===================================== */

    const registerForm = document.getElementById("registerForm");

    const password = document.getElementById("password");

    const strengthContainer = document.getElementById(
        "passwordStrength"
    );

    const strengthText = document.getElementById(
        "strengthText"
    );

    if (registerForm && password) {

        function validatePassword() {

            const byteLength = new TextEncoder()
                .encode(password.value).length;

            if (byteLength > 72) {

                password.setCustomValidity(
                    "Password cannot exceed 72 UTF-8 bytes."
                );

            } else {

                password.setCustomValidity("");

            }

        }


        /* =====================================
           PASSWORD STRENGTH INDICATOR
        ===================================== */

        function updatePasswordStrength() {

            if (!strengthContainer || !strengthText) {
                return;
            }

            const value = password.value;

            const bars = strengthContainer.querySelectorAll(
                ".strength-bars span"
            );

            if (value.length === 0) {

                strengthContainer.hidden = true;

                bars.forEach(function (bar) {
                    bar.classList.remove("active");
                });

                return;
            }

            strengthContainer.hidden = false;

            let score = 0;

            if (value.length >= 8) score++;

            if (value.length >= 12) score++;

            if (/[a-z]/.test(value) &&
                /[A-Z]/.test(value)) score++;

            if (/[0-9]/.test(value) &&
                /[^A-Za-z0-9]/.test(value)) score++;

            if (value.length < 8) {
                score = 1;
            }

            score = Math.max(1, score);

            let level;
            let message;

            if (score <= 1) {

                level = "weak";
                message = "Weak password";

            } else if (score <= 3) {

                level = "medium";
                message = "Moderate password";

            } else {

                level = "strong";
                message = "Strong password";

            }

            strengthContainer.dataset.level = level;

            strengthText.textContent = message;

            bars.forEach(function (bar, index) {

                bar.classList.toggle(
                    "active",
                    index < score
                );

            });

        }

        password.addEventListener("input", function () {

            validatePassword();

            updatePasswordStrength();

        });

        validatePassword();

        updatePasswordStrength();

        registerForm.addEventListener("submit", function (event) {

            validatePassword();

            if (!registerForm.checkValidity()) {

                event.preventDefault();

                registerForm.reportValidity();

            }

        });

    }


    /* =====================================
       PREVENT MULTIPLE FORM SUBMISSIONS
    ===================================== */

    const authForms = document.querySelectorAll(
        "[data-auth-form]"
    );

    authForms.forEach(function (form) {

        const submitButton = form.querySelector(
            'button[type="submit"]'
        );

        if (!submitButton) {
            return;
        }

        const originalContent = submitButton.innerHTML;

        let submitting = false;

        form.addEventListener("submit", function (event) {

            if (event.defaultPrevented) {
                return;
            }

            if (submitting) {

                event.preventDefault();

                return;

            }

            if (!form.checkValidity()) {

                event.preventDefault();

                form.reportValidity();

                return;

            }

            submitting = true;

            submitButton.disabled = true;

            submitButton.setAttribute("aria-busy", "true");

            const spinner = document.createElement("i");

            spinner.className = "fa-solid fa-spinner fa-spin";

            spinner.setAttribute("aria-hidden", "true");

            const loadingText = document.createElement("span");

            loadingText.textContent =
                submitButton.dataset.loadingText || "Please wait...";

            submitButton.replaceChildren(
                spinner,
                loadingText
            );

        });


        /* Restore Button On Browser Back */

        window.addEventListener("pageshow", function () {

            submitting = false;

            submitButton.disabled = false;

            submitButton.removeAttribute("aria-busy");

            submitButton.innerHTML = originalContent;

        });

    });

});