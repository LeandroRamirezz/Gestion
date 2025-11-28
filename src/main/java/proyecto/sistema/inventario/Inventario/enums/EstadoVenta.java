package proyecto.sistema.inventario.Inventario.enums;

public enum EstadoVenta {
    COMPLETADA("Completada", "success"),
    CANCELADA("Cancelada", "danger");

    private final String descripcion;
    private final String colorBadge;

    EstadoVenta(String descripcion, String colorBadge) {
        this.descripcion = descripcion;
        this.colorBadge = colorBadge;
    }

    public String getDescripcion() { return descripcion; }
    public String getColorBadge() { return colorBadge; }

    public boolean esCompletada() {
        return this == COMPLETADA;
    }

    public boolean esCancelada() {
        return this == CANCELADA;
    }

    public boolean puedeCancelarse() {
        return this == COMPLETADA;
    }

    public static EstadoVenta fromString(String estado) {
        for (EstadoVenta e : EstadoVenta.values()) {
            if (e.name().equalsIgnoreCase(estado)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de venta inválido: " + estado);
    }
}