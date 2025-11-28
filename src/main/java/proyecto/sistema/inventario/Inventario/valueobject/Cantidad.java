// src/main/java/proyecto/sistema/inventario/Inventario/valueobject/Cantidad.java
package proyecto.sistema.inventario.Inventario.valueobject;

import proyecto.sistema.inventario.Inventario.exception.StockInsuficienteException;
import java.util.Objects;

public final class Cantidad {
    private final int valor;

    private Cantidad(int valor) {
        if (valor < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
        this.valor = valor;
    }

    public static Cantidad de(int valor) {
        return new Cantidad(valor);
    }

    public static Cantidad cero() {
        return new Cantidad(0);
    }

    public Cantidad sumar(Cantidad otra) {
        return new Cantidad(this.valor + otra.valor);
    }

    public Cantidad restar(Cantidad otra) {
        int resultado = this.valor - otra.valor;
        if (resultado < 0) {
            throw new StockInsuficienteException(this.valor, otra.valor);
        }
        return new Cantidad(resultado);
    }

    public Cantidad multiplicar(int factor) {
        return new Cantidad(this.valor * factor);
    }

    public boolean esSuficiente(Cantidad requerida) {
        return this.valor >= requerida.valor;
    }

    public boolean esMayorQue(Cantidad otra) {
        return this.valor > otra.valor;
    }

    public boolean esCero() {
        return this.valor == 0;
    }

    public int getValor() {
        return valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cantidad)) return false;
        Cantidad cantidad = (Cantidad) o;
        return valor == cantidad.valor;
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }

    @Override
    public String toString() {
        return String.valueOf(valor);
    }
}