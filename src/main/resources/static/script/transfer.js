const formTransfer = document.getElementById("formTransfer");
const sumitTransfer = document.getElementById("sumitTransfer");
const errorTransfer = document.getElementById("errorTransfer");


formTransfer.addEventListener("submit", async (event) => {
    event.preventDefault();

    sumitTransfer.disabled = true;
    errorTransfer.textContent = ""
    try {// TODO: Eliminar duplicado
        const amount = formTransfer.elements.amount.value;

        if (amount < 0) {
            errorTransfer.textContent = "La cantidad debe ser mayor que 0"
            return;
        }
        const formData = Object.fromEntries(new FormData(formTransfer));
        const csrfToken  = document.querySelector('meta[name="_csrf"]').content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content || 'X-CSRF-T'
        const response = await fetch("/api/transfer", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [csrfHeader]: csrfToken
            },
            body: JSON.stringify(formData),
            credentials: "same-origin"
        });
    } catch (error) {
        console.log(error);
    }finally {
        sumitTransfer.disabled = false;
    }
});