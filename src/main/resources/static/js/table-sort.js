
document.addEventListener("DOMContentLoaded", () => {

    document.querySelectorAll("table.sortable-table").forEach(table => {
        new Tablesort(table);
    });

});