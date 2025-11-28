package proyecto.sistema.inventario.Inventario.exception;

public class EntityNotFoundException extends InventarioException {
    public EntityNotFoundException(String entidad, Integer id) {
        super(String.format("%s con ID %d no encontrado", entidad, id));
    }

    public EntityNotFoundException(String mensaje) {
        super(mensaje);
    }
}