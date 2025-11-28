package proyecto.sistema.inventario.Inventario.enums;

public enum EstadoCompra {
    PENDIENTE("Pendiente", "warning"),
    RECIBIDA("Recibida", "success"),
    CANCELADA("Cancelada", "danger");

    private final String descripcion;
    private final String colorBadge;

    EstadoCompra(String descripcion, String colorBadge) {
        this.descripcion = descripcion;
        this.colorBadge = colorBadge;
    }

    public String getDescripcion() { return descripcion; }
    public String getColorBadge() { return colorBadge; }

    public boolean esPendiente() {
        return this == PENDIENTE;
    }

    public boolean esRecibida() {
        return this == RECIBIDA;
    }

    public boolean esCancelada() {
        return this == CANCELADA;
    }

    public boolean puedeSerRecibida() {
        return this == PENDIENTE;
    }

    public boolean puedeSerCancelada() {
        return this == PENDIENTE;
    }

    public static EstadoCompra fromString(String estado) {
        for (EstadoCompra e : EstadoCompra.values()) {
            if (e.name().equalsIgnoreCase(estado)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de compra inválido: " + estado);
    }
}