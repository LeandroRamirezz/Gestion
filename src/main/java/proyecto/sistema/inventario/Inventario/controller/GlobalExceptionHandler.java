package proyecto.sistema.inventario.Inventario.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import proyecto.sistema.inventario.Inventario.exception.*;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    public String handleValidationException(ValidationException ex,
                                            RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "❌ " + ex.getMessage());
        return "redirect:/home";
    }

    @ExceptionHandler(StockInsuficienteException.class)
    public String handleStockInsuficiente(StockInsuficienteException ex,
                                          RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error",
                String.format("⚠️ Stock insuficiente. Disponible: %.2f, Requerido: %d",
                        ex.getStockDisponible(), ex.getStockRequerido()));
        return "redirect:/productos";
    }

    @ExceptionHandler(PrecioInvalidoException.class)
    public String handlePrecioInvalido(PrecioInvalidoException ex,
                                       RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "❌ " + ex.getMessage());
        return "redirect:/productos";
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public String handleEntityNotFound(EntityNotFoundException ex,
                                       RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "❌ " + ex.getMessage());
        return "redirect:/home";
    }

    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalState(IllegalStateException ex,
                                     RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "⚠️ " + ex.getMessage());
        return "redirect:/home";
    }

    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex,
                                         RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error",
                "❌ Error inesperado: " + ex.getMessage());
        return "redirect:/home";
    }
}