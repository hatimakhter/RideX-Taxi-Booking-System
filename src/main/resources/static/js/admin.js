const searchInput = document.getElementById("searchInput");

const statusFilter = document.getElementById("statusFilter");

const table = document.getElementById("adminTable");

function filterTable() {

    if (!table) {
        return;
    }

    const searchValue = searchInput
        ? searchInput.value.toLowerCase().trim()
        : "";

    const selectedStatus = statusFilter
        ? statusFilter.value
        : "";

    const rows = table.querySelectorAll("tbody tr");

    rows.forEach((row) => {

        const rowText = row.textContent.toLowerCase();

        const rowStatus = row.dataset.status || "";

        const matchesSearch =
            rowText.includes(searchValue);

        const matchesStatus =
            selectedStatus === "" ||
            rowStatus === selectedStatus;

        if (matchesSearch && matchesStatus) {

            row.style.display = "";

        } else {

            row.style.display = "none";
        }
    });
}

if (searchInput) {

    searchInput.addEventListener("input", filterTable);
}

if (statusFilter) {

    statusFilter.addEventListener("change", filterTable);
}