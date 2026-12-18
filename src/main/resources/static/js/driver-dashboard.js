
"use strict";

document.addEventListener("DOMContentLoaded", () => {

    initializeMobileMenu();
    initializeForms();

});


/* =========================================
   MOBILE SIDEBAR
========================================= */

function initializeMobileMenu() {

    const menuBtn = document.getElementById("menuBtn");
    const mobileMenu = document.getElementById("mobileMenu");
    const closeMenu = document.getElementById("closeMenu");

    if (!menuBtn || !mobileMenu || !closeMenu) {
        return;
    }

    function openSidebar() {

        if (mobileMenu.open) {
            return;
        }

        mobileMenu.showModal();

        document.body.classList.add("menu-open");

        menuBtn.setAttribute("aria-expanded", "true");

        closeMenu.focus();

    }

    function closeSidebar() {

        if (mobileMenu.open) {
            mobileMenu.close();
        }

    }

    menuBtn.addEventListener("click", openSidebar);

    closeMenu.addEventListener("click", closeSidebar);


    // Close when clicking outside the sidebar

    mobileMenu.addEventListener("click", (event) => {

        if (event.target !== mobileMenu) {
            return;
        }

        const rect = mobileMenu.getBoundingClientRect();

        const clickedOutside =
            event.clientX < rect.left ||
            event.clientX > rect.right ||
            event.clientY < rect.top ||
            event.clientY > rect.bottom;

        if (clickedOutside) {
            closeSidebar();
        }

    });


    // Close when selecting a navigation link

    mobileMenu.querySelectorAll("a").forEach((link) => {

        link.addEventListener("click", closeSidebar);

    });


    // Restore page scrolling and accessibility

    mobileMenu.addEventListener("close", () => {

        document.body.classList.remove("menu-open");

        menuBtn.setAttribute("aria-expanded", "false");

        if (menuBtn.getClientRects().length > 0) {
            menuBtn.focus();
        }

    });


    // Close mobile sidebar on desktop

    const desktopScreen = window.matchMedia(
        "(min-width: 1024px)"
    );

    desktopScreen.addEventListener("change", (event) => {

        if (event.matches) {
            closeSidebar();
        }

    });

}


/* =========================================
   PREVENT DUPLICATE FORM SUBMISSION
========================================= */

function initializeForms() {

    const forms = document.querySelectorAll(
        "form[data-submit-once]"
    );

    forms.forEach((form) => {

        const button = form.querySelector(
            "button[type='submit']"
        );

        if (!button) {
            return;
        }

        const originalContent = button.innerHTML;

        let submitting = false;

        form.addEventListener("submit", (event) => {

            if (submitting) {

                event.preventDefault();

                return;

            }

            submitting = true;

            button.disabled = true;

            button.setAttribute("aria-busy", "true");

            button.innerHTML = `
                <i class="fa-solid fa-spinner fa-spin"></i>
                Updating...
            `;

        });


        // Restore button when returning to the page

        window.addEventListener("pageshow", () => {

            submitting = false;

            button.disabled = false;

            button.removeAttribute("aria-busy");

            button.innerHTML = originalContent;

        });

    });

}
