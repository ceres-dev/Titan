const formCommand = document.getElementById("formCommand");
const sumitCommand = document.getElementById("sumitCommand");

formCommand.addEventListener("submit", async (event) => {
    event.preventDefault();

    sumitCommand.disabled = true;
    try {
        const formData = Object.fromEntries(new FormData(formCommand));
        const csrfToken  = document.querySelector('meta[name="_csrf"]').content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content || 'X-CSRF-T'
        const response = await fetch(`/api/command`,{
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    [csrfHeader]: csrfToken
                },
                body: JSON.stringify(formData),
                credentials: "same-origin"
            }
        );
        formCommand.elements.command.value = "";
    } catch (error) {
        console.log(error);
    }finally {
        sumitCommand.disabled = false;
    }
});