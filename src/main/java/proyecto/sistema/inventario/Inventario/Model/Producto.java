// src/main/java/proyecto/sistema/inventario/Inventario/Model/Producto.java
package proyecto.sistema.inventario.Inventario.Model;

import jakarta.persistence.*;
import proyecto.sistema.inventario.Inventario.exception.PrecioInvalidoException;
import proyecto.sistema.inventario.Inventario.exception.StockInsuficienteException;

@Entity
@Table(name = "producto")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "descripcion", length = 50)
    private String descripcion;

    @Column(name = "stock", nullable = false)
    private int stock;

    @Column(name = "precioCompra", nullable = false)
    private float precioCompra;

    @Column(name = "precioVenta", nullable = false)
    private float precioVenta;

    @Column(name = "porcentajeGanancia", nullable = false)
    private float porcentajeGanancia = 30.0f;

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;

    // Constructor por defecto
    public Producto() {}

    // Constructor con validación
    public Producto(String nombre, String descripcion, int stock,
                    float precioCompra, float porcentajeGanancia,
                    Categoria categoria, Proveedor proveedor) {
        this.setNombre(nombre);
        this.setDescripcion(descripcion);
        this.setStock(stock);
        this.setPrecioCompra(precioCompra);
        this.setPorcentajeGanancia(porcentajeGanancia);
        this.setCategoria(categoria);
        this.setProveedor(proveedor);
        this.calcularPrecioVentaPorPorcentaje();
    }

    // Getters
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public int getStock() { return stock; }
    public float getPrecioCompra() { return precioCompra; }
    public float getPrecioVenta() { return precioVenta; }
    public float getPorcentajeGanancia() { return porcentajeGanancia; }
    public Categoria getCategoria() { return categoria; }
    public Proveedor getProveedor() { return proveedor; }

    // Setters con validación
    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (nombre.length() > 50) {
            throw new IllegalArgumentException("El nombre no puede exceder 50 caracteres");
        }
        this.nombre = nombre.trim();
    }

    public void setDescripcion(String descripcion) {
        if (descripcion != null && descripcion.length() > 50) {
            throw new IllegalArgumentException("La descripción no puede exceder 50 caracteres");
        }
        this.descripcion = descripcion != null ? descripcion.trim() : null;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.stock = stock;
    }

    public void setPrecioCompra(float precioCompra) {
        if (precioCompra < 0) {
            throw new PrecioInvalidoException("El precio de compra no puede ser negativo");
        }
        this.precioCompra = precioCompra;
    }

    public void setPrecioVenta(float precioVenta) {
        if (precioVenta < 0) {
            throw new PrecioInvalidoException("El precio de venta no puede ser negativo");
        }
        if (this.precioCompra > 0 && precioVenta < this.precioCompra) {
            throw new PrecioInvalidoException(
                    String.format("El precio de venta (%.2f) no puede ser menor al precio de compra (%.2f)",
                            precioVenta, this.precioCompra)
            );
        }
        this.precioVenta = precioVenta;
        if (this.precioCompra > 0) {
            calcularPorcentajeGanancia();
        }
    }

    public void setPorcentajeGanancia(float porcentajeGanancia) {
        if (porcentajeGanancia < 0) {
            throw new IllegalArgumentException("El porcentaje de ganancia no puede ser negativo");
        }
        this.porcentajeGanancia = porcentajeGanancia;
    }

    public void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("La categoría no puede ser nula");
        }
        this.categoria = categoria;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("El proveedor no puede ser nulo");
        }
        this.proveedor = proveedor;
    }

    // Métodos de negocio
    public void calcularPrecioVentaPorPorcentaje() {
        if (precioCompra > 0 && porcentajeGanancia >= 0) {
            this.precioVenta = precioCompra * (1 + (porcentajeGanancia / 100));
        }
    }

    public void calcularPorcentajeGanancia() {
        if (precioCompra > 0 && precioVenta > precioCompra) {
            this.porcentajeGanancia = ((precioVenta - precioCompra) / precioCompra) * 100;
        } else if (precioVenta <= precioCompra) {
            this.porcentajeGanancia = 0;
        }
    }

    public void actualizarPrecioVentaSiNecesario(float nuevoPrecioCompra) {
        if (nuevoPrecioCompra > this.precioCompra) {
            this.precioCompra = nuevoPrecioCompra;
            calcularPrecioVentaPorPorcentaje();
        }
    }

    public boolean validarPrecioVenta() {
        return this.precioVenta >= this.precioCompra;
    }

    public float obtenerGananciaPorUnidad() {
        return this.precioVenta - this.precioCompra;
    }

    public void reducirStock(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
        if (this.stock < cantidad) {
            throw new StockInsuficienteException(this.stock, cantidad);
        }
        this.stock -= cantidad;
    }

    // CAMBIO 6: Actualizar método incrementarStock
    public void incrementarStock(int cantidad) { // <-- cantidad ya era int, está bien
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
        this.stock += cantidad; // Ahora suma int con int
    }

    public boolean tieneStockSuficiente(int cantidadRequerida) {
        return this.stock >= cantidadRequerida;
    }

    @Override
    public String toString() {
        return String.format("Producto{id=%d, nombre='%s', stock=%.2f, precioVenta=%.2f}",
                id, nombre, stock, precioVenta);
    }
}