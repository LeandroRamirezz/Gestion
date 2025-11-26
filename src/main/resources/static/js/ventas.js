// ========================================
// VARIABLES GLOBALES
// ========================================
let productosVenta = [];
let total = 0;

// ========================================
// FUNCIONES PRINCIPALES
// ========================================

/**
 * Agregar producto a la venta
 */
function agregarProducto() {
    const select = document.getElementById('selectProducto');
    const cantidadInput = document.getElementById('cantidad');
    const cantidad = parseInt(cantidadInput.value);

    // Validaciones
    if (!select.value) {
        mostrarNotificacion('Por favor seleccione un producto', 'warning');
        return;
    }

    if (!cantidad || cantidad <= 0) {
        mostrarNotificacion('Por favor ingrese una cantidad válida', 'warning');
        return;
    }

    const option = select.options[select.selectedIndex];
    const productoId = parseInt(select.value);
    const nombre = option.dataset.nombre;
    const precio = parseFloat(option.dataset.precio);
    const stock = parseInt(option.dataset.stock);

    // Validar stock
    if (cantidad > stock) {
        mostrarNotificacion(`Stock insuficiente. Disponible: ${stock}`, 'danger');
        return;
    }

    // Verificar si ya está agregado
    const existe = productosVenta.find(p => p.productoId === productoId);
    if (existe) {
        mostrarNotificacion('El producto ya está agregado', 'info');
        return;
    }

    const subtotal = cantidad * precio;

    // Agregar producto
    productosVenta.push({
        productoId: productoId,
        nombre: nombre,
        cantidad: cantidad,
        precio: precio,
        subtotal: subtotal,
        stock: stock
    });

    // Actualizar vista
    actualizarLista();

    // Limpiar campos
    select.value = '';
    cantidadInput.value = '';

    // Animación de éxito
    cantidadInput.classList.add('animate__animated', 'animate__pulse');
    setTimeout(() => {
        cantidadInput.classList.remove('animate__animated', 'animate__pulse');
    }, 1000);
}

/**
 * Eliminar producto de la venta
 */
function eliminarProducto(index) {
    const producto = productosVenta[index];

    // Confirmación
    if (!confirm(`¿Eliminar ${producto.nombre} de la venta?`)) {
        return;
    }

    productosVenta.splice(index, 1);
    actualizarLista();
    mostrarNotificacion('Producto eliminado', 'info');
}

/**
 * Actualizar lista de productos
 */
function actualizarLista() {
    const container = document.getElementById('productosAgregados');
    container.innerHTML = '';
    total = 0;

    if (productosVenta.length === 0) {
        container.innerHTML = `
            <div class="alert alert-info">
                <i class="bi bi-info-circle"></i> No hay productos agregados
            </div>
        `;
        document.getElementById('totalVenta').textContent = '0.00';
        return;
    }

    productosVenta.forEach((producto, index) => {
        total += producto.subtotal;

        const div = document.createElement('div');
        div.className = 'producto-item d-flex justify-content-between align-items-center animate__animated animate__fadeInUp';
        div.style.animationDelay = `${index * 0.1}s`;
        div.innerHTML = `
            <div class="flex-grow-1">
                <div class="d-flex align-items-center gap-2">
                    <i class="bi bi-box-seam text-primary"></i>
                    <strong>${producto.nombre}</strong>
                </div>
                <small class="text-muted">
                    ${producto.cantidad} × $${formatearNumero(producto.precio)} =
                    <span class="text-success fw-bold">$${formatearNumero(producto.subtotal)}</span>
                </small>
            </div>
            <button type="button" class="btn btn-outline-danger btn-sm" onclick="eliminarProducto(${index})">
                <i class="bi bi-trash"></i>
            </button>
        `;
        container.appendChild(div);
    });

    document.getElementById('totalVenta').textContent = formatearNumero(total);

    // Efecto en el total
    const totalElement = document.getElementById('totalVenta');
    totalElement.classList.add('animate__animated', 'animate__pulse');
    setTimeout(() => {
        totalElement.classList.remove('animate__animated', 'animate__pulse');
    }, 1000);
}

/**
 * Enviar formulario de venta
 */
document.getElementById('ventaForm')?.addEventListener('submit', function(e) {
    e.preventDefault();

    if (productosVenta.length === 0) {
        mostrarNotificacion('Debe agregar al menos un producto', 'warning');
        return;
    }

    const clienteInput = document.getElementById('cliente');
    if (!clienteInput.value.trim()) {
        mostrarNotificacion('Debe ingresar el nombre del cliente', 'warning');
        clienteInput.focus();
        return;
    }

    // Mostrar confirmación
    const confirmar = confirm(
        `¿Confirmar venta?\n\n` +
        `Cliente: ${clienteInput.value}\n` +
        `Productos: ${productosVenta.length}\n` +
        `Total: $${formatearNumero(total)}`
    );

    if (!confirmar) return;

    // Crear formulario y enviarlo
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = '/ventas/crear';

    const clienteField = document.createElement('input');
    clienteField.type = 'hidden';
    clienteField.name = 'cliente';
    clienteField.value = clienteInput.value;
    form.appendChild(clienteField);

    const obsField = document.createElement('input');
    obsField.type = 'hidden';
    obsField.name = 'observaciones';
    obsField.value = document.getElementById('observaciones').value;
    form.appendChild(obsField);

    productosVenta.forEach((detalle, index) => {
        const prodField = document.createElement('input');
        prodField.type = 'hidden';
        prodField.name = `detalles[${index}].productoId`;
        prodField.value = detalle.productoId;
        form.appendChild(prodField);

        const cantField = document.createElement('input');
        cantField.type = 'hidden';
        cantField.name = `detalles[${index}].cantidad`;
        cantField.value = detalle.cantidad;
        form.appendChild(cantField);
    });

    document.body.appendChild(form);

    // Mostrar loading
    mostrarLoading();

    form.submit();
});

// ========================================
// FUNCIONES AUXILIARES
// ========================================

/**
 * Formatear número con separadores
 */
function formatearNumero(numero) {
    return new Intl.NumberFormat('es-CO', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    }).format(numero);
}

/**
 * Mostrar notificación temporal
 */
function mostrarNotificacion(mensaje, tipo = 'info') {
    const colores = {
        success: '#10b981',
        danger: '#ef4444',
        warning: '#f59e0b',
        info: '#3b82f6'
    };

    // Crear notificación
    const notif = document.createElement('div');
    notif.className = `alert alert-${tipo} animate__animated animate__fadeInDown`;
    notif.style.position = 'fixed';
    notif.style.top = '80px';
    notif.style.right = '20px';
    notif.style.zIndex = '9999';
    notif.style.minWidth = '300px';
    notif.innerHTML = `<i class="bi bi-info-circle"></i> ${mensaje}`;

    document.body.appendChild(notif);

    // Remover después de 3 segundos
    setTimeout(() => {
        notif.classList.remove('animate__fadeInDown');
        notif.classList.add('animate__fadeOutUp');
        setTimeout(() => notif.remove(), 500);
    }, 3000);
}

/**
 * Mostrar indicador de carga
 */
function mostrarLoading() {
    const loading = document.createElement('div');
    loading.id = 'loadingOverlay';
    loading.style.cssText = `
        position: fixed;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(15, 15, 35, 0.9);
        display: flex;
        justify-content: center;
        align-items: center;
        z-index: 10000;
    `;
    loading.innerHTML = `
        <div class="text-center">
            <div class="spinner-border text-primary" role="status" style="width: 3rem; height: 3rem;">
                <span class="visually-hidden">Procesando...</span>
            </div>
            <p class="text-white mt-3">Procesando venta...</p>
        </div>
    `;

    document.body.appendChild(loading);
}

// ========================================
// INICIALIZACIÓN
// ========================================
document.addEventListener('DOMContentLoaded', function() {
    // Agregar producto con Enter
    const selectProducto = document.getElementById('selectProducto');
    const cantidadInput = document.getElementById('cantidad');

    if (cantidadInput) {
        cantidadInput.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                e.preventDefault();
                agregarProducto();
            }
        });
    }

    // Autoseleccionar cantidad al cambiar producto
    if (selectProducto) {
        selectProducto.addEventListener('change', function() {
            if (this.value) {
                cantidadInput.focus();
            }
        });
    }
});