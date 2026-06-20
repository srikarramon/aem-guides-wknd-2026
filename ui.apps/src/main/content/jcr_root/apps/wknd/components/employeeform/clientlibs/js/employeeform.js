(function() {
    "use strict";

    function submitForm(event, form) {
        event.preventDefault();

        var container = form.closest('.cmp-employeeform');
        var successMessage = container.querySelector('.cmp-employeeform__success-message');
        var errorMessage = container.querySelector('.cmp-employeeform__error-message');
        var submitButton = form.querySelector('.cmp-employeeform__submit');

        successMessage.style.display = 'none';
        errorMessage.style.display = 'none';
        submitButton.disabled = true;

        var formData = new FormData(form);
        var url = form.getAttribute('action');

        fetch(url, {
            method: 'POST',
            body: new URLSearchParams(formData)
        })
        .then(function(response) {
            if (!response.ok) {
                return response.json().then(function(errData) {
                    throw new Error(errData.error || "Network response was not ok");
                }).catch(function(e) {
                    if (e.message === "Network response was not ok" || !e.message) {
                        throw new Error("Network response was not ok");
                    }
                    throw e; // rethrow the actual error from errData
                });
            }
            return response.json();
        })
        .then(function(data) {
            if (data && data.success) {
                form.style.display = 'none';
                successMessage.style.display = 'block';
                form.reset();
            } else {
                throw new Error("Form submission failed");
            }
        })
        .catch(function(error) {
            console.error("Error submitting employee form:", error);
            errorMessage.textContent = error.message || "An error occurred while saving. Please try again.";
            errorMessage.style.display = 'block';
        })
        .finally(function() {
            submitButton.disabled = false;
        });
    }

    var init = function() {
        var forms = document.querySelectorAll(".cmp-employeeform__form");
        forms.forEach(function(form) {
            form.addEventListener("submit", function(event) {
                submitForm(event, form);
            });
        });
    };

    if (document.readyState !== "loading") {
        init();
    } else {
        document.addEventListener("DOMContentLoaded", init);
    }
})();
