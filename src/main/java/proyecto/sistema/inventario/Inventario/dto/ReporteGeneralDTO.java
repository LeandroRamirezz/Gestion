// ReporteGeneralDTO.java
package proyecto.sistema.inventario.Inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReporteGeneralDTO {
    private ReporteComprasDTO compras;
    private ReporteVentasDTO ventas;
    private double utilidadBruta;
    private double margenUtilidad;
}