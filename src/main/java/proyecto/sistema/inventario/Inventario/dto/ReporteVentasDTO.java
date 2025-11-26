
// ReporteVentasDTO.java
package proyecto.sistema.inventario.Inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReporteVentasDTO {
    private long totalVentas;
    private double montoTotal;
    private long ventasCompletadas;
    private long ventasCanceladas;
    private double promedioVenta;
}

