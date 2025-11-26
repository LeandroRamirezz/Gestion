package proyecto.sistema.inventario.Inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReporteComprasDTO {
    private long totalCompras;
    private double montoTotal;
    private long comprasPendientes;
    private long comprasRecibidas;
    private double promedioCompra;
}
