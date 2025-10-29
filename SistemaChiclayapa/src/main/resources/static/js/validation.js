/**
 * Validación en tiempo real para formularios de registro
 * Sistema Chicla Yapa
 */

document.addEventListener('DOMContentLoaded', function() {
    // ============================================
    // VALIDACIÓN DE EMAIL ÚNICO
    // ============================================
    const emailInputs = document.querySelectorAll('#regEmail, #restaurantEmail, #deliveryEmail');
    
    emailInputs.forEach(emailInput => {
        if (emailInput) {
            let emailTimeout;
            let lastEmail = ''; // Para evitar validaciones duplicadas
            
            emailInput.addEventListener('input', function() {
                clearTimeout(emailTimeout);
                const email = this.value.trim();
                
                // Si el email no ha cambiado, no hacer nada
                if (email === lastEmail) {
                    return;
                }
                lastEmail = email;
                
                // Buscar o crear el div de feedback (solo uno)
                let feedbackDiv = this.parentElement.querySelector('.invalid-feedback, .valid-feedback, .text-info');
                if (!feedbackDiv) {
                    feedbackDiv = createFeedbackDiv(this);
                }
                
                // Validar formato básico primero
                if (!isValidEmailFormat(email)) {
                    if (email.length > 0) {
                        showError(this, feedbackDiv, 'Formato de email inválido');
                    } else {
                        clearError(this, feedbackDiv);
                    }
                    return;
                }
                
                // Validar que sea único (con delay para no saturar el servidor)
                emailTimeout = setTimeout(() => {
                    checkEmailUnique(email, this, feedbackDiv);
                }, 500);
            });
        }
    });
    
    // ============================================
    // VALIDACIÓN DE CONTRASEÑA SEGURA
    // ============================================
    const passwordInputs = document.querySelectorAll('#regPassword, #restaurantPassword, #deliveryPassword');
    
    passwordInputs.forEach(passwordInput => {
        if (passwordInput) {
            let lastPassword = ''; // Para evitar validaciones duplicadas
            
            // Crear indicador de fortaleza
            const strengthIndicator = createPasswordStrengthIndicator(passwordInput);
            
            passwordInput.addEventListener('input', function() {
                const password = this.value;
                
                // Si la contraseña no ha cambiado, no hacer nada
                if (password === lastPassword) {
                    return;
                }
                lastPassword = password;
                
                const result = validatePasswordStrength(password);
                
                // Buscar o crear el div de feedback (solo uno)
                let feedbackDiv = this.parentElement.querySelector('.invalid-feedback, .valid-feedback');
                if (!feedbackDiv) {
                    feedbackDiv = createFeedbackDiv(this);
                }
                
                // Actualizar indicador visual
                updatePasswordStrengthIndicator(strengthIndicator, result);
                
                if (password.length === 0) {
                    clearError(this, feedbackDiv);
                    return;
                }
                
                if (!result.isValid) {
                    showError(this, feedbackDiv, result.message);
                } else {
                    showSuccess(this, feedbackDiv, '¡Contraseña segura!');
                }
            });
        }
    });
    
    // ============================================
    // VALIDACIÓN DE TELÉFONO
    // ============================================
    const phoneInputs = document.querySelectorAll('#regPhone, #restaurantPhone, #deliveryPhone');
    
    phoneInputs.forEach(phoneInput => {
        if (phoneInput) {
            let lastPhone = ''; // Para evitar validaciones duplicadas
            
            phoneInput.addEventListener('input', function() {
                const phone = this.value.trim();
                
                // Si el teléfono no ha cambiado, no hacer nada
                if (phone === lastPhone) {
                    return;
                }
                lastPhone = phone;
                
                // Buscar o crear el div de feedback (solo uno)
                let feedbackDiv = this.parentElement.querySelector('.invalid-feedback, .valid-feedback');
                if (!feedbackDiv) {
                    feedbackDiv = createFeedbackDiv(this);
                }
                
                if (phone.length === 0) {
                    clearError(this, feedbackDiv);
                    return;
                }
                
                if (!isValidPhone(phone)) {
                    showError(this, feedbackDiv, 'Formato: 987654321 o +51987654321');
                } else {
                    showSuccess(this, feedbackDiv, '✓ Teléfono válido');
                }
            });
        }
    });
    
    // ============================================
    // VALIDACIÓN DE RUC (RESTAURANTES)
    // ============================================
    const rucInput = document.querySelector('#restaurantRuc');
    
    if (rucInput) {
        let lastRuc = ''; // Para evitar validaciones duplicadas
        
        rucInput.addEventListener('input', function() {
            const ruc = this.value.trim();
            
            // Si el RUC no ha cambiado, no hacer nada
            if (ruc === lastRuc) {
                return;
            }
            lastRuc = ruc;
            
            // Buscar o crear el div de feedback (solo uno)
            let feedbackDiv = this.parentElement.querySelector('.invalid-feedback, .valid-feedback');
            if (!feedbackDiv) {
                feedbackDiv = createFeedbackDiv(this);
            }
            
            if (ruc.length === 0) {
                clearError(this, feedbackDiv);
                return;
            }
            
            if (!isValidRUC(ruc)) {
                showError(this, feedbackDiv, 'RUC inválido. Debe tener 11 dígitos y comenzar con 10, 15 o 20');
            } else {
                showSuccess(this, feedbackDiv, '✓ RUC válido');
            }
        });
    }
    
    // ============================================
    // VALIDACIÓN DE EDAD MÍNIMA
    // ============================================
    const birthdateInputs = document.querySelectorAll('#regBirthdate, #deliveryBirthdate');
    
    birthdateInputs.forEach(birthdateInput => {
        if (birthdateInput) {
            let lastBirthdate = ''; // Para evitar validaciones duplicadas
            
            birthdateInput.addEventListener('change', function() {
                const birthdateValue = this.value;
                
                // Si la fecha no ha cambiado, no hacer nada
                if (birthdateValue === lastBirthdate) {
                    return;
                }
                lastBirthdate = birthdateValue;
                
                const birthdate = new Date(birthdateValue);
                
                // Buscar o crear el div de feedback (solo uno)
                let feedbackDiv = this.parentElement.querySelector('.invalid-feedback, .valid-feedback');
                if (!feedbackDiv) {
                    feedbackDiv = createFeedbackDiv(this);
                }
                
                if (!birthdateValue) {
                    clearError(this, feedbackDiv);
                    return;
                }
                
                const age = calculateAge(birthdate);
                
                if (age < 18) {
                    showError(this, feedbackDiv, `Debes tener al menos 18 años (tienes ${age} años)`);
                } else {
                    showSuccess(this, feedbackDiv, '✓ Edad válida');
                }
            });
        }
    });
    
    // ============================================
    // VALIDACIÓN DE CONFIRMAR CONTRASEÑA
    // ============================================
    const confirmPasswordInput = document.querySelector('#deliveryConfirmPassword');
    const deliveryPasswordInput = document.querySelector('#deliveryPassword');
    
    if (confirmPasswordInput && deliveryPasswordInput) {
        confirmPasswordInput.addEventListener('input', function() {
            const password = deliveryPasswordInput.value;
            const confirmPassword = this.value;
            const feedbackDiv = this.parentElement.querySelector('.invalid-feedback') || createFeedbackDiv(this);
            
            if (confirmPassword.length === 0) {
                clearError(this, feedbackDiv);
                return;
            }
            
            if (password !== confirmPassword) {
                showError(this, feedbackDiv, '❌ Las contraseñas no coinciden');
            } else {
                showSuccess(this, feedbackDiv, '✓ Las contraseñas coinciden');
            }
        });
        
        // También validar cuando cambie la contraseña original
        deliveryPasswordInput.addEventListener('input', function() {
            if (confirmPasswordInput.value.length > 0) {
                const password = this.value;
                const confirmPassword = confirmPasswordInput.value;
                const feedbackDiv = confirmPasswordInput.parentElement.querySelector('.invalid-feedback') || createFeedbackDiv(confirmPasswordInput);
                
                if (password !== confirmPassword) {
                    showError(confirmPasswordInput, feedbackDiv, '❌ Las contraseñas no coinciden');
                } else {
                    showSuccess(confirmPasswordInput, feedbackDiv, '✓ Las contraseñas coinciden');
                }
            }
        });
    }
});

// ============================================
// FUNCIONES DE VALIDACIÓN
// ============================================

function isValidEmailFormat(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

function checkEmailUnique(email, input, feedbackDiv) {
    // Mostrar mensaje de verificación
    showInfo(input, feedbackDiv, 'Verificando disponibilidad...');
    
    // Verificar disponibilidad en el backend
    fetch(`/api/users/check-email?email=${encodeURIComponent(email)}`)
        .then(response => response.json())
        .then(data => {
            if (data.exists) {
                showError(input, feedbackDiv, '❌ Este email ya está registrado');
            } else {
                showSuccess(input, feedbackDiv, '✓ Email disponible');
            }
        })
        .catch(error => {
            // Si el endpoint no existe, asumir que está disponible
            console.log('Endpoint de validación no disponible, asumiendo email disponible');
            showSuccess(input, feedbackDiv, '✓ Email válido');
        });
}

function validatePasswordStrength(password) {
    const result = {
        isValid: true,
        message: '',
        strength: 0,
        checks: {
            length: password.length >= 8,
            uppercase: /[A-Z]/.test(password),
            lowercase: /[a-z]/.test(password),
            number: /\d/.test(password),
            special: /[@$!%*?&#]/.test(password)
        }
    };
    
    // Calcular fortaleza
    result.strength = Object.values(result.checks).filter(Boolean).length;
    
    // Generar mensaje
    const missing = [];
    if (!result.checks.length) missing.push('mínimo 8 caracteres');
    if (!result.checks.uppercase) missing.push('una mayúscula');
    if (!result.checks.lowercase) missing.push('una minúscula');
    if (!result.checks.number) missing.push('un número');
    if (!result.checks.special) missing.push('un carácter especial (@$!%*?&#)');
    
    if (missing.length > 0) {
        result.isValid = false;
        result.message = `Falta: ${missing.join(', ')}`;
    }
    
    return result;
}

function isValidPhone(phone) {
    // Limpiar espacios
    const cleanPhone = phone.replace(/\s/g, '');
    // Validar formato peruano: 999999999 o +51999999999
    const phoneRegex = /^(\+51)?[9]\d{8}$|^0[1-9]\d{6,7}$/;
    return phoneRegex.test(cleanPhone);
}

function isValidRUC(ruc) {
    // Limpiar espacios y guiones
    const cleanRuc = ruc.replace(/[\s-]/g, '');
    
    // Validar que tenga exactamente 11 dígitos
    if (!/^\d{11}$/.test(cleanRuc)) {
        return false;
    }
    
    // Validar que comience con 10, 15 o 20
    const prefix = cleanRuc.substring(0, 2);
    return prefix === '10' || prefix === '15' || prefix === '20';
}

function calculateAge(birthdate) {
    const today = new Date();
    let age = today.getFullYear() - birthdate.getFullYear();
    const monthDiff = today.getMonth() - birthdate.getMonth();
    
    if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthdate.getDate())) {
        age--;
    }
    
    return age;
}

// ============================================
// FUNCIONES DE UI
// ============================================

function createFeedbackDiv(input) {
    // Buscar si ya existe un feedback div
    let feedbackDiv = input.parentElement.querySelector('.invalid-feedback, .valid-feedback, .text-info');
    
    if (!feedbackDiv) {
        feedbackDiv = document.createElement('div');
        feedbackDiv.className = 'invalid-feedback';
        feedbackDiv.style.display = 'block';
        input.parentElement.appendChild(feedbackDiv);
    }
    
    return feedbackDiv;
}

function createPasswordStrengthIndicator(passwordInput) {
    // Verificar si ya existe el indicador
    let existingIndicator = passwordInput.parentElement.querySelector('.password-strength-indicator');
    if (existingIndicator) {
        return existingIndicator;
    }
    
    const indicator = document.createElement('div');
    indicator.className = 'password-strength-indicator mt-2';
    indicator.innerHTML = `
        <div class="d-flex gap-1 mb-1">
            <div class="strength-bar flex-fill" data-level="1"></div>
            <div class="strength-bar flex-fill" data-level="2"></div>
            <div class="strength-bar flex-fill" data-level="3"></div>
            <div class="strength-bar flex-fill" data-level="4"></div>
            <div class="strength-bar flex-fill" data-level="5"></div>
        </div>
        <small class="strength-text text-muted"></small>
        <style>
            .strength-bar {
                height: 4px;
                background-color: #e0e0e0;
                border-radius: 2px;
                transition: background-color 0.3s;
            }
            .strength-bar.active-weak { background-color: #dc3545; }
            .strength-bar.active-fair { background-color: #ffc107; }
            .strength-bar.active-good { background-color: #17a2b8; }
            .strength-bar.active-strong { background-color: #28a745; }
        </style>
    `;
    passwordInput.parentElement.appendChild(indicator);
    return indicator;
}

function updatePasswordStrengthIndicator(indicator, result) {
    const bars = indicator.querySelectorAll('.strength-bar');
    const textElement = indicator.querySelector('.strength-text');
    
    // Limpiar barras
    bars.forEach(bar => {
        bar.className = 'strength-bar flex-fill';
    });
    
    // Activar barras según fortaleza
    let strengthClass = '';
    let strengthText = '';
    
    if (result.strength === 0 || result.strength === 1) {
        strengthClass = 'active-weak';
        strengthText = 'Muy débil';
    } else if (result.strength === 2) {
        strengthClass = 'active-weak';
        strengthText = 'Débil';
    } else if (result.strength === 3) {
        strengthClass = 'active-fair';
        strengthText = 'Aceptable';
    } else if (result.strength === 4) {
        strengthClass = 'active-good';
        strengthText = 'Buena';
    } else if (result.strength === 5) {
        strengthClass = 'active-strong';
        strengthText = '¡Excelente!';
    }
    
    for (let i = 0; i < result.strength && i < bars.length; i++) {
        bars[i].classList.add(strengthClass);
    }
    
    textElement.textContent = strengthText;
}

function showError(input, feedbackDiv, message) {
    input.classList.remove('is-valid');
    input.classList.add('is-invalid');
    feedbackDiv.className = 'invalid-feedback';
    feedbackDiv.style.display = 'block';
    feedbackDiv.textContent = message;
}

function showSuccess(input, feedbackDiv, message) {
    input.classList.remove('is-invalid');
    input.classList.add('is-valid');
    feedbackDiv.className = 'valid-feedback';
    feedbackDiv.style.display = 'block';
    feedbackDiv.textContent = message;
}

function showInfo(input, feedbackDiv, message) {
    input.classList.remove('is-invalid', 'is-valid');
    feedbackDiv.className = 'text-info small';
    feedbackDiv.style.display = 'block';
    feedbackDiv.textContent = message;
}

function clearError(input, feedbackDiv) {
    input.classList.remove('is-invalid', 'is-valid');
    if (feedbackDiv) {
        feedbackDiv.style.display = 'none';
        feedbackDiv.textContent = '';
    }
}
