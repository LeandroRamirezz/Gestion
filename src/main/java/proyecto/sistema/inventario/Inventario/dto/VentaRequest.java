// VentaRequest.java
package proyecto.sistema.inventario.Inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VentaRequest {
    private String cliente;
    private String observaciones;
    private List<DetalleVentaRequest> detalles = new ArrayList<>();
}
