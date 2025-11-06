package rutasDelInca.lugares.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import rutasDelInca.lugares.model.Reserva;
import rutasDelInca.lugares.model.EstadoPago;
import rutasDelInca.lugares.repository.ReservaRepository;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import rutasDelInca.lugares.service.ReservaService;

@RestController
@RequestMapping("/comprobantes")
@CrossOrigin(origins = "http://localhost:4200")
public class ReservaComprobanteController {

    private final ReservaRepository reservaRepository;
    private final ReservaService reservaService;

    private static final BaseColor COLOR_PRINCIPAL = new BaseColor(250, 126, 49);
    private static final BaseColor COLOR_TEXTO = new BaseColor(26, 43, 73);
    private static final BaseColor COLOR_SECUNDARIO = new BaseColor(31, 156, 60);
    private static final BaseColor COLOR_FONDO_SUAVE = new BaseColor(248, 249, 250);

    // CONSTRUCTOR ACTUALIZADO
    public ReservaComprobanteController(ReservaRepository reservaRepository, ReservaService reservaService) {
        this.reservaRepository = reservaRepository;
        this.reservaService = reservaService;
    }

    // ✅ ENDPOINT PRINCIPAL DE VERIFICACIÓN
    @GetMapping("/verificar/{codigoTransaccion}")
    public ResponseEntity<?> verificarComprobante(@PathVariable String codigoTransaccion) {
        try {
            Optional<Reserva> reservaOpt = reservaRepository.findByCodigoTransaccion(codigoTransaccion);

            if (reservaOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new VerificacionResponse(false, "Comprobante no encontrado", null));
            }

            Reserva reserva = reservaOpt.get();

            // Verificar que la reserva esté pagada
            if (reserva.getEstadoPago() != EstadoPago.PAGADO) {
                return ResponseEntity.ok()
                        .body(new VerificacionResponse(false, "Reserva pendiente de pago", reserva));
            }

            // Comprobante válido
            return ResponseEntity.ok()
                    .body(new VerificacionResponse(true, "Comprobante válido y verificado", reserva));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new VerificacionResponse(false, "Error en la verificación: " + e.getMessage(), null));
        }
    }

    // ✅ ENDPOINT ALTERNATIVO PARA BÚSQUEDA
    @GetMapping("/buscar")
    public ResponseEntity<?> buscarComprobante(@RequestParam String codigo) {
        try {
            Optional<Reserva> reservaOpt = reservaRepository.findByCodigoTransaccion(codigo);

            if (reservaOpt.isPresent()) {
                Reserva reserva = reservaOpt.get();
                Map<String, Object> response = new HashMap<>();
                response.put("encontrado", true);
                response.put("valido", reserva.getEstadoPago() == EstadoPago.PAGADO);
                response.put("reserva", reserva);
                response.put("estado", reserva.getEstadoPago().name());
                response.put("mensaje", reserva.getEstadoPago() == EstadoPago.PAGADO ?
                        "Comprobante válido" : "Reserva pendiente de pago");
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("encontrado", false);
                response.put("valido", false);
                response.put("mensaje", "No se encontró el comprobante");
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", true);
            response.put("mensaje", "Error en la búsqueda: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ✅ CLASE INTERNA PARA RESPUESTA DE VERIFICACIÓN
    public static class VerificacionResponse {
        private boolean valido;
        private String mensaje;
        private Reserva reserva;

        public VerificacionResponse() {
        }

        public VerificacionResponse(boolean valido, String mensaje, Reserva reserva) {
            this.valido = valido;
            this.mensaje = mensaje;
            this.reserva = reserva;
        }

        // Getters y Setters
        public boolean isValido() { return valido; }
        public void setValido(boolean valido) { this.valido = valido; }

        public String getMensaje() { return mensaje; }
        public void setMensaje(String mensaje) { this.mensaje = mensaje; }

        public Reserva getReserva() { return reserva; }
        public void setReserva(Reserva reserva) { this.reserva = reserva; }
    }

    // 🎫 MÉTODO EXISTENTE GENERAR PDF (MODIFICADO EL QR)
    @GetMapping("/reserva/{id_reserva}")
    public ResponseEntity<ByteArrayResource> generarComprobantePdf(@PathVariable Long id_reserva) {
        Reserva reserva = reservaRepository.findById(id_reserva)
                .orElseThrow(() -> new RuntimeException("No se encontró la reserva con ID: " + id_reserva));

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document documento = new Document(PageSize.A4, 20, 20, 20, 20);
            PdfWriter.getInstance(documento, out);
            documento.open();

            BaseFont baseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);

            Font fontTituloPrincipal = new Font(baseFont, 16, Font.BOLD, BaseColor.WHITE);
            Font fontSubtitulo = new Font(baseFont, 12, Font.BOLD, COLOR_TEXTO);
            Font fontNormal = new Font(baseFont, 10, Font.NORMAL, COLOR_TEXTO);
            Font fontNormalBold = new Font(baseFont, 10, Font.BOLD, COLOR_TEXTO);
            Font fontPequeño = new Font(baseFont, 8, Font.NORMAL, BaseColor.GRAY);

            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{1, 1.5f});
            headerTable.setSpacingAfter(10f);

            PdfPCell logoCell;
            try {
                ClassPathResource logoResource = new ClassPathResource("imagenes/logoRutasDelInca.png");
                InputStream logoStream = logoResource.getInputStream();
                Image logo = Image.getInstance(logoStream.readAllBytes());
                logo.scaleToFit(120, 90);
                logo.setAlignment(Element.ALIGN_LEFT);
                logoCell = new PdfPCell(logo);
                logoStream.close();
            } catch (Exception e) {
                logoCell = new PdfPCell(new Paragraph("RUTAS DEL INCA",
                        new Font(baseFont, 14, Font.BOLD, COLOR_PRINCIPAL)));
            }

            logoCell.setBorder(Rectangle.NO_BORDER);
            logoCell.setHorizontalAlignment(Element.ALIGN_LEFT);
            logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            logoCell.setPadding(5);
            headerTable.addCell(logoCell);

            PdfPCell empresaCell = new PdfPCell();
            empresaCell.setBorder(Rectangle.NO_BORDER);
            empresaCell.setPadding(5);
            empresaCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

            Paragraph empresaInfo = new Paragraph();
            empresaInfo.setAlignment(Element.ALIGN_RIGHT);
            empresaInfo.add(new Chunk("Rutas del Inca S.A.C.\n",
                    new Font(baseFont, 12, Font.BOLD, COLOR_PRINCIPAL)));
            empresaInfo.add(new Chunk("Lima, Perú\n", fontNormal));
            empresaInfo.add(new Chunk("RUC: 20123456789\n", fontNormalBold));
            empresaInfo.add(new Chunk("+51 984 123 456 | info@rutasdelinca.com\n", fontPequeño));

            empresaCell.addElement(empresaInfo);
            headerTable.addCell(empresaCell);
            documento.add(headerTable);

            PdfPCell tituloCell = new PdfPCell(new Paragraph("COMPROBANTE DE RESERVA", fontTituloPrincipal));
            tituloCell.setBackgroundColor(COLOR_PRINCIPAL);
            tituloCell.setBorder(Rectangle.NO_BORDER);
            tituloCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            tituloCell.setPadding(6);

            PdfPTable tituloTable = new PdfPTable(1);
            tituloTable.setWidthPercentage(100);
            tituloTable.setSpacingAfter(8f);
            tituloTable.addCell(tituloCell);
            documento.add(tituloTable);

            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1, 1});
            infoTable.setSpacingAfter(10f);

            addInfoCellCompacta(infoTable, "Código:", reserva.getCodigoTransaccion(), fontNormalBold, fontNormal);
            addInfoCellCompacta(infoTable, "Emisión:",
                    java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    fontNormalBold, fontNormal);
            addInfoCellCompacta(infoTable, "Reserva:",
                    reserva.getFechaReserva().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    fontNormalBold, fontNormal);
            addInfoCellCompacta(infoTable, "Lugar a visitar:", reserva.getNombreLugar(), fontNormalBold, fontNormal);

            String idiomaTour = reserva.getIdiomaTour() != null
                    ? formatEnumName(reserva.getIdiomaTour().name())
                    : "No especificado";
            addInfoCellCompacta(infoTable, "Idioma del guía:", idiomaTour, fontNormalBold, fontNormal);
            documento.add(infoTable);

            Paragraph detalleTitle = new Paragraph("DETALLE DE LA RESERVA", fontSubtitulo);
            detalleTitle.setSpacingBefore(8f);
            detalleTitle.setSpacingAfter(5f);
            detalleTitle.setAlignment(Element.ALIGN_CENTER);
            documento.add(detalleTitle);

            PdfPTable detalleTable = new PdfPTable(5);
            detalleTable.setWidthPercentage(100);
            detalleTable.setWidths(new float[]{0.6f, 2.5f, 1f, 1.2f, 1.4f});
            detalleTable.setSpacingAfter(10f);

            addTableHeaderCompacta(detalleTable, "ITEM", fontNormalBold);
            addTableHeaderCompacta(detalleTable, "DESCRIPCIÓN", fontNormalBold);
            addTableHeaderCompacta(detalleTable, "CANTIDAD", fontNormalBold);
            addTableHeaderCompacta(detalleTable, "P. UNITARIO", fontNormalBold);
            addTableHeaderCompacta(detalleTable, "IMPORTE", fontNormalBold);

            double precioAdulto = reserva.getLugar().getPrecio();
            double precioNino = precioAdulto;
            double subtotalAdultos = reserva.getCantidadAdultos() * precioAdulto;
            double subtotalNinos = reserva.getCantidadNinos() * precioNino;
            double total = subtotalAdultos + subtotalNinos;

            addTableCellCompacta(detalleTable, "1", fontNormal);
            addTableCellCompacta(detalleTable, "Adultos - " + reserva.getNombreLugar(), Element.ALIGN_LEFT, fontNormal);
            addTableCellCompacta(detalleTable, String.valueOf(reserva.getCantidadAdultos()), fontNormal);
            addTableCellCompacta(detalleTable, "S/ " + String.format("%.2f", precioAdulto), fontNormal);
            addTableCellCompacta(detalleTable, "S/ " + String.format("%.2f", subtotalAdultos), fontNormal);

            if (reserva.getCantidadNinos() > 0) {
                addTableCellCompacta(detalleTable, "2", fontNormal);
                addTableCellCompacta(detalleTable, "Niños - " + reserva.getNombreLugar(), Element.ALIGN_LEFT, fontNormal);
                addTableCellCompacta(detalleTable, String.valueOf(reserva.getCantidadNinos()), fontNormal);
                addTableCellCompacta(detalleTable, "S/ " + String.format("%.2f", precioNino), fontNormal);
                addTableCellCompacta(detalleTable, "S/ " + String.format("%.2f", subtotalNinos), fontNormal);
            }

            documento.add(detalleTable);

            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(40);
            totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.setWidths(new float[]{1.2f, 1.2f});
            totalTable.setSpacingBefore(8f);
            totalTable.setSpacingAfter(15f);

            addTotalCellDerecha(totalTable, "Subtotal:", "S/ " + String.format("%.2f", total), fontNormalBold, fontNormal);

            PdfPCell totalLabel = new PdfPCell(new Paragraph("TOTAL:",
                    new Font(baseFont, 12, Font.BOLD, COLOR_TEXTO)));
            totalLabel.setBackgroundColor(COLOR_FONDO_SUAVE);
            totalLabel.setBorder(Rectangle.TOP | Rectangle.BOTTOM);
            totalLabel.setBorderColor(COLOR_SECUNDARIO);
            totalLabel.setPadding(8);
            totalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.addCell(totalLabel);

            PdfPCell totalValue = new PdfPCell(new Paragraph("S/ " + String.format("%.2f", total),
                    new Font(baseFont, 12, Font.BOLD, COLOR_SECUNDARIO)));
            totalValue.setBackgroundColor(COLOR_FONDO_SUAVE);
            totalValue.setBorder(Rectangle.TOP | Rectangle.BOTTOM);
            totalValue.setBorderColor(COLOR_SECUNDARIO);
            totalValue.setPadding(8);
            totalValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.addCell(totalValue);
            documento.add(totalTable);

            PdfPTable finalTable = new PdfPTable(2);
            finalTable.setWidthPercentage(100);
            finalTable.setWidths(new float[]{1f, 1.2f});
            finalTable.setSpacingBefore(25f);

            PdfPCell qrCell = new PdfPCell();
            qrCell.setBorder(Rectangle.NO_BORDER);
            qrCell.setPaddingLeft(0);
            qrCell.setPaddingTop(5);
            qrCell.setHorizontalAlignment(Element.ALIGN_LEFT);
            qrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

            try {
                // 🎯 QR MODIFICADO - SOLO EL CÓDIGO DE TRANSACCIÓN
                String qrText = reserva.getCodigoTransaccion();

                BarcodeQRCode qrCode = new BarcodeQRCode(qrText, 200, 200, null);
                Image qrImage = qrCode.getImage();
                qrImage.scaleToFit(100, 100);
                qrImage.setAlignment(Element.ALIGN_LEFT);

                qrCell.addElement(qrImage);
                Paragraph qrTextPara = new Paragraph("Escanea para verificar",
                        new Font(baseFont, 10, Font.BOLD, COLOR_TEXTO));
                qrTextPara.setAlignment(Element.ALIGN_LEFT);
                qrTextPara.setSpacingBefore(5f);
                qrCell.addElement(qrTextPara);
            } catch (Exception e) {
                qrCell.addElement(new Paragraph("QR no disponible", fontPequeño));
            }

            finalTable.addCell(qrCell);

            PdfPCell infoCentralCell = new PdfPCell();
            infoCentralCell.setBorder(Rectangle.NO_BORDER);
            infoCentralCell.setPadding(10);
            infoCentralCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

            Paragraph infoCentral = new Paragraph();
            infoCentral.setAlignment(Element.ALIGN_RIGHT);
            infoCentral.add(new Chunk("¡Gracias por su reserva!\n\n", new Font(baseFont, 14, Font.BOLD, COLOR_PRINCIPAL)));
            infoCentral.add(new Chunk("Para consultas:\n", new Font(baseFont, 11, Font.BOLD, COLOR_TEXTO)));
            infoCentral.add(new Chunk("+51 984 123 456\ninfo@rutasdelinca.com\n\n",
                    new Font(baseFont, 10, Font.NORMAL, COLOR_TEXTO)));
            infoCentral.add(new Chunk("Rutas del Inca - Perú", new Font(baseFont, 10, Font.ITALIC, BaseColor.GRAY)));

            infoCentralCell.addElement(infoCentral);
            finalTable.addCell(infoCentralCell);
            documento.add(finalTable);

            Font fontFooter = new Font(baseFont, 10, Font.NORMAL, BaseColor.GRAY);
            Paragraph footer = new Paragraph(
                    "Comprobante electrónico - Válido para verificación\nGenerado: "
                            + java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                    fontFooter);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(30f);
            documento.add(footer);

            documento.close();

            byte[] pdfBytes = out.toByteArray();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=comprobante_reserva_" + reserva.getId_reserva() + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdfBytes.length)
                    .body(new ByteArrayResource(pdfBytes));

        } catch (Exception e) {
            throw new RuntimeException("Error al generar el comprobante PDF: " + e.getMessage());
        }
    }

    // MÉTODOS AUXILIARES (se mantienen igual)
    private void addInfoCellCompacta(PdfPTable table, String label, String value, Font fontLabel, Font fontValue) {
        PdfPCell cellLabel = new PdfPCell(new Paragraph(label, fontLabel));
        cellLabel.setBorder(Rectangle.NO_BORDER);
        cellLabel.setBackgroundColor(COLOR_FONDO_SUAVE);
        cellLabel.setPadding(4);
        cellLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cellLabel);

        PdfPCell cellValue = new PdfPCell(new Paragraph(value != null ? value : "N/A", fontValue));
        cellValue.setBorder(Rectangle.NO_BORDER);
        cellValue.setPadding(4);
        table.addCell(cellValue);
    }

    private void addTableHeaderCompacta(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Paragraph(text, font));
        cell.setBackgroundColor(COLOR_PRINCIPAL);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(6);
        cell.setBorderColor(BaseColor.WHITE);
        table.addCell(cell);
    }

    private void addTableCellCompacta(PdfPTable table, String text, int alignment, Font font) {
        PdfPCell cell = new PdfPCell(new Paragraph(text, font));
        cell.setPadding(4);
        cell.setBorderWidth(0.3f);
        cell.setBorderColor(COLOR_FONDO_SUAVE);
        cell.setHorizontalAlignment(alignment);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(cell);
    }

    private void addTableCellCompacta(PdfPTable table, String text, Font font) {
        addTableCellCompacta(table, text, Element.ALIGN_CENTER, font);
    }

    private void addTotalCellDerecha(PdfPTable table, String label, String value, Font fontLabel, Font fontValue) {
        PdfPCell cellLabel = new PdfPCell(new Paragraph(label, fontLabel));
        cellLabel.setBorder(Rectangle.NO_BORDER);
        cellLabel.setPadding(4);
        cellLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cellLabel);

        PdfPCell cellValue = new PdfPCell(new Paragraph(value, fontValue));
        cellValue.setBorder(Rectangle.NO_BORDER);
        cellValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cellValue.setPadding(4);
        table.addCell(cellValue);
    }

    private String formatEnumName(String enumName) {
        switch (enumName.toUpperCase()) {
            case "ESPANOL":
                return "Español";
            case "INGLES":
                return "Inglés";
            case "JAPONES":
                return "Japonés";
            case "FRANCES":
                return "Francés";
            case "PORTUGUES":
                return "Portugués";
            default:
                return enumName.substring(0, 1).toUpperCase() + enumName.substring(1).toLowerCase();
        }
    }
}