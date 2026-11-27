package pe.rqr.automotriz.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import pe.rqr.automotriz.model.CobroForm;
import pe.rqr.automotriz.model.Cita;
import pe.rqr.automotriz.model.Comprobante;
import pe.rqr.automotriz.repository.CitaRepository;
import pe.rqr.automotriz.repository.ComprobanteRepository;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/** Reglas del cobro: cálculo del IGV, validaciones, emisión del comprobante, cierre de la cita y PDF. */
@Service
public class ComprobanteService {

    public static final String ENTREGADA = "ENTREGADA";
    private static final BigDecimal FACTOR_IGV = new BigDecimal("1.18");

    /** Desglose del precio (el precio del servicio ya incluye IGV). */
    public static class Montos {
        private final BigDecimal subtotal;
        private final BigDecimal igv;
        private final BigDecimal total;

        public Montos(BigDecimal subtotal, BigDecimal igv, BigDecimal total) {
            this.subtotal = subtotal;
            this.igv = igv;
            this.total = total;
        }

        public BigDecimal getSubtotal() { return subtotal; }
        public BigDecimal getIgv() { return igv; }
        public BigDecimal getTotal() { return total; }
    }

    private final ComprobanteRepository comprobantes;
    private final CitaRepository citas;

    @Value("${rqr.empresa.razon-social:R.Q.R. AUTOMOTRIZ}")
    private String razonSocial;

    @Value("${rqr.empresa.ruc:20000000001}")
    private String ruc;

    @Value("${rqr.empresa.direccion:Lima, Perú}")
    private String direccion;

    public ComprobanteService(ComprobanteRepository comprobantes, CitaRepository citas) {
        this.comprobantes = comprobantes;
        this.citas = citas;
    }

    /** Datos del taller para mostrar en el comprobante. */
    public Map<String, String> empresa() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("razon", razonSocial);
        m.put("ruc", ruc);
        m.put("direccion", direccion);
        return m;
    }

    public Montos calcularMontos(BigDecimal precio) {
        BigDecimal total = precio.setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = total.divide(FACTOR_IGV, 2, RoundingMode.HALF_UP);
        return new Montos(subtotal, total.subtract(subtotal), total);
    }

    public String enLetras(Comprobante c) {
        return MontoEnLetras.convertir(c.getTotal());
    }

    /** Mensaje si la cita no se puede cobrar; null si se puede. */
    public String motivoNoCobrable(Cita cita) {
        if (ENTREGADA.equals(cita.getEstado()) || comprobantes.existsByCita_IdCita(cita.getIdCita())) {
            return "La cita ya fue cobrada.";
        }
        if (!"ATENDIDA".equals(cita.getEstado())) {
            return "Solo se cobran citas en estado ATENDIDA.";
        }
        if (cita.getServicio().getPrecio() == null || cita.getServicio().getPrecio().signum() <= 0) {
            return "El servicio de esta cita no tiene un precio registrado.";
        }
        return null;
    }

    /** Validaciones que dependen de varios campos: documento, dirección fiscal, medio de pago y monto recibido. */
    public void validar(CobroForm f, Cita cita, BindingResult r) {
        boolean factura = Comprobante.FACTURA.equals(f.getTipo());
        if (!r.hasFieldErrors("tipo") && !factura && !Comprobante.BOLETA.equals(f.getTipo())) {
            r.rejectValue("tipo", "tipo.invalido", "Selecciona boleta o factura");
        }
        if (!r.hasFieldErrors("docCliente")) {
            String doc = f.getDocCliente();
            if (factura) {
                if (!doc.matches("^(10|15|17|20)[0-9]{9}$")) {
                    r.rejectValue("docCliente", "ruc.invalido",
                            "El RUC debe tener 11 dígitos y empezar con 10, 15, 17 o 20");
                }
            } else if (!doc.matches("^[0-9]{8}$")) {
                r.rejectValue("docCliente", "dni.invalido", "El DNI debe tener 8 dígitos");
            }
        }
        if (factura && (f.getDireccionCliente() == null || f.getDireccionCliente().isBlank())) {
            r.rejectValue("direccionCliente", "direccion.requerida", "La factura requiere la dirección fiscal");
        }
        if (!r.hasFieldErrors("metodoPago") && !Comprobante.METODOS.contains(f.getMetodoPago())) {
            r.rejectValue("metodoPago", "metodo.invalido", "Selecciona un medio de pago válido");
        }
        if ("EFECTIVO".equals(f.getMetodoPago())) {
            BigDecimal total = calcularMontos(cita.getServicio().getPrecio()).getTotal();
            if (f.getMontoRecibido() == null) {
                r.rejectValue("montoRecibido", "monto.requerido", "Ingresa el monto recibido");
            } else if (f.getMontoRecibido().compareTo(total) < 0) {
                r.rejectValue("montoRecibido", "monto.insuficiente",
                        "El monto recibido no cubre el total (S/ " + total.toPlainString() + ")");
            }
        }
    }

    /** Registra la venta, emite el comprobante y deja la cita en ENTREGADA, todo en una sola transacción. */
    @Transactional
    public Comprobante emitir(Cita cita, CobroForm f, String emitidoPor) {
        Montos m = calcularMontos(cita.getServicio().getPrecio());
        String serie = Comprobante.FACTURA.equals(f.getTipo()) ? "F001" : "B001";

        Comprobante c = new Comprobante();
        c.setCita(cita);
        c.setTipo(f.getTipo());
        c.setSerie(serie);
        c.setNumero(comprobantes.ultimoNumero(serie) + 1);
        c.setFechaEmision(LocalDateTime.now());
        c.setDocCliente(f.getDocCliente().trim());
        c.setNombreCliente(f.getNombreCliente().trim());
        String dir = f.getDireccionCliente() == null ? "" : f.getDireccionCliente().trim();
        c.setDireccionCliente(dir.isEmpty() ? null : dir);
        c.setMetodoPago(f.getMetodoPago());
        c.setSubtotal(m.getSubtotal());
        c.setIgv(m.getIgv());
        c.setTotal(m.getTotal());
        if ("EFECTIVO".equals(f.getMetodoPago())) {
            BigDecimal recibido = f.getMontoRecibido().setScale(2, RoundingMode.HALF_UP);
            c.setMontoRecibido(recibido);
            c.setVuelto(recibido.subtract(m.getTotal()));
        } else {
            c.setMontoRecibido(m.getTotal());
            c.setVuelto(BigDecimal.ZERO.setScale(2));
        }
        c.setEmitidoPor(emitidoPor);
        comprobantes.save(c);

        cita.setEstado(ENTREGADA);
        citas.save(cita);
        return c;
    }

    private static String soles(BigDecimal v) {
        return "S/ " + v.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static PdfPCell celda(String texto, Font fuente, int alineacion, boolean borde) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, fuente));
        cell.setHorizontalAlignment(alineacion);
        cell.setPadding(5);
        if (!borde) {
            cell.setBorder(Rectangle.NO_BORDER);
        }
        return cell;
    }

    /** Comprobante en PDF (OpenPDF). */
    public byte[] generarPdf(Comprobante c) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 48, 48, 48, 48);
        try {
            PdfWriter.getInstance(doc, out);
            doc.open();
            Font negrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font grande = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font chica = FontFactory.getFont(FontFactory.HELVETICA, 8);

            // cabecera: taller a la izquierda, tipo y número a la derecha
            PdfPTable cab = new PdfPTable(2);
            cab.setWidthPercentage(100);
            cab.setWidths(new float[]{60f, 40f});
            PdfPCell izq = new PdfPCell();
            izq.setBorder(Rectangle.NO_BORDER);
            try {
                Image logo = Image.getInstance(new ClassPathResource("static/img/logo-rqr.png").getURL());
                logo.scaleToFit(120, 70);
                izq.addElement(logo);
            } catch (Exception ignorada) {
                // sin logo, el comprobante se genera igual
            }
            izq.addElement(new Paragraph(razonSocial, grande));
            izq.addElement(new Paragraph(direccion, normal));
            PdfPCell der = new PdfPCell();
            der.setPadding(10);
            Paragraph p1 = new Paragraph("RUC: " + ruc, negrita);
            p1.setAlignment(Element.ALIGN_CENTER);
            Paragraph p2 = new Paragraph(c.getNombreTipo(), grande);
            p2.setAlignment(Element.ALIGN_CENTER);
            Paragraph p3 = new Paragraph(c.getNumeroCompleto(), negrita);
            p3.setAlignment(Element.ALIGN_CENTER);
            der.addElement(p1);
            der.addElement(p2);
            der.addElement(p3);
            cab.addCell(izq);
            cab.addCell(der);
            doc.add(cab);
            doc.add(new Paragraph(" "));

            // datos del cliente y del vehículo
            PdfPTable datos = new PdfPTable(2);
            datos.setWidthPercentage(100);
            datos.setWidths(new float[]{25f, 75f});
            String[][] filas = {
                    {"Fecha de emisión:", c.getFechaEmision().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))},
                    {c.isFactura() ? "Razón social:" : "Cliente:", c.getNombreCliente()},
                    {c.getEtiquetaDocumento() + ":", c.getDocCliente()},
                    {"Dirección:", c.getDireccionCliente() == null ? "-" : c.getDireccionCliente()},
                    {"Vehículo:", c.getCita().getVehiculo().getDescripcion()}};
            for (String[] f : filas) {
                datos.addCell(celda(f[0], negrita, Element.ALIGN_LEFT, false));
                datos.addCell(celda(f[1], normal, Element.ALIGN_LEFT, false));
            }
            doc.add(datos);
            doc.add(new Paragraph(" "));

            // detalle
            PdfPTable det = new PdfPTable(4);
            det.setWidthPercentage(100);
            det.setWidths(new float[]{50f, 12f, 19f, 19f});
            String[] enc = {"Descripción", "Cant.", "P. unitario", "Importe"};
            for (String h : enc) {
                PdfPCell hc = celda(h, negrita, Element.ALIGN_CENTER, true);
                hc.setBackgroundColor(new java.awt.Color(230, 230, 230));
                det.addCell(hc);
            }
            det.addCell(celda(c.getCita().getServicio().getNombre(), normal, Element.ALIGN_LEFT, true));
            det.addCell(celda("1", normal, Element.ALIGN_CENTER, true));
            det.addCell(celda(soles(c.getTotal()), normal, Element.ALIGN_RIGHT, true));
            det.addCell(celda(soles(c.getTotal()), normal, Element.ALIGN_RIGHT, true));
            doc.add(det);
            doc.add(new Paragraph(" "));

            // totales
            PdfPTable tot = new PdfPTable(2);
            tot.setWidthPercentage(45);
            tot.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tot.addCell(celda("Operación gravada", normal, Element.ALIGN_LEFT, true));
            tot.addCell(celda(soles(c.getSubtotal()), normal, Element.ALIGN_RIGHT, true));
            tot.addCell(celda("IGV (18 %)", normal, Element.ALIGN_LEFT, true));
            tot.addCell(celda(soles(c.getIgv()), normal, Element.ALIGN_RIGHT, true));
            tot.addCell(celda("TOTAL", negrita, Element.ALIGN_LEFT, true));
            tot.addCell(celda(soles(c.getTotal()), negrita, Element.ALIGN_RIGHT, true));
            doc.add(tot);
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("SON: " + enLetras(c), negrita));
            doc.add(new Paragraph("Medio de pago: " + c.getMetodoPago(), normal));
            if ("EFECTIVO".equals(c.getMetodoPago())) {
                doc.add(new Paragraph("Monto recibido: " + soles(c.getMontoRecibido())
                        + "    Vuelto: " + soles(c.getVuelto()), normal));
            }
            doc.add(new Paragraph("Emitido por: " + (c.getEmitidoPor() == null ? "-" : c.getEmitidoPor()), normal));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Documento generado por el sistema R.Q.R. Automotriz con fines de demostración académica.", chica));
            doc.close();
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo generar el PDF del comprobante", e);
        }
        return out.toByteArray();
    }
}
