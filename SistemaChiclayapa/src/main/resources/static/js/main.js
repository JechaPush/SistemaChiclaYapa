// ===== VARIABLES GLOBALES =====
let currentSection = 'promociones';

// ===== INICIALIZACIÓN =====
document.addEventListener('DOMContentLoaded', function() {
    initializeApp();
    setupEventListeners();
});

// Mover modales al body para evitar que queden recortados por contenedores con overflow o transform
document.addEventListener('DOMContentLoaded', function() {
    try {
        document.querySelectorAll('.modal').forEach(modal => {
            if (modal && modal.parentElement !== document.body) {
                document.body.appendChild(modal);
            }
        });
    } catch (e) {
        console.error('Error moviendo modales al body:', e);
    }
});

function initializeApp() {
    // Mostrar sección de promociones por defecto en el menú
    if (window.location.pathname === '/menu') {
        showMenuSection('promociones');
        
        // Verificar si hay mensaje de compra exitosa y limpiar carrito
        checkForSuccessfulPurchase();
    }
    
    // Configurar manejo de alertas automáticas
    setupAutoHideAlerts();
}

function setupEventListeners() {
    // Navegación del sidebar en la página de menú
    document.querySelectorAll('.nav-pills .nav-link').forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            const section = this.getAttribute('data-section');
            if (section) {
                showMenuSection(section);
                updateActiveNavLink(this);
            }
        });
    });

    // Manejo de enlaces de anclaje
    document.querySelectorAll('a[href^="#"]').forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            const targetId = this.getAttribute('href').substring(1);
            const section = targetId.replace('-content', '');
            if (section && window.location.pathname === '/menu') {
                showMenuSection(section);
                // Actualizar el enlace activo
                const navLink = document.querySelector(`[data-section="${section}"]`);
                if (navLink) {
                    updateActiveNavLink(navLink);
                }
            }
        });
    });

    // Formulario de contacto
    const contactForm = document.querySelector('.contact-form');
    if (contactForm) {
        contactForm.addEventListener('submit', handleContactForm);
    }

    // Validaciones de formularios
    setupFormValidations();
    
    // Manejo de formularios de checkout
    handleCheckoutFormSubmission();
}

function setupAutoHideAlerts() {
    // Auto-hide alerts después de 5 segundos
    document.querySelectorAll('.alert').forEach(alert => {
        if (!alert.classList.contains('alert-danger')) {
            setTimeout(() => {
                if (alert && alert.parentNode) {
                    alert.remove();
                }
            }, 5000);
        }
    });
}

// ===== NAVEGACIÓN DEL MENÚ =====
function showMenuSection(sectionName) {
    // Ocultar todas las secciones del menú
    document.querySelectorAll('.menu-section').forEach(section => {
        section.classList.remove('active');
    });

    // Mostrar la sección seleccionada
    const targetSection = document.getElementById(`${sectionName}-content`);
    if (targetSection) {
        targetSection.classList.add('active');
        currentSection = sectionName;
        
        // Si es la sección de carrito, actualizar datos
        if (sectionName === 'carrito') {
            setTimeout(() => updateCartSection(), 100);
        }
        
        // Actualizar la visibilidad del carrito flotante
        updateFloatingCartDisplay();
    }
}

function updateCartSection() {
    console.log('=== ENTRANDO A SECCIÓN CARRITO ===');
    
    // Mostrar indicador de carga temporalmente
    const loadingIndicator = document.getElementById('cart-loading');
    if (loadingIndicator) {
        loadingIndicator.style.display = 'block';
    }
    
    // Ocultar otros elementos mientras cargamos
    const emptyMessage = document.querySelector('#carrito-content .empty-cart-message');
    const cartContent = document.querySelector('#carrito-content .cart-content');
    const dynamicEmpty = document.querySelector('#carrito-content .dynamic-empty-message');
    
    if (emptyMessage) emptyMessage.style.display = 'none';
    if (cartContent) cartContent.style.display = 'none';
    if (dynamicEmpty) dynamicEmpty.style.display = 'none';
    
    // Obtener datos frescos del servidor y luego actualizar la vista
    updateCartFromServer()
        .then(() => {
            console.log('Datos obtenidos del servidor exitosamente');
            updateCartSectionHTML();
        })
        .catch((error) => {
            console.error('Error obteniendo datos del servidor:', error);
            // En caso de error, usar datos locales y mostrar estado
            updateCartSectionHTML();
        });
}

function updateCartSectionHTML() {
    const cartContent = document.querySelector('#carrito-content .cart-content');
    const emptyMessage = document.querySelector('#carrito-content .empty-cart-message');
    const loadingIndicator = document.getElementById('cart-loading');
    
    console.log('Actualizando sección del carrito. Items:', cartData.items?.length || 0);
    
    // Ocultar indicador de carga
    if (loadingIndicator) {
        loadingIndicator.style.display = 'none';
    }
    
    // Verificar si hay productos reales en el carrito
    const hasItems = cartData.items && Array.isArray(cartData.items) && cartData.items.length > 0;
    
    if (hasItems) {
        console.log('Hay productos en el carrito - mostrando lista');
        
        // Ocultar mensaje vacío
        if (emptyMessage) {
            emptyMessage.style.display = 'none';
        }
        
        // Crear o actualizar contenido del carrito
        if (!cartContent) {
            const cartSection = document.getElementById('carrito-content');
            if (cartSection) {
                const newCartContent = document.createElement('div');
                newCartContent.className = 'cart-content';
                newCartContent.innerHTML = generateCartHTML();
                cartSection.appendChild(newCartContent);
                console.log('Contenido del carrito creado dinámicamente');
            }
        } else {
            cartContent.innerHTML = generateCartHTML();
            cartContent.style.display = 'block';
            console.log('Contenido del carrito actualizado');
        }
    } else {
        console.log('No hay productos - mostrando mensaje vacío');
        
        // Ocultar contenido del carrito
        if (cartContent) {
            cartContent.style.display = 'none';
        }
        
        // Mostrar mensaje vacío
        if (emptyMessage) {
            emptyMessage.style.display = 'block';
        } else {
            // Si el mensaje vacío de Thymeleaf no existe, crear uno dinámico
            const cartSection = document.getElementById('carrito-content');
            if (cartSection && !cartSection.querySelector('.dynamic-empty-message')) {
                const dynamicEmptyMessage = document.createElement('div');
                dynamicEmptyMessage.className = 'dynamic-empty-message text-center py-5';
                dynamicEmptyMessage.innerHTML = `
                    <i class="fas fa-shopping-cart fa-5x text-muted mb-4"></i>
                    <h4>Tu carrito está vacío</h4>
                    <p class="text-muted mb-4">¡Agrega algunos productos deliciosos desde nuestro menú!</p>
                    <button type="button" class="btn btn-primary" onclick="showMenuSection('promociones')">
                        <i class="fas fa-utensils"></i> Ver Promociones
                    </button>
                `;
                cartSection.appendChild(dynamicEmptyMessage);
                console.log('Mensaje vacío dinámico creado');
            }
        }
    }
}

function generateCartHTML() {
    console.log('Generando HTML del carrito con datos:', cartData);
    
    if (!cartData.items || !Array.isArray(cartData.items) || cartData.items.length === 0) {
        console.warn('No hay items para generar HTML del carrito');
        return '<div class="alert alert-info">No se encontraron productos en el carrito.</div>';
    }
    
    const itemsHTML = cartData.items.map(item => {
        console.log('Generando HTML para item:', item);
        return `
        <div class="cart-item">
            <img src="${item.image || 'https://via.placeholder.com/100x100/FFB347/1C1C1C?text=IMG'}" alt="${item.productName}" class="cart-item-image">
            <div class="cart-item-info">
                <h5>${item.productName}</h5>
                <p>${item.restaurant}</p>
                <div class="quantity-controls">
                    <button type="button" class="btn btn-sm btn-outline-secondary" onclick="updateCartItemQuantity(${item.productId}, ${item.quantity - 1})">-</button>
                    <span class="quantity">${item.quantity}</span>
                    <button type="button" class="btn btn-sm btn-outline-secondary" onclick="updateCartItemQuantity(${item.productId}, ${item.quantity + 1})">+</button>
                </div>
            </div>
            <div class="cart-item-price">
                <p>S/ ${(item.subtotal || (item.price * item.quantity)).toFixed(2)}</p>
                <button type="button" class="btn btn-sm btn-danger" onclick="removeCartItem(${item.productId})">
                    <i class="fas fa-trash"></i>
                </button>
            </div>
        </div>
    `;
    }).join('');
    
    const html = `
        <div class="cart-items">
            ${itemsHTML}
        </div>
        <div class="cart-summary">
            <div class="cart-total">
                <h4>Total: <span>S/ ${cartData.total.toFixed(2)}</span></h4>
            </div>
            <div class="payment-methods">
                <form method="post" action="/cart/checkout">
                    <div class="mb-3">
                        <label class="form-label">Método de pago:</label>
                        <div class="form-check">
                            <input class="form-check-input" type="radio" name="paymentMethod" value="efectivo" id="efectivo" required>
                            <label class="form-check-label" for="efectivo">Efectivo</label>
                        </div>
                        <div class="form-check">
                            <input class="form-check-input" type="radio" name="paymentMethod" value="tarjeta" id="tarjeta" required>
                            <label class="form-check-label" for="tarjeta">Tarjeta</label>
                        </div>
                        <div class="form-check">
                            <input class="form-check-input" type="radio" name="paymentMethod" value="yape" id="yape" required>
                            <label class="form-check-label" for="yape">Yape</label>
                        </div>
                    </div>
                    <button type="submit" class="btn btn-success w-100">
                        <i class="fas fa-credit-card"></i> Realizar Pedido
                    </button>
                </form>
            </div>
        </div>
    `;
    
    console.log('HTML generado para el carrito');
    return html;
}

function updateActiveNavLink(activeLink) {
    // Remover clase active de todos los links
    document.querySelectorAll('.nav-pills .nav-link').forEach(link => {
        link.classList.remove('active');
    });

    // Agregar clase active al link seleccionado
    activeLink.classList.add('active');
}

// ===== MANEJO DE FORMULARIOS =====
function setupFormValidations() {
    // Validación de email en tiempo real
    document.querySelectorAll('input[type="email"]').forEach(input => {
        input.addEventListener('blur', function() {
            validateEmail(this);
        });
    });

    // Validación de contraseña
    document.querySelectorAll('input[type="password"]').forEach(input => {
        input.addEventListener('input', function() {
            validatePassword(this);
        });
    });

    // Validación de campos requeridos
    document.querySelectorAll('input[required], textarea[required]').forEach(input => {
        input.addEventListener('blur', function() {
            validateRequired(this);
        });
    });
}

function validateEmail(input) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (input.value && !emailRegex.test(input.value)) {
        showFieldError(input, 'Por favor ingresa un email válido');
        return false;
    } else {
        clearFieldError(input);
        return true;
    }
}

function validatePassword(input) {
    if (input.value && input.value.length < 6) {
        showFieldError(input, 'La contraseña debe tener al menos 6 caracteres');
        return false;
    } else {
        clearFieldError(input);
        return true;
    }
}

function validateRequired(input) {
    if (input.hasAttribute('required') && !input.value.trim()) {
        showFieldError(input, 'Este campo es obligatorio');
        return false;
    } else {
        clearFieldError(input);
        return true;
    }
}

function showFieldError(input, message) {
    clearFieldError(input);
    
    const errorDiv = document.createElement('div');
    errorDiv.className = 'invalid-feedback d-block';
    errorDiv.textContent = message;
    
    input.classList.add('is-invalid');
    input.parentNode.appendChild(errorDiv);
}

function clearFieldError(input) {
    input.classList.remove('is-invalid');
    const errorDiv = input.parentNode.querySelector('.invalid-feedback');
    if (errorDiv) {
        errorDiv.remove();
    }
}

// ===== FORMULARIO DE CONTACTO =====
function handleContactForm(e) {
    e.preventDefault();
    
    const form = e.target;
    const formData = new FormData(form);
    
    // Validar formulario
    let isValid = true;
    form.querySelectorAll('input[required], textarea[required]').forEach(input => {
        if (!validateRequired(input)) {
            isValid = false;
        }
    });
    
    const emailInput = form.querySelector('input[type="email"]');
    if (emailInput && !validateEmail(emailInput)) {
        isValid = false;
    }
    
    if (!isValid) {
        showNotification('Por favor completa todos los campos correctamente', 'error');
        return;
    }
    
    // Simular envío de formulario
    showNotification('¡Mensaje enviado correctamente! Te responderemos pronto.', 'success');
    form.reset();
}

// ===== NOTIFICACIONES =====
function showNotification(message, type = 'info') {
    // Crear elemento de notificación
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${getBootstrapAlertClass(type)} alert-dismissible fade show position-fixed`;
    alertDiv.style.cssText = 'top: 80px; right: 20px; z-index: 1060; max-width: 400px;';
    
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;
    
    document.body.appendChild(alertDiv);
    
    // Auto-remove después de 5 segundos
    setTimeout(() => {
        if (alertDiv && alertDiv.parentNode) {
            alertDiv.remove();
        }
    }, 5000);
}

function getBootstrapAlertClass(type) {
    const typeMap = {
        'success': 'success',
        'error': 'danger',
        'warning': 'warning',
        'info': 'info'
    };
    return typeMap[type] || 'info';
}

// ===== UTILIDADES =====
function formatPrice(price) {
    return `S/ ${parseFloat(price).toFixed(2)}`;
}

function formatDate(date) {
    const options = { 
        year: 'numeric', 
        month: 'long', 
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    };
    return new Date(date).toLocaleDateString('es-PE', options);
}

// ===== FILTROS DE PRODUCTOS =====
function filterProducts() {
    const categoryFilter = document.getElementById('categoryFilter');
    const priceFilter = document.getElementById('priceFilter');
    
    if (!categoryFilter || !priceFilter) return;
    
    const products = document.querySelectorAll('.product-card');
    const selectedCategory = categoryFilter.value;
    const maxPrice = priceFilter.value ? parseFloat(priceFilter.value) : null;
    
    products.forEach(product => {
        let showProduct = true;
        
        // Filtrar por categoría
        if (selectedCategory) {
            const productCategory = product.querySelector('.product-category');
            if (!productCategory || !productCategory.textContent.toLowerCase().includes(selectedCategory.toLowerCase())) {
                showProduct = false;
            }
        }
        
        // Filtrar por precio
        if (maxPrice && showProduct) {
            const priceElement = product.querySelector('.sale-price');
            if (priceElement) {
                const productPrice = parseFloat(priceElement.textContent.replace('S/ ', ''));
                if (productPrice > maxPrice) {
                    showProduct = false;
                }
            }
        }
        
        product.style.display = showProduct ? 'block' : 'none';
    });
    
    // Mostrar mensaje si no hay productos
    updateNoProductsMessage();
}

function updateNoProductsMessage() {
    const productsGrid = document.getElementById('productsGrid');
    if (!productsGrid) return;
    
    const visibleProducts = productsGrid.querySelectorAll('.product-card:not([style*="display: none"])');
    let noProductsMsg = productsGrid.querySelector('.no-products-message');
    
    if (visibleProducts.length === 0) {
        if (!noProductsMsg) {
            noProductsMsg = document.createElement('div');
            noProductsMsg.className = 'no-products-message col-12 text-center py-5';
            noProductsMsg.innerHTML = `
                <i class="fas fa-search fa-3x text-muted mb-3"></i>
                <h4 class="text-muted">No se encontraron productos</h4>
                <p class="text-muted">Intenta cambiar los filtros de búsqueda</p>
            `;
            productsGrid.appendChild(noProductsMsg);
        }
    } else {
        if (noProductsMsg) {
            noProductsMsg.remove();
        }
    }
}

// ===== MANEJO DE CARRITO (CLIENT-SIDE) =====
function updateCartDisplay() {
    // Esta función se puede usar para actualizaciones en tiempo real del carrito
    // Por ahora, Spring Boot maneja todo del lado del servidor
    console.log('Cart updated');
}

// ===== ANIMACIONES Y EFECTOS =====
function addLoadingState(button) {
    if (button) {
        button.disabled = true;
        const originalText = button.innerHTML;
        button.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Cargando...';
        
        // Restaurar después de 2 segundos
        setTimeout(() => {
            button.disabled = false;
            button.innerHTML = originalText;
        }, 2000);
    }
}

// ===== EFECTOS VISUALES =====
document.addEventListener('DOMContentLoaded', function() {
    // Efecto de aparición para las tarjetas
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px'
    };
    
    const observer = new IntersectionObserver(function(entries) {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('animate-fade-in');
            }
        });
    }, observerOptions);
    
    // Observar elementos que queremos animar
    document.querySelectorAll('.product-card, .card, .proceso').forEach(el => {
        observer.observe(el);
    });
});

// ===== CSS PARA ANIMACIONES =====
const style = document.createElement('style');
style.textContent = `
    .animate-fade-in {
        animation: fadeInUp 0.6s ease-out forwards;
    }
    
    @keyframes fadeInUp {
        from {
            opacity: 0;
            transform: translateY(30px);
        }
        to {
            opacity: 1;
            transform: translateY(0);
        }
    }
    
    .loading-overlay {
        position: fixed;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(255, 255, 255, 0.8);
        display: flex;
        justify-content: center;
        align-items: center;
        z-index: 9999;
    }
`;
document.head.appendChild(style);

// ===== MANEJO DE ERRORES GLOBALES =====
window.addEventListener('error', function(e) {
    console.error('Error JavaScript:', e.error);
    // En producción, podrías enviar esto a un servicio de logging
});

// ===== FUNCIONES DE UTILIDAD ADICIONALES =====
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

// Aplicar debounce a filtros si existen
document.addEventListener('DOMContentLoaded', function() {
    const categoryFilter = document.getElementById('categoryFilter');
    const priceFilter = document.getElementById('priceFilter');
    
    if (categoryFilter || priceFilter) {
        const debouncedFilter = debounce(filterProducts, 300);
        
        if (categoryFilter) {
            categoryFilter.addEventListener('change', debouncedFilter);
        }
        if (priceFilter) {
            priceFilter.addEventListener('change', debouncedFilter);
        }
    }
    
    // Inicializar carrito flotante
    initializeFloatingCart();
});

// ===== FUNCIONES DEL CARRITO FLOTANTE =====
let cartData = {
    items: [],
    total: 0,
    count: 0
};

function initializeFloatingCart() {
    console.log('Inicializando carrito flotante...');
    
    // Inicializar con datos vacíos por defecto
    cartData = { items: [], total: 0, count: 0 };
    
    // Obtener datos reales del servidor
    updateCartFromServer().then(() => {
        console.log('Carrito inicializado con datos del servidor:', cartData);
    }).catch(() => {
        console.log('Carrito inicializado con datos vacíos por defecto');
        updateFloatingCartDisplay();
    });
    
    // Interceptar envíos de formularios de agregar al carrito
    document.querySelectorAll('form[action*="/cart/add/"]').forEach(form => {
        form.addEventListener('submit', function(e) {
            e.preventDefault();
            addToCartFloating(this);
        });
    });
    
    // Configurar botón de proceder al checkout
    const proceedBtn = document.getElementById('proceedToCheckout');
    if (proceedBtn) {
        proceedBtn.addEventListener('click', function() {
            // Cambiar a la sección del carrito
            showMenuSection('carrito');
            // Cerrar el modal
            const modal = bootstrap.Modal.getInstance(document.getElementById('cartPreviewModal'));
            if (modal) {
                modal.hide();
            }
        });
    }
    
    // Configurar actualización del preview cuando se abre el modal
    const cartModal = document.getElementById('cartPreviewModal');
    if (cartModal) {
        cartModal.addEventListener('show.bs.modal', function() {
            updateCartPreview();
        });
    }
}

function addToCartFloating(form) {
    const formData = new FormData(form);
    const actionUrl = form.action;
    
    // Convertir URL a AJAX endpoint
    const ajaxUrl = actionUrl + '/ajax';
    
    // Mostrar loading en el botón
    const submitBtn = form.querySelector('button[type="submit"]');
    const originalContent = submitBtn.innerHTML;
    submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Agregando...';
    submitBtn.disabled = true;
    
    fetch(ajaxUrl, {
        method: 'POST',
        body: formData,
        headers: {
            'X-Requested-With': 'XMLHttpRequest'
        }
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            // Actualizar carrito flotante con datos del servidor
            cartData = {
                items: data.cartItems || [],
                total: data.cartTotal || 0,
                count: data.cartItemCount || 0
            };
            
            console.log('Producto agregado exitosamente. Nuevos datos del carrito:', cartData);
            
            updateFloatingCartDisplay();
            updateCartPreview();
            
            // Si estamos en la sección del carrito, actualizarla también
            if (currentSection === 'carrito') {
                console.log('Actualizando sección del carrito después de agregar producto');
                updateCartSectionHTML();
            }
            
            // Mostrar animación de éxito
            showCartAddAnimation(submitBtn);
            
            // Restaurar botón después de 2 segundos
            setTimeout(() => {
                submitBtn.innerHTML = originalContent;
                submitBtn.disabled = false;
                submitBtn.classList.remove('btn-success');
                submitBtn.classList.add('add-to-cart-btn');
            }, 2000);
        } else {
            showErrorMessage(data.message || 'Error al agregar producto');
            
            // Restaurar botón
            submitBtn.innerHTML = originalContent;
            submitBtn.disabled = false;
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showErrorMessage('Error de conexión. Intentando método alternativo...');
        
        // Fallback: enviar formulario normalmente
        form.submit();
    });
}

function updateCartFromServer() {
    // Hacer petición para obtener datos actualizados del carrito
    return fetch('/menu/cart-data')
        .then(response => {
            if (!response.ok) {
                throw new Error('Error al obtener datos del carrito');
            }
            return response.json();
        })
        .then(data => {
            cartData = {
                items: data.items || [],
                total: data.total || 0,
                count: data.count || 0
            };
            
            console.log('Datos del carrito actualizados:', cartData);
            
            updateFloatingCartDisplay();
            updateCartPreview();
            
            // Si estamos en la sección del carrito, actualizar también
            if (currentSection === 'carrito') {
                updateCartSectionHTML();
            }
            
            return cartData; // Devolver los datos para el .then()
        })
        .catch(error => {
            console.error('Error actualizando carrito:', error);
            // Si falla, mantener datos locales
            console.log('Manteniendo datos locales del carrito');
            throw error; // Re-lanzar el error para el .catch()
        });
}

function simulateCartUpdate() {
    // Incrementar contador local como fallback
    cartData.count += 1;
    cartData.total += 15.00; // Precio promedio
    updateFloatingCartDisplay();
}

function updateFloatingCartDisplay() {
    const floatingBtn = document.getElementById('floatingCartBtn');
    const countElement = document.getElementById('floatingCartCount');
    const totalElement = document.getElementById('floatingCartTotal');
    
    if (!floatingBtn) return;
    
    // No mostrar el carrito flotante si estamos en la sección "Mi Carrito"
    if (currentSection === 'carrito') {
        floatingBtn.classList.add('hidden');
        floatingBtn.classList.remove('show');
        setTimeout(() => {
            floatingBtn.style.display = 'none';
        }, 300); // Esperar a que termine la animación
        return;
    }
    
    if (cartData.count > 0) {
        floatingBtn.style.display = 'block';
        setTimeout(() => {
            floatingBtn.classList.add('show');
            floatingBtn.classList.remove('hidden');
        }, 10);
        
        if (countElement) countElement.textContent = cartData.count;
        if (totalElement) totalElement.textContent = `S/ ${cartData.total.toFixed(2)}`;
    } else {
        floatingBtn.classList.add('hidden');
        floatingBtn.classList.remove('show');
        setTimeout(() => {
            floatingBtn.style.display = 'none';
        }, 300); // Esperar a que termine la animación
    }
}

function updateCartPreview() {
    const emptyMessage = document.getElementById('emptyCartMessage');
    const itemsList = document.getElementById('cartItemsList');
    const cartSummary = document.getElementById('cartSummary');
    const modalTotal = document.getElementById('modalCartTotal');
    
    if (cartData.items && cartData.items.length > 0) {
        emptyMessage.style.display = 'none';
        itemsList.style.display = 'block';
        cartSummary.style.display = 'block';
        
        // Renderizar items del carrito
        itemsList.innerHTML = cartData.items.map(item => `
            <div class="cart-preview-item">
                <img src="${item.image || 'https://via.placeholder.com/60x60/FFB347/1C1C1C?text=IMG'}" alt="${item.productName || item.name}">
                <div class="cart-preview-item-info">
                    <h6>${item.productName || item.name}</h6>
                    <p class="restaurant-name">${item.restaurant || 'Restaurante'}</p>
                </div>
                <div class="cart-preview-item-price">
                    <span class="cart-preview-item-quantity">x${item.quantity}</span>
                    <div>S/ ${(item.subtotal || (item.price * item.quantity) || 0).toFixed(2)}</div>
                </div>
            </div>
        `).join('');
        
        modalTotal.textContent = `S/ ${cartData.total.toFixed(2)}`;
    } else {
        emptyMessage.style.display = 'block';
        itemsList.style.display = 'none';
        cartSummary.style.display = 'none';
    }
}

function showCartAddAnimation(button) {
    // Animación de éxito
    button.innerHTML = '<i class="fas fa-check"></i> ¡Agregado!';
    button.classList.add('btn-success');
    button.classList.remove('add-to-cart-btn');
    
    // Efecto en el botón flotante
    const floatingBtn = document.querySelector('.btn-floating');
    if (floatingBtn) {
        floatingBtn.style.animation = 'none';
        floatingBtn.offsetHeight; // Trigger reflow
        floatingBtn.style.animation = 'bounceIn 0.5s ease-out';
    }
}

function showErrorMessage(message) {
    // Crear o mostrar mensaje de error temporal
    const alertDiv = document.createElement('div');
    alertDiv.className = 'alert alert-danger alert-dismissible fade show position-fixed';
    alertDiv.style.top = '80px';
    alertDiv.style.right = '20px';
    alertDiv.style.zIndex = '9999';
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;
    document.body.appendChild(alertDiv);
    
    // Auto-remove after 3 seconds
    setTimeout(() => {
        if (alertDiv.parentNode) {
            alertDiv.remove();
        }
    }, 3000);
}

// ===== FUNCIONES AUXILIARES PARA EL CARRITO =====
function updateCartItemQuantity(productId, newQuantity) {
    if (newQuantity <= 0) {
        removeCartItem(productId);
        return;
    }
    
    // Mostrar loading
    showLoadingMessage('Actualizando cantidad...');
    
    // Hacer petición al servidor
    const form = new FormData();
    form.append('quantity', newQuantity);
    
    fetch(`/cart/update/${productId}`, {
        method: 'POST',
        body: form
    }).then(() => {
        // Actualizar datos del carrito
        updateCartFromServer();
        hideLoadingMessage();
    }).catch(error => {
        console.error('Error actualizando cantidad:', error);
        showErrorMessage('Error al actualizar la cantidad');
        hideLoadingMessage();
    });
}

function removeCartItem(productId) {
    showLoadingMessage('Eliminando producto...');
    
    fetch(`/cart/remove/${productId}`, {
        method: 'POST'
    }).then(() => {
        // Actualizar datos del carrito
        updateCartFromServer();
        hideLoadingMessage();
        
        // Si no quedan items, mostrar mensaje vacío
        setTimeout(() => {
            if (cartData.count === 0) {
                updateCartSectionHTML();
                updateFloatingCartDisplay();
            }
        }, 500);
    }).catch(error => {
        console.error('Error eliminando item:', error);
        showErrorMessage('Error al eliminar el producto');
        hideLoadingMessage();
    });
}

function showLoadingMessage(message) {
    // Crear o actualizar mensaje de carga
    let loadingDiv = document.getElementById('loadingMessage');
    if (!loadingDiv) {
        loadingDiv = document.createElement('div');
        loadingDiv.id = 'loadingMessage';
        loadingDiv.className = 'alert alert-info position-fixed';
        loadingDiv.style.top = '80px';
        loadingDiv.style.right = '20px';
        loadingDiv.style.zIndex = '9999';
        document.body.appendChild(loadingDiv);
    }
    loadingDiv.innerHTML = `<i class="fas fa-spinner fa-spin"></i> ${message}`;
    loadingDiv.style.display = 'block';
}

function hideLoadingMessage() {
    const loadingDiv = document.getElementById('loadingMessage');
    if (loadingDiv) {
        loadingDiv.style.display = 'none';
    }
}

// ===== FUNCIONES PARA MANEJO DE COMPRAS =====
function checkForSuccessfulPurchase() {
    // Verificar si hay un mensaje de éxito que indica una compra completada
    const successAlert = document.querySelector('.alert-success');
    if (successAlert && successAlert.textContent.includes('Pedido realizado exitosamente')) {
        // Limpiar el carrito local después de una compra exitosa
        cartData = {
            items: [],
            total: 0,
            count: 0
        };
        
        // Actualizar displays
        updateFloatingCartDisplay();
        updateCartSectionHTML();
        
        console.log('Carrito limpiado después de compra exitosa');
    }
}

// Interceptar formularios de checkout para manejar la respuesta
function handleCheckoutFormSubmission() {
    const checkoutForms = document.querySelectorAll('form[action*="/cart/checkout"]');
    checkoutForms.forEach(form => {
        form.addEventListener('submit', function(e) {
            // No prevenir el submit, pero preparar para limpiar el carrito
            // si la compra es exitosa (se manejará en la siguiente carga de página)
            console.log('Procesando checkout...');
        });
    });
}

// Mostrar / ocultar contraseña cuando haya un botón #togglePassword
document.addEventListener('click', function(e) {
    const toggle = e.target.closest('#togglePassword');
    if (!toggle) return;
    const passwordInput = document.getElementById('password');
    const icon = document.getElementById('togglePasswordIcon');
    if (!passwordInput || !icon) return;

    const isPassword = passwordInput.getAttribute('type') === 'password';
    if (isPassword) {
        passwordInput.setAttribute('type', 'text');
        icon.classList.remove('fa-regular', 'fa-eye');
        icon.classList.add('fa-solid', 'fa-eye-slash');
        toggle.setAttribute('aria-pressed', 'true');
        toggle.setAttribute('aria-label', 'Ocultar contraseña');
    } else {
        passwordInput.setAttribute('type', 'password');
        icon.classList.remove('fa-solid', 'fa-eye-slash');
        icon.classList.add('fa-regular', 'fa-eye');
        toggle.setAttribute('aria-pressed', 'false');
        toggle.setAttribute('aria-label', 'Mostrar contraseña');
    }
});