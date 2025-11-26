package proyecto.sistema.inventario.Inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleCompraRequest {
    private int productoId;
    private int cantidad;
    private double precioUnitario;
}
