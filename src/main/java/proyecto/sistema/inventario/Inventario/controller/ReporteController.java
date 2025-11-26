package proyecto.sistema.inventario.Inventario.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import proyecto.sistema.inventario.Inventario.dto.ReporteGeneralDTO;
import proyecto.sistema.inventario.Inventario.service.ReporteServices;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
@RequestMapping("/reportes")
@PreAuthorize("hasRole('ADMIN')")
public class ReporteController {

    @Autowired
    private ReporteServices reporteServices;

    // Vista principal de reportes
    @GetMapping
    public String vistaReportes() {
        return "reportes";
    }

    // ==================== REPORTES EN PANTALLA ====================

    @PostMapping("/generar")
    @ResponseBody
    public ResponseEntity<ReporteGeneralDTO> generarReporte(
            @RequestParam String periodo,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin) {

        try {
            LocalDateTime inicio;
            LocalDateTime fin = LocalDateTime.now();

            switch (periodo) {
                case "HOY":
                    inicio = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
                    break;
                case "SEMANA":
                    inicio = LocalDateTime.now().minusWeeks(1);
                    break;
                case "MES":
                    inicio = LocalDateTime.now().minusMonths(1);
                    break;
                case "ANO":
                    inicio = LocalDateTime.now().minusYears(1);
                    break;
                case "PERSONALIZADO":
                    if (fechaInicio == null || fechaFin == null) {
                        return ResponseEntity.badRequest().build();
                    }
                    inicio = LocalDate.parse(fechaInicio).atStartOfDay();
                    fin = LocalDate.parse(fechaFin).atTime(23, 59, 59);
                    break;
                default:
                    return ResponseEntity.badRequest().build();
            }

            ReporteGeneralDTO reporte = reporteServices.generarReporteGeneral(inicio, fin);
            return ResponseEntity.ok(reporte);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ==================== EXPORTAR PDFs ====================

    @PostMapping("/exportar/compras")
    public ResponseEntity<byte[]> exportarComprasPDF(
            @RequestParam String periodo,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin) {

        try {
            LocalDateTime inicio;
            LocalDateTime fin = LocalDateTime.now();

            inicio = calcularFechaInicio(periodo, fechaInicio);
            if (periodo.equals("PERSONALIZADO") && fechaFin != null) {
                fin = LocalDate.parse(fechaFin).atTime(23, 59, 59);
            }

            byte[] pdfBytes = reporteServices.generarPDFCompras(inicio, fin);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "reporte-compras.pdf");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/exportar/ventas")
    public ResponseEntity<byte[]> exportarVentasPDF(
            @RequestParam String periodo,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin) {

        try {
            LocalDateTime inicio;
            LocalDateTime fin = LocalDateTime.now();

            inicio = calcularFechaInicio(periodo, fechaInicio);
            if (periodo.equals("PERSONALIZADO") && fechaFin != null) {
                fin = LocalDate.parse(fechaFin).atTime(23, 59, 59);
            }

            byte[] pdfBytes = reporteServices.generarPDFVentas(inicio, fin);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "reporte-ventas.pdf");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/exportar/general")
    public ResponseEntity<byte[]> exportarGeneralPDF(
            @RequestParam String periodo,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin) {

        try {
            LocalDateTime inicio;
            LocalDateTime fin = LocalDateTime.now();

            inicio = calcularFechaInicio(periodo, fechaInicio);
            if (periodo.equals("PERSONALIZADO") && fechaFin != null) {
                fin = LocalDate.parse(fechaFin).atTime(23, 59, 59);
            }

            byte[] pdfBytes = reporteServices.generarPDFGeneral(inicio, fin);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "reporte-general.pdf");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ==================== MÉTODO AUXILIAR ====================

    private LocalDateTime calcularFechaInicio(String periodo, String fechaInicio) {
        switch (periodo) {
            case "HOY":
                return LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
            case "SEMANA":
                return LocalDateTime.now().minusWeeks(1);
            case "MES":
                return LocalDateTime.now().minusMonths(1);
            case "ANO":
                return LocalDateTime.now().minusYears(1);
            case "PERSONALIZADO":
                if (fechaInicio != null) {
                    return LocalDate.parse(fechaInicio).atStartOfDay();
                }
            default:
                return LocalDateTime.now().minusMonths(1);
        }
    }
}