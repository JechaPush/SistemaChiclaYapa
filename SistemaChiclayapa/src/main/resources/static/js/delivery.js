// Funciones para la interfaz del delivery
class DeliveryManager {
    constructor() {
        this.initializeEventListeners();
    }

    initializeEventListeners() {
        // Event listeners para botones de pedidos disponibles
        document.addEventListener('click', (e) => {
            if (e.target.classList.contains('accept-order')) {
                this.acceptOrder(e.target.getAttribute('data-order-id'));
            } else if (e.target.classList.contains('reject-order')) {
                this.rejectOrder(e.target.getAttribute('data-order-id'));
            } else if (e.target.classList.contains('mark-picked-up')) {
                this.markPickedUp(e.target.getAttribute('data-order-id'));
            } else if (e.target.classList.contains('mark-delivered')) {
                this.markDelivered(e.target.getAttribute('data-order-id'));
            }
        });

        // Event listener para cerrar sesión
        const logoutBtn = document.getElementById('logout-btn');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', this.logout);
        }
    }

    async acceptOrder(orderId) {
        if (!orderId) return;

        try {
            this.showLoading(true);
            
            const response = await fetch('/delivery/accept-order', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: `orderId=${orderId}`
            });

            const data = await response.json();

            if (data.success) {
                this.showAlert('success', data.message);
                this.moveOrderToActive(orderId);
            } else {
                this.showAlert('error', data.message);
            }

        } catch (error) {
            this.showAlert('error', 'Error al aceptar el pedido');
            console.error('Error:', error);
        } finally {
            this.showLoading(false);
        }
    }

    async rejectOrder(orderId) {
        if (!orderId) return;

        if (!confirm('¿Estás seguro de que quieres rechazar este pedido?')) {
            return;
        }

        try {
            this.showLoading(true);
            
            const response = await fetch('/delivery/reject-order', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: `orderId=${orderId}`
            });

            const data = await response.json();

            if (data.success) {
                this.showAlert('success', data.message);
                this.removeOrderFromView(orderId);
            } else {
                this.showAlert('error', data.message);
            }

        } catch (error) {
            this.showAlert('error', 'Error al rechazar el pedido');
            console.error('Error:', error);
        } finally {
            this.showLoading(false);
        }
    }

    async markPickedUp(orderId) {
        if (!orderId) return;

        if (!confirm('¿Confirmas que has recogido el pedido?')) {
            return;
        }

        try {
            this.showLoading(true);
            
            const response = await fetch('/delivery/mark-picked-up', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: `orderId=${orderId}`
            });

            const data = await response.json();

            if (data.success) {
                this.showAlert('success', data.message);
                this.updateOrderStatus(orderId, 'EN_CAMINO');
            } else {
                this.showAlert('error', data.message);
            }

        } catch (error) {
            this.showAlert('error', 'Error al marcar como recogido');
            console.error('Error:', error);
        } finally {
            this.showLoading(false);
        }
    }

    async markDelivered(orderId) {
        if (!orderId) return;

        if (!confirm('¿Confirmas que has entregado el pedido?')) {
            return;
        }

        try {
            this.showLoading(true);
            
            const response = await fetch('/delivery/mark-delivered', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: `orderId=${orderId}`
            });

            const data = await response.json();

            if (data.success) {
                this.showAlert('success', data.message);
                this.updateOrderStatus(orderId, 'ENTREGADO');
                this.moveOrderToCompleted(orderId);
            } else {
                this.showAlert('error', data.message);
            }

        } catch (error) {
            this.showAlert('error', 'Error al marcar como entregado');
            console.error('Error:', error);
        } finally {
            this.showLoading(false);
        }
    }

    logout() {
        if (confirm('¿Estás seguro de que quieres cerrar sesión?')) {
            window.location.href = '/auth/logout';
        }
    }

    moveOrderToActive(orderId) {
        const orderCard = document.querySelector(`[data-order-id="${orderId}"]`).closest('.col-md-6');
        if (orderCard) {
            // Cambiar los botones del pedido
            const buttonsContainer = orderCard.querySelector('.d-flex');
            buttonsContainer.innerHTML = `
                <button class="btn btn-warning btn-sm me-2 mark-picked-up" data-order-id="${orderId}">
                    <i class="fas fa-box"></i> Marcar como Recogido
                </button>
            `;

            // Cambiar el estado visual
            const statusBadge = orderCard.querySelector('.badge');
            if (statusBadge) {
                statusBadge.className = 'badge bg-info';
                statusBadge.textContent = 'ACEPTADO';
            }
        }
    }

    updateOrderStatus(orderId, newStatus) {
        const orderCard = document.querySelector(`[data-order-id="${orderId}"]`).closest('.col-md-6');
        if (orderCard) {
            const statusBadge = orderCard.querySelector('.badge');
            const buttonsContainer = orderCard.querySelector('.d-flex');

            if (statusBadge) {
                statusBadge.textContent = newStatus;
            }

            if (newStatus === 'EN_CAMINO') {
                statusBadge.className = 'badge bg-warning';
                buttonsContainer.innerHTML = `
                    <button class="btn btn-success btn-sm mark-delivered" data-order-id="${orderId}">
                        <i class="fas fa-check-circle"></i> Marcar como Entregado
                    </button>
                `;
            }
        }
    }

    moveOrderToCompleted(orderId) {
        const orderCard = document.querySelector(`[data-order-id="${orderId}"]`).closest('.col-md-6');
        if (orderCard) {
            // Cambiar el estado visual
            const statusBadge = orderCard.querySelector('.badge');
            if (statusBadge) {
                statusBadge.className = 'badge bg-success';
                statusBadge.textContent = 'ENTREGADO';
            }

            // Remover botones
            const buttonsContainer = orderCard.querySelector('.d-flex');
            if (buttonsContainer) {
                buttonsContainer.innerHTML = '<span class="text-success"><i class="fas fa-check-circle"></i> Completado</span>';
            }
        }
    }

    removeOrderFromView(orderId) {
        const orderCard = document.querySelector(`[data-order-id="${orderId}"]`).closest('.col-md-6');
        if (orderCard) {
            orderCard.style.animation = 'fadeOut 0.5s ease-out';
            setTimeout(() => {
                orderCard.remove();
            }, 500);
        }
    }

    showAlert(type, message) {
        // Crear el alert
        const alertDiv = document.createElement('div');
        alertDiv.className = `alert alert-${type === 'success' ? 'success' : 'danger'} alert-dismissible fade show position-fixed`;
        alertDiv.style.cssText = 'top: 20px; right: 20px; z-index: 9999; min-width: 300px;';
        alertDiv.innerHTML = `
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        `;

        document.body.appendChild(alertDiv);

        // Auto-remover después de 5 segundos
        setTimeout(() => {
            if (alertDiv && alertDiv.parentNode) {
                alertDiv.classList.remove('show');
                setTimeout(() => {
                    if (alertDiv.parentNode) {
                        alertDiv.parentNode.removeChild(alertDiv);
                    }
                }, 150);
            }
        }, 5000);
    }

    showLoading(show) {
        const loadingOverlay = document.getElementById('loading-overlay') || this.createLoadingOverlay();
        
        if (show) {
            loadingOverlay.style.display = 'flex';
        } else {
            loadingOverlay.style.display = 'none';
        }
    }

    createLoadingOverlay() {
        const overlay = document.createElement('div');
        overlay.id = 'loading-overlay';
        overlay.style.cssText = `
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0,0,0,0.7);
            display: none;
            justify-content: center;
            align-items: center;
            z-index: 10000;
            color: white;
            font-size: 18px;
        `;
        overlay.innerHTML = '<div><i class="fas fa-spinner fa-spin"></i> Procesando...</div>';
        document.body.appendChild(overlay);
        return overlay;
    }
}

// CSS para animaciones
const styles = `
    @keyframes fadeOut {
        from { opacity: 1; transform: scale(1); }
        to { opacity: 0; transform: scale(0.8); }
    }
    
    .btn:hover {
        transform: translateY(-1px);
        transition: all 0.2s ease;
    }
    
    .alert {
        animation: slideIn 0.3s ease-out;
    }
    
    @keyframes slideIn {
        from { transform: translateX(100%); opacity: 0; }
        to { transform: translateX(0); opacity: 1; }
    }
`;

// Agregar estilos al documento
const styleSheet = document.createElement('style');
styleSheet.textContent = styles;
document.head.appendChild(styleSheet);

// Inicializar cuando el DOM esté listo
document.addEventListener('DOMContentLoaded', () => {
    new DeliveryManager();
});