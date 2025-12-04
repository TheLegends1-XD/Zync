document.addEventListener('DOMContentLoaded', function () {
    const registroForm = document.getElementById('registro-form');
    if (!registroForm) return;

    const passwordInput = registroForm.querySelector('input[name="password"]');
    const confirmPasswordInput = registroForm.querySelector('input[name="confirmPassword"]');
    const emailInput = registroForm.querySelector('input[name="email"]');
    const usernameInput = registroForm.querySelector('input[name="username"]');
    const errorContainer = document.getElementById('error-container');

    const reqLength = document.getElementById('req-length');
    const reqUppercase = document.getElementById('req-uppercase');
    const reqLowercase = document.getElementById('req-lowercase');
    const reqNumber = document.getElementById('req-number');
    const reqSpecial = document.getElementById('req-special');

    // --- Funciones de validación ---
    function isValidEmail(email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(email);
    }

    function validatePasswordRequirements(password) {
        let isValid = true;

        // Mínimo 8 caracteres
        if (password.length >= 8) {
            reqLength.classList.remove('text-danger');
            reqLength.classList.add('text-success');
            reqLength.querySelector('i').className = 'bi bi-check-circle me-1';
        } else {
            reqLength.classList.remove('text-success');
            reqLength.classList.add('text-danger');
            reqLength.querySelector('i').className = 'bi bi-x-circle me-1';
            isValid = false;
        }

        // Al menos una letra mayúscula
        if (/[A-Z]/.test(password)) {
            reqUppercase.classList.remove('text-danger');
            reqUppercase.classList.add('text-success');
            reqUppercase.querySelector('i').className = 'bi bi-check-circle me-1';
        } else {
            reqUppercase.classList.remove('text-success');
            reqUppercase.classList.add('text-danger');
            reqUppercase.querySelector('i').className = 'bi bi-x-circle me-1';
            isValid = false;
        }

        // Al menos una letra minúscula
        if (/[a-z]/.test(password)) {
            reqLowercase.classList.remove('text-danger');
            reqLowercase.classList.add('text-success');
            reqLowercase.querySelector('i').className = 'bi bi-check-circle me-1';
        } else {
            reqLowercase.classList.remove('text-success');
            reqLowercase.classList.add('text-danger');
            reqLowercase.querySelector('i').className = 'bi bi-x-circle me-1';
            isValid = false;
        }

        // Al menos un número
        if (/[0-9]/.test(password)) {
            reqNumber.classList.remove('text-danger');
            reqNumber.classList.add('text-success');
            reqNumber.querySelector('i').className = 'bi bi-check-circle me-1';
        } else {
            reqNumber.classList.remove('text-success');
            reqNumber.classList.add('text-danger');
            reqNumber.querySelector('i').className = 'bi bi-x-circle me-1';
            isValid = false;
        }

        // Al menos un carácter especial
        if (/[!@#$%^&*]/.test(password)) {
            reqSpecial.classList.remove('text-danger');
            reqSpecial.classList.add('text-success');
            reqSpecial.querySelector('i').className = 'bi bi-check-circle me-1';
        } else {
            reqSpecial.classList.remove('text-success');
            reqSpecial.classList.add('text-danger');
            reqSpecial.querySelector('i').className = 'bi bi-x-circle me-1';
            isValid = false;
        }

        return isValid;
    }

    function validateForm() {
        let formIsValid = true;

        // Validar Username
        if (usernameInput.value.trim() === '') {
            showError('username', 'El nombre de usuario es obligatorio.');
            formIsValid = false;
        } else {
            clearError('username');
        }

        // Validar Email
        if (emailInput.value.trim() === '') {
            showError('email', 'El email es obligatorio.');
            formIsValid = false;
        } else if (!isValidEmail(emailInput.value.trim())) {
            showError('email', 'Por favor, introduce un email válido.');
            formIsValid = false;
        } else {
            clearError('email');
        }

        // Validar Contraseña
        if (passwordInput.value.trim() === '') {
            showError('password', 'La contraseña es obligatoria.');
            formIsValid = false;
        } else if (!validatePasswordRequirements(passwordInput.value)) {
            showError('password', 'La contraseña no cumple con todos los requisitos.');
            formIsValid = false;
        } else {
            clearError('password');
        }

        // Validar Confirmar Contraseña
        if (confirmPasswordInput.value.trim() === '') {
            showError('confirmPassword', 'Confirma tu contraseña.');
            formIsValid = false;
        } else if (passwordInput.value !== confirmPasswordInput.value) {
            showError('confirmPassword', 'Las contraseñas no coinciden.');
            formIsValid = false;
        } else {
            clearError('confirmPassword');
        }

        return formIsValid;
    }

    // --- Event Listeners ---
    if (usernameInput) {
        usernameInput.addEventListener('input', function() {
            clearError('username');
        });
    }
    if (emailInput) {
        emailInput.addEventListener('input', function() {
            clearError('email');
        });
    }
    if (passwordInput) {
        passwordInput.addEventListener('input', function() {
            validatePasswordRequirements(this.value);
            clearError('password');
            if (confirmPasswordInput.value !== '') {
                validateForm(); // Revalidar confirmación si ya se ha escrito
            }
        });
    }
    if (confirmPasswordInput) {
        confirmPasswordInput.addEventListener('input', function() {
            clearError('confirmPassword');
        });
    }

    registroForm.addEventListener('submit', async function (event) {
        event.preventDefault(); // Evitar el envío tradicional del formulario

        clearErrors(); // Limpiar errores previos

        if (!validateForm()) {
            errorContainer.innerHTML = 'Por favor, corrige los errores en el formulario.';
            errorContainer.style.display = 'block';
            return; // Detener el envío si la validación del frontend falla
        }

        const username = usernameInput.value;
        const email = emailInput.value;
        const password = passwordInput.value;

        const userData = {
            username: username,
            email: email,
            password: password
        };

        try {
            const response = await fetch('/api/registro', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(userData),
            });

            let result;
            try {
                result = await response.json();
            } catch (jsonError) {
                const textResponse = await response.text();
                console.error("Error al parsear JSON:", jsonError);
                console.error("Respuesta del servidor (texto):", textResponse);
                errorContainer.innerHTML = `Error inesperado del servidor. Código: ${response.status}. Mensaje: ${textResponse.substring(0, 200)}...`;
                errorContainer.style.display = 'block';
                return;
            }

            if (response.ok) {
                // Registro exitoso, redirigir a la página principal (home)
                window.location.href = result.redirect || '/home';
            } else {
                // Si hay un error (4xx, 5xx), procesamos los errores de validación
                let errorMessage = 'Error en el registro.';
                if (result.errors) {
                    // Mostrar errores específicos de cada campo
                    Object.keys(result.errors).forEach(field => {
                        showError(field, result.errors[field]);
                    });
                    errorMessage = Object.values(result.errors).join('<br>'); // Mensaje general para el contenedor principal
                } else if (result.message) {
                    errorMessage = result.message;
                }
                errorContainer.innerHTML = errorMessage;
                errorContainer.style.display = 'block';
            }
        } catch (networkError) {
            console.error("Error de red:", networkError);
            errorContainer.innerHTML = 'No se pudo conectar con el servidor. Por favor, inténtalo de nuevo más tarde.';
            errorContainer.style.display = 'block';
        }
    });

    function showError(field, message) {
        const fieldInput = registroForm.querySelector(`input[name="${field}"]`);
        let errorDiv = registroForm.querySelector(`#error-${field}`);

        if (!errorDiv) {
            errorDiv = document.createElement('div');
            errorDiv.id = `error-${field}`;
            errorDiv.className = 'text-danger small mt-1';
            if (fieldInput) {
                fieldInput.parentNode.insertBefore(errorDiv, fieldInput.nextSibling);
            } else {
                errorContainer.appendChild(errorDiv);
            }
        }

        if (fieldInput) {
            fieldInput.classList.add('is-invalid');
        }
        errorDiv.innerHTML = message;
        errorDiv.style.display = 'block';
    }

    function clearError(field) {
        const fieldInput = registroForm.querySelector(`input[name="${field}"]`);
        const errorDiv = registroForm.querySelector(`#error-${field}`);

        if (fieldInput) {
            fieldInput.classList.remove('is-invalid');
        }
        if (errorDiv) {
            errorDiv.innerHTML = '';
            errorDiv.style.display = 'none';
        }
    }

    function clearErrors() {
        const allErrorDivs = registroForm.querySelectorAll('.text-danger.small');
        allErrorDivs.forEach(div => {
            div.innerHTML = '';
            div.style.display = 'none';
        });

        const allInputs = registroForm.querySelectorAll('input');
        allInputs.forEach(input => input.classList.remove('is-invalid'));

        errorContainer.innerHTML = '';
        errorContainer.style.display = 'none';
    }
});
