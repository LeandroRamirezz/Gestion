// CompraRequest.java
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
public class CompraRequest {
    private int proveedorId;
    private String numeroFactura;
    private String observaciones;
    private List<DetalleCompraRequest> detalles = new ArrayList<>();
}



