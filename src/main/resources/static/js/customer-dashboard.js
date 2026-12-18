document.addEventListener("DOMContentLoaded", function () {

    const menuBtn = document.getElementById("menuBtn");
    const mobileMenu = document.getElementById("mobileMenu");
    const closeMenuBtn = document.getElementById("closeMenu");

    const profileDropdown =
        document.querySelector(".profile-dropdown");


    // Mobile navigation

    if (menuBtn && mobileMenu && closeMenuBtn) {

        function openMenu() {

            if (mobileMenu.open) return;

            mobileMenu.showModal();

            document.body.classList.add("menu-open");

            menuBtn.setAttribute("aria-expanded", "true");

            closeMenuBtn.focus();
        }

        function closeMenu() {

            if (mobileMenu.open) {
                mobileMenu.close();
            }
        }

        menuBtn.addEventListener("click", openMenu);

        closeMenuBtn.addEventListener("click", closeMenu);


        // Close when clicking outside

        mobileMenu.addEventListener("click", function (event) {

            if (event.target !== mobileMenu) return;

            const rect = mobileMenu.getBoundingClientRect();

            if (event.clientX < rect.left ||
                event.clientX > rect.right ||
                event.clientY < rect.top ||
                event.clientY > rect.bottom) {

                closeMenu();
            }
        });


        // Close after navigation

        mobileMenu.querySelectorAll("a").forEach(function (link) {

            link.addEventListener("click", closeMenu);

        });


        // Reset accessibility and scroll state

        mobileMenu.addEventListener("close", function () {

            document.body.classList.remove("menu-open");

            menuBtn.setAttribute("aria-expanded", "false");

            if (window.innerWidth < 1024) {
                menuBtn.focus();
            }
        });


        // Close mobile menu on desktop

        const desktopScreen =
            window.matchMedia("(min-width: 1024px)");

        desktopScreen.addEventListener("change", function (event) {

            if (event.matches) {
                closeMenu();
            }

        });
    }


    // Profile dropdown

    if (profileDropdown) {

        document.addEventListener("click", function (event) {

            if (!profileDropdown.contains(event.target)) {
                profileDropdown.removeAttribute("open");
            }

        });

        document.addEventListener("keydown", function (event) {

            if (event.key === "Escape" && profileDropdown.open) {

                profileDropdown.removeAttribute("open");

                profileDropdown.querySelector("summary")?.focus();

            }

        });
    }

});