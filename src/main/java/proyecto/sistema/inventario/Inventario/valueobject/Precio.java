package proyecto.sistema.inventario.Inventario.valueobject;

import proyecto.sistema.inventario.Inventario.exception.PrecioInvalidoException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Precio {
    private final BigDecimal valor;

    private Precio(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new PrecioInvalidoException("El precio no puede ser negativo");
        }
        this.valor = valor.setScale(2, RoundingMode.HALF_UP);
    }

    public static Precio de(double valor) {
        return new Precio(BigDecimal.valueOf(valor));
    }

    public static Precio de(BigDecimal valor) {
        return new Precio(valor);
    }

    public static Precio cero() {
        return new Precio(BigDecimal.ZERO);
    }

    public Precio sumar(Precio otro) {
        return new Precio(this.valor.add(otro.valor));
    }

    public Precio restar(Precio otro) {
        BigDecimal resultado = this.valor.subtract(otro.valor);
        if (resultado.compareTo(BigDecimal.ZERO) < 0) {
            throw new PrecioInvalidoException("El resultado no puede ser negativo");
        }
        return new Precio(resultado);
    }

    public Precio multiplicar(int cantidad) {
        return new Precio(this.valor.multiply(BigDecimal.valueOf(cantidad)));
    }

    public Precio multiplicar(double factor) {
        return new Precio(this.valor.multiply(BigDecimal.valueOf(factor)));
    }

    public Precio dividir(int divisor) {
        if (divisor == 0) {
            throw new ArithmeticException("No se puede dividir por cero");
        }
        return new Precio(this.valor.divide(BigDecimal.valueOf(divisor), RoundingMode.HALF_UP));
    }

    public boolean esMayorQue(Precio otro) {
        return this.valor.compareTo(otro.valor) > 0;
    }

    public boolean esMenorQue(Precio otro) {
        return this.valor.compareTo(otro.valor) < 0;
    }

    public boolean esIgualA(Precio otro) {
        return this.valor.compareTo(otro.valor) == 0;
    }

    public boolean esMayorOIgualQue(Precio otro) {
        return this.valor.compareTo(otro.valor) >= 0;
    }

    public double getValorDouble() {
        return valor.doubleValue();
    }

    public float getValorFloat() {
        return valor.floatValue();
    }

    public BigDecimal getValor() {
        return valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Precio)) return false;
        Precio precio = (Precio) o;
        return valor.equals(precio.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }

    @Override
    public String toString() {
        return String.format("$%.2f", valor.doubleValue());
    }
}