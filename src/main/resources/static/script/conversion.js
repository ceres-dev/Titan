const formConversion = document.getElementById("formConversion");
const sumitConversion = document.getElementById("sumitConversion");
const errorConversion = document.getElementById("errorConversion");


formConversion.addEventListener("submit", async (event) => {
    event.preventDefault();

    sumitConversion.disabled = true;
    errorConversion.textContent = ""
    try {
        const amount = formConversion.elements.amount.value;

        if (amount < 0) {
            errorConversion.textContent = "La cantidad debe ser mayor que 0"
            return;
        }

        const formData = Object.fromEntries(new FormData(formConversion));
        const csrfToken  = document.querySelector('meta[name="_csrf"]').content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content || 'X-CSRF-T'
        const response = await fetch("/api/conversion", {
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
        sumitConversion.disabled = false;
    }
});