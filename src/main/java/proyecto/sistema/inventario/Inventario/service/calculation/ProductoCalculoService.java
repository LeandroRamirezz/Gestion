package proyecto.sistema.inventario.Inventario.service.calculation;

import org.springframework.stereotype.Service;

@Service
public class ProductoCalculoService {

    public float calcularPrecioVentaPorPorcentaje(float precioCompra, float porcentaje) {
        if (precioCompra < 0) {
            throw new IllegalArgumentException("El precio de compra no puede ser negativo");
        }
        if (porcentaje < 0) {
            throw new IllegalArgumentException("El porcentaje no puede ser negativo");
        }

        return precioCompra * (1 + porcentaje / 100);
    }

    public float calcularPorcentajeGanancia(float precioCompra, float precioVenta) {
        if (precioCompra <= 0) {
            throw new IllegalArgumentException("El precio de compra debe ser mayor a 0");
        }

        if (precioVenta <= precioCompra) {
            return 0f;
        }

        return ((precioVenta - precioCompra) / precioCompra) * 100;
    }

    public float calcularGananciaPorUnidad(float precioCompra, float precioVenta) {
        return precioVenta - precioCompra;
    }

    public float calcularGananciaTotal(float precioCompra, float precioVenta, int cantidad) {
        return (precioVenta - precioCompra) * cantidad;
    }
}