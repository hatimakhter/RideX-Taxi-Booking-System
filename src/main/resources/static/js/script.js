document.addEventListener("DOMContentLoaded", () => {

    const menuBtn = document.getElementById("menuBtn");
    const mobileMenu = document.getElementById("mobileMenu");
    const closeMenuBtn = document.getElementById("closeMenu");

    const profileDropdown =
        document.querySelector(".profile-dropdown");

    // ================= MOBILE MENU =================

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


        // Outside click

        mobileMenu.addEventListener("click", (event) => {

            if (event.target !== mobileMenu) return;

            const rect = mobileMenu.getBoundingClientRect();

            const outside =
                event.clientX < rect.left ||
                event.clientX > rect.right ||
                event.clientY < rect.top ||
                event.clientY > rect.bottom;

            if (outside) {
                closeMenu();
            }
        });


        // Close menu after clicking a link

        mobileMenu.querySelectorAll("a").forEach(link => {

            link.addEventListener("click", closeMenu);

        });


        // Reset menu state after closing

        mobileMenu.addEventListener("close", () => {

            document.body.classList.remove("menu-open");

            menuBtn.setAttribute("aria-expanded", "false");

            if (window.innerWidth < 1024) {
                menuBtn.focus();
            }

        });


        // Close menu on desktop screen

        const desktopScreen =
            window.matchMedia("(min-width: 1024px)");

        desktopScreen.addEventListener("change", event => {

            if (event.matches) {
                closeMenu();
            }

        });

    }


    // ================= PROFILE DROPDOWN =================

    if (profileDropdown) {

        document.addEventListener("click", event => {

            if (!profileDropdown.contains(event.target)) {
                profileDropdown.removeAttribute("open");
            }

        });

        document.addEventListener("keydown", event => {

            if (event.key === "Escape" && profileDropdown.open) {

                profileDropdown.removeAttribute("open");

                profileDropdown.querySelector("summary")?.focus();

            }

        });

    }


    // ================= SMOOTH SCROLL =================

    document.querySelectorAll('a[href^="#"]').forEach(link => {

        link.addEventListener("click", event => {

            const targetId = link.getAttribute("href");

            if (!targetId || targetId === "#") return;

            const target = document.getElementById(
                targetId.substring(1)
            );

            if (!target) return;

            event.preventDefault();

            const reduceMotion = window.matchMedia(
                "(prefers-reduced-motion: reduce)"
            ).matches;

            target.scrollIntoView({
                behavior: reduceMotion ? "instant" : "smooth",
                block: "start"
            });

        });

    });

});