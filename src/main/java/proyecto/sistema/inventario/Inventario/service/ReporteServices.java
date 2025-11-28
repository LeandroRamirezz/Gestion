package proyecto.sistema.inventario.Inventario.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import proyecto.sistema.inventario.Inventario.Model.Compra;
import proyecto.sistema.inventario.Inventario.Model.Venta;
import proyecto.sistema.inventario.Inventario.Repository.*;
import proyecto.sistema.inventario.Inventario.dto.*;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReporteServices {

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DetalleCompraRepository detalleCompraRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;


    public ReporteComprasDTO generarReporteCompras(LocalDateTime inicio, LocalDateTime fin) {
        List<Compra> compras = compraRepository.findByFechaBetween(inicio, fin, null).getContent();

        long totalCompras = compras.size();

        // CORRECCIÓN ROBUSTA: Convertir a String e ignorar mayúsculas/minúsculas
        double montoTotal = compras.stream()
                .filter(c -> c.getEstado() != null && "RECIBIDA".equalsIgnoreCase(c.getEstado().toString()))
                .mapToDouble(Compra::getTotal)
                .sum();

        long pendientes = compras.stream()
                .filter(c -> c.getEstado() != null && "PENDIENTE".equalsIgnoreCase(c.getEstado().toString()))
                .count();

        long recibidas = compras.stream()
                .filter(c -> c.getEstado() != null && "RECIBIDA".equalsIgnoreCase(c.getEstado().toString()))
                .count();

        double promedio = recibidas > 0 ? montoTotal / recibidas : 0;

        return new ReporteComprasDTO(totalCompras, montoTotal, pendientes, recibidas, promedio);
    }

    public ReporteVentasDTO generarReporteVentas(LocalDateTime inicio, LocalDateTime fin) {
        List<Venta> ventas = ventaRepository.findByFechaBetween(inicio, fin, null).getContent();

        long totalVentas = ventas.size();

        // CORRECCIÓN ROBUSTA: Funciona tanto si es Enum como si es String
        double montoTotal = ventas.stream()
                .filter(v -> v.getEstado() != null && "COMPLETADA".equalsIgnoreCase(v.getEstado().toString()))
                .mapToDouble(Venta::getTotal)
                .sum();

        long completadas = ventas.stream()
                .filter(v -> v.getEstado() != null && "COMPLETADA".equalsIgnoreCase(v.getEstado().toString()))
                .count();

        long canceladas = ventas.stream()
                .filter(v -> v.getEstado() != null && "CANCELADA".equalsIgnoreCase(v.getEstado().toString()))
                .count();

        double promedio = completadas > 0 ? montoTotal / completadas : 0;

        return new ReporteVentasDTO(totalVentas, montoTotal, completadas, canceladas, promedio);
    }

    public ReporteGeneralDTO generarReporteGeneral(LocalDateTime inicio, LocalDateTime fin) {
        ReporteComprasDTO compras = generarReporteCompras(inicio, fin);
        ReporteVentasDTO ventas = generarReporteVentas(inicio, fin);

        double utilidadBruta = ventas.getMontoTotal() - compras.getMontoTotal();
        double margenUtilidad = ventas.getMontoTotal() > 0
                ? (utilidadBruta / ventas.getMontoTotal()) * 100
                : 0;

        return new ReporteGeneralDTO(compras, ventas, utilidadBruta, margenUtilidad);
    }

    // ==================== GENERACIÓN DE PDFs ====================

    public byte[] generarPDFCompras(LocalDateTime inicio, LocalDateTime fin) throws Exception {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, baos);

        document.open();

        // Título
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("REPORTE DE COMPRAS", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        // Período
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 10);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        Paragraph period = new Paragraph(
                "Período: " + inicio.format(formatter) + " - " + fin.format(formatter),
                normalFont
        );
        period.setAlignment(Element.ALIGN_CENTER);
        document.add(period);
        document.add(new Paragraph("\n"));

        // Tabla de compras
        List<Compra> compras = compraRepository.findByFechaBetween(inicio, fin, null).getContent();

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1, 2, 2, 2, 2, 2});

        // Headers
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        addTableHeader(table, new String[]{"ID", "Fecha", "Proveedor", "Total", "Estado", "Usuario"}, headerFont);

        // Datos
        Font cellFont = new Font(Font.FontFamily.HELVETICA, 9);
        double totalGeneral = 0;

        for (Compra compra : compras) {
            addTableCell(table, String.valueOf(compra.getId()), cellFont);
            addTableCell(table, compra.getFecha().format(formatter), cellFont);
            addTableCell(table, compra.getProveedor().getNombre(), cellFont);
            addTableCell(table, String.format("$%.2f", compra.getTotal()), cellFont);
            addTableCell(table, compra.getEstado() != null ? compra.getEstado().toString() : "N/A", cellFont);
            addTableCell(table, compra.getUsuario().getNombre(), cellFont);

            // Suma robusta para el total del PDF
            if (compra.getEstado() != null && "RECIBIDA".equalsIgnoreCase(compra.getEstado().toString())) {
                totalGeneral += compra.getTotal();
            }
        }

        document.add(table);

        // Total
        document.add(new Paragraph("\n"));
        Font totalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        Paragraph totalParagraph = new Paragraph(
                "TOTAL COMPRAS RECIBIDAS: $" + String.format("%.2f", totalGeneral),
                totalFont
        );
        totalParagraph.setAlignment(Element.ALIGN_RIGHT);
        document.add(totalParagraph);

        document.close();
        return baos.toByteArray();
    }

    public byte[] generarPDFVentas(LocalDateTime inicio, LocalDateTime fin) throws Exception {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, baos);

        document.open();

        // Título
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("REPORTE DE VENTAS", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        // Período
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 10);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        Paragraph period = new Paragraph(
                "Período: " + inicio.format(formatter) + " - " + fin.format(formatter),
                normalFont
        );
        period.setAlignment(Element.ALIGN_CENTER);
        document.add(period);
        document.add(new Paragraph("\n"));

        // Tabla de ventas
        List<Venta> ventas = ventaRepository.findByFechaBetween(inicio, fin, null).getContent();

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1, 2, 2, 2, 2, 2});

        // Headers
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        addTableHeader(table, new String[]{"ID", "Fecha", "Cliente", "Total", "Estado", "Usuario"}, headerFont);

        // Datos
        Font cellFont = new Font(Font.FontFamily.HELVETICA, 9);
        double totalGeneral = 0;

        for (Venta venta : ventas) {
            addTableCell(table, String.valueOf(venta.getId()), cellFont);
            addTableCell(table, venta.getFecha().format(formatter), cellFont);
            addTableCell(table, venta.getCliente(), cellFont);
            addTableCell(table, String.format("$%.2f", venta.getTotal()), cellFont);
            addTableCell(table, venta.getEstado() != null ? venta.getEstado().toString() : "N/A", cellFont);
            addTableCell(table, venta.getUsuario().getNombre(), cellFont);

            // Suma robusta para el total del PDF
            if (venta.getEstado() != null && "COMPLETADA".equalsIgnoreCase(venta.getEstado().toString())) {
                totalGeneral += venta.getTotal();
            }
        }

        document.add(table);

        // Total
        document.add(new Paragraph("\n"));
        Font totalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        Paragraph totalParagraph = new Paragraph(
                "TOTAL VENTAS COMPLETADAS: $" + String.format("%.2f", totalGeneral),
                totalFont
        );
        totalParagraph.setAlignment(Element.ALIGN_RIGHT);
        document.add(totalParagraph);

        document.close();
        return baos.toByteArray();
    }

    public byte[] generarPDFGeneral(LocalDateTime inicio, LocalDateTime fin) throws Exception {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, baos);

        document.open();

        // Título
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("REPORTE GENERAL - COMPRAS Y VENTAS", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 10);
        Paragraph period = new Paragraph(
                "Período: " + inicio.format(formatter) + " - " + fin.format(formatter),
                normalFont
        );
        period.setAlignment(Element.ALIGN_CENTER);
        document.add(period);
        document.add(new Paragraph("\n"));

        // Obtener datos
        ReporteGeneralDTO reporte = generarReporteGeneral(inicio, fin);

        // Tabla resumen
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);

        Font headerFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);
        Font cellFont = new Font(Font.FontFamily.HELVETICA, 10);

        addTableHeader(table, new String[]{"Concepto", "Compras", "Ventas"}, headerFont);

        addTableCell(table, "Total Operaciones", cellFont);
        addTableCell(table, String.valueOf(reporte.getCompras().getTotalCompras()), cellFont);
        addTableCell(table, String.valueOf(reporte.getVentas().getTotalVentas()), cellFont);

        addTableCell(table, "Monto Total", cellFont);
        addTableCell(table, String.format("$%.2f", reporte.getCompras().getMontoTotal()), cellFont);
        addTableCell(table, String.format("$%.2f", reporte.getVentas().getMontoTotal()), cellFont);

        addTableCell(table, "Promedio", cellFont);
        addTableCell(table, String.format("$%.2f", reporte.getCompras().getPromedioCompra()), cellFont);
        addTableCell(table, String.format("$%.2f", reporte.getVentas().getPromedioVenta()), cellFont);

        document.add(table);

        // Utilidad
        document.add(new Paragraph("\n"));
        Font totalFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);

        Paragraph utilidad = new Paragraph(
                "UTILIDAD BRUTA: $" + String.format("%.2f", reporte.getUtilidadBruta()),
                totalFont
        );
        utilidad.setAlignment(Element.ALIGN_CENTER);
        document.add(utilidad);

        Paragraph margen = new Paragraph(
                "MARGEN DE UTILIDAD: " + String.format("%.2f%%", reporte.getMargenUtilidad()),
                totalFont
        );
        margen.setAlignment(Element.ALIGN_CENTER);
        document.add(margen);

        document.close();
        return baos.toByteArray();
    }

    // ==================== MÉTODOS AUXILIARES ====================

    private void addTableHeader(PdfPTable table, String[] headers, Font font) {
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, font));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            table.addCell(cell);
        }
    }

    private void addTableCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        table.addCell(cell);
    }
}