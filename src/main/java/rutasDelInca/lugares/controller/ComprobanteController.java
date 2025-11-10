package rutasDelInca.lugares.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import rutasDelInca.lugares.model.Boleto;
import rutasDelInca.lugares.model.EstadoBoleto;
import rutasDelInca.lugares.model.EstadoPago;
import rutasDelInca.lugares.repository.BoletoRepository;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import rutasDelInca.lugares.service.BoletoService;

@RestController
@RequestMapping("/comprobantes")
@CrossOrigin(origins = "http://localhost:4200")
public class ComprobanteController {

    private final BoletoRepository BoletoRepository;
    private final BoletoService boletoService;

    private static final BaseColor COLOR_PRINCIPAL = new BaseColor(250, 126, 49);
    private static final BaseColor COLOR_TEXTO = new BaseColor(26, 43, 73);
    private static final BaseColor COLOR_SECUNDARIO = new BaseColor(31, 156, 60);
    private static final BaseColor COLOR_FONDO_SUAVE = new BaseColor(248, 249, 250);

    public ComprobanteController(BoletoRepository BoletoRepository, BoletoService boletoService) {
        this.BoletoRepository = BoletoRepository;
        this.boletoService = boletoService;
    }

    @GetMapping("/buscar")
    public ResponseEntity<?> buscarComprobante(@RequestParam String codigo) {
        try {
            Optional<Boleto> BoletoOpt = BoletoRepository.findByCodigoTransaccion(codigo);

            if (BoletoOpt.isPresent()) {
                Boleto boleto = BoletoOpt.get();
                Map<String, Object> response = new HashMap<>();
                response.put("encontrado", true);
                response.put("valido", boleto.getEstadoPago() == EstadoPago.PAGADO);
                response.put("boleto", boleto);
                response.put("estado", boleto.getEstadoPago().name());
                response.put("mensaje", boleto.getEstadoPago() == EstadoPago.PAGADO ? "Comprobante válido"
                        : "Boleto pendiente de pago");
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

    public static class VerificacionResponse {
        private boolean valido;
        private String mensaje;
        private Boleto boleto;

        public VerificacionResponse() {
        }

        public VerificacionResponse(boolean valido, String mensaje, Boleto boleto) {
            this.valido = valido;
            this.mensaje = mensaje;
            this.boleto = boleto;
        }

        public boolean isValido() {
            return valido;
        }

        public void setValido(boolean valido) {
            this.valido = valido;
        }

        public String getMensaje() {
            return mensaje;
        }

        public void setMensaje(String mensaje) {
            this.mensaje = mensaje;
        }

        public Boleto getBoleto() {
            return boleto;
        }

        public void setBoleto(Boleto boleto) {
            this.boleto = boleto;
        }
    }

    @GetMapping("/boleto/{id_Boleto}")
    public ResponseEntity<ByteArrayResource> generarComprobantePdf(@PathVariable Long id_Boleto) {
        Boleto boleto = BoletoRepository.findById(id_Boleto)
                .orElseThrow(() -> new RuntimeException("No se encontró la boleto con ID: " + id_Boleto));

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
            headerTable.setWidths(new float[] { 1, 1.5f });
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
            empresaInfo.add(new Chunk("Av. José Pardo, Miraflores, Lima, Perú\n", fontNormal));
            empresaInfo.add(new Chunk("RUC: 20123456789\n", fontNormalBold));
            empresaInfo.add(new Chunk("+51 984 123 456 | info@rutasdelinca.com\n", fontPequeño));

            empresaCell.addElement(empresaInfo);
            headerTable.addCell(empresaCell);
            documento.add(headerTable);

            PdfPCell tituloCell = new PdfPCell(new Paragraph("COMPROBANTE DE COMPRA", fontTituloPrincipal));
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
            infoTable.setWidths(new float[] { 1, 1 });
            infoTable.setSpacingAfter(10f);

            addInfoCellCompacta(infoTable, "Código:", boleto.getCodigoTransaccion(), fontNormalBold, fontNormal);
            addInfoCellCompacta(infoTable, "Emisión:",
                    java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    fontNormalBold, fontNormal);
            addInfoCellCompacta(infoTable, "Fecha de visita:",
                    boleto.getFechaBoleto().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    fontNormalBold, fontNormal);
            addInfoCellCompacta(infoTable, "Lugar a visitar:", boleto.getNombreLugar(), fontNormalBold, fontNormal);

            String idiomaTour = boleto.getIdiomaTour() != null
                    ? formatEnumName(boleto.getIdiomaTour().name())
                    : "No especificado";
            addInfoCellCompacta(infoTable, "Idioma del guía:", idiomaTour, fontNormalBold, fontNormal);
            documento.add(infoTable);

            Paragraph detalleTitle = new Paragraph("DETALLE DE LA COMPRA", fontSubtitulo);
            detalleTitle.setSpacingBefore(8f);
            detalleTitle.setSpacingAfter(5f);
            detalleTitle.setAlignment(Element.ALIGN_CENTER);
            documento.add(detalleTitle);

            PdfPTable detalleTable = new PdfPTable(5);
            detalleTable.setWidthPercentage(100);
            detalleTable.setWidths(new float[] { 0.6f, 2.5f, 1f, 1.2f, 1.4f });
            detalleTable.setSpacingAfter(10f);

            addTableHeaderCompacta(detalleTable, "ITEM", fontNormalBold);
            addTableHeaderCompacta(detalleTable, "DESCRIPCIÓN", fontNormalBold);
            addTableHeaderCompacta(detalleTable, "CANTIDAD", fontNormalBold);
            addTableHeaderCompacta(detalleTable, "P. UNITARIO", fontNormalBold);
            addTableHeaderCompacta(detalleTable, "IMPORTE", fontNormalBold);

            double precioAdulto = boleto.getLugar().getPrecio();
            double precioNino = precioAdulto;
            double subtotalAdultos = boleto.getCantidadAdultos() * precioAdulto;
            double subtotalNinos = boleto.getCantidadNinos() * precioNino;
            double total = subtotalAdultos + subtotalNinos;

            addTableCellCompacta(detalleTable, "1", fontNormal);
            addTableCellCompacta(detalleTable, "Adultos - " + boleto.getNombreLugar(), Element.ALIGN_LEFT, fontNormal);
            addTableCellCompacta(detalleTable, String.valueOf(boleto.getCantidadAdultos()), fontNormal);
            addTableCellCompacta(detalleTable, "S/ " + String.format("%.2f", precioAdulto), fontNormal);
            addTableCellCompacta(detalleTable, "S/ " + String.format("%.2f", subtotalAdultos), fontNormal);

            if (boleto.getCantidadNinos() > 0) {
                addTableCellCompacta(detalleTable, "2", fontNormal);
                addTableCellCompacta(detalleTable, "Niños - " + boleto.getNombreLugar(), Element.ALIGN_LEFT,
                        fontNormal);
                addTableCellCompacta(detalleTable, String.valueOf(boleto.getCantidadNinos()), fontNormal);
                addTableCellCompacta(detalleTable, "S/ " + String.format("%.2f", precioNino), fontNormal);
                addTableCellCompacta(detalleTable, "S/ " + String.format("%.2f", subtotalNinos), fontNormal);
            }

            documento.add(detalleTable);

            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(40);
            totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.setWidths(new float[] { 1.2f, 1.2f });
            totalTable.setSpacingBefore(8f);
            totalTable.setSpacingAfter(15f);

            addTotalCellDerecha(totalTable, "Subtotal:", "S/ " + String.format("%.2f", total), fontNormalBold,
                    fontNormal);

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
            finalTable.setWidths(new float[] { 1f, 1.2f });
            finalTable.setSpacingBefore(25f);

            PdfPCell qrCell = new PdfPCell();
            qrCell.setBorder(Rectangle.NO_BORDER);
            qrCell.setPaddingLeft(0);
            qrCell.setPaddingTop(5);
            qrCell.setHorizontalAlignment(Element.ALIGN_LEFT);
            qrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

            try {
                String qrText = boleto.getCodigoTransaccion();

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
            infoCentral
                    .add(new Chunk("¡Gracias por su compra!\n\n", new Font(baseFont, 14, Font.BOLD, COLOR_PRINCIPAL)));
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
                            "attachment; filename=" + boleto.getUsuario() + " COMPROBANTE DEL BOLETO " + boleto.getId_Boleto() + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdfBytes.length)
                    .body(new ByteArrayResource(pdfBytes));

        } catch (Exception e) {
            throw new RuntimeException("Error al generar el comprobante PDF: " + e.getMessage());
        }
    }


    @GetMapping("/verificar/{codigoTransaccion}")
    public ResponseEntity<?> verificarComprobante(@PathVariable String codigoTransaccion) {
        try {
            Optional<Boleto> boletoOpt = BoletoRepository.findByCodigoTransaccion(codigoTransaccion);

            if (boletoOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new VerificacionResponse(false, "Comprobante no encontrado", null));
            }

            Boleto boleto = boletoOpt.get();

            if (boleto.getEstadoPago() != EstadoPago.PAGADO) {
                return ResponseEntity.ok()
                        .body(new VerificacionResponse(false, "Boleto pendiente de pago", boleto));
            }

            if (boleto.getEstadoBoleto() == EstadoBoleto.USADO) {
                return ResponseEntity.ok()
                        .body(new VerificacionResponse(false, "El boleto ya ha sido utilizado anteriormente", boleto));
            }

            if (boleto.getEstadoBoleto() == EstadoBoleto.EXPIRADO) {
                return ResponseEntity.ok()
                        .body(new VerificacionResponse(false, "El boleto ha expirado", boleto));
            }

            if (!boleto.getFechaBoleto().equals(LocalDate.now())) {
                return ResponseEntity.ok()
                        .body(new VerificacionResponse(false, "El boleto no corresponde a la fecha actual", boleto));
            }

            return ResponseEntity.ok()
                    .body(new VerificacionResponse(true, "Comprobante válido y listo para validar", boleto));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new VerificacionResponse(false, "Error en la verificación: " + e.getMessage(), null));
        }
    }

    @PutMapping("/validar/{codigoTransaccion}")
    public ResponseEntity<?> validarBoleto(@PathVariable String codigoTransaccion) {
        try {
            Optional<Boleto> boletoOpt = BoletoRepository.findByCodigoTransaccion(codigoTransaccion);

            if (boletoOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Boleto no encontrado");
            }

            Boleto boleto = boletoOpt.get();

            if (boleto.getEstadoBoleto() != EstadoBoleto.DISPONIBLE) {
                return ResponseEntity.badRequest()
                        .body("El boleto no está disponible para validación");
            }

            if (!boleto.getFechaBoleto().equals(LocalDate.now())) {
                return ResponseEntity.badRequest()
                        .body("El boleto no corresponde a la fecha actual");
            }

            if (boleto.getEstadoPago() != EstadoPago.PAGADO) {
                return ResponseEntity.badRequest()
                        .body("El boleto no ha sido pagado");
            }

            boleto.setEstadoBoleto(EstadoBoleto.USADO);
            boleto.setFechaUso(LocalDate.now());
            BoletoRepository.save(boleto);

            return ResponseEntity.ok()
                    .body(new VerificacionResponse(true, "Boleto validado exitosamente", boleto));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al validar boleto: " + e.getMessage());
        }
    }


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