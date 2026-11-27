package pe.rqr.automotriz.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Datos del formulario de cobro. Las reglas que dependen de otros campos se validan en ComprobanteService. */
public class CobroForm {

    @NotBlank(message = "Selecciona boleta o factura")
    private String tipo = Comprobante.BOLETA;

    @NotBlank(message = "Ingresa el documento del cliente")
    @Size(max = 11, message = "El documento no puede pasar de 11 dígitos")
    private String docCliente;

    @NotBlank(message = "Ingresa el nombre o la razón social")
    @Size(max = 150, message = "El nombre no puede pasar de 150 caracteres")
    private String nombreCliente;

    @Size(max = 150, message = "La dirección no puede pasar de 150 caracteres")
    private String direccionCliente;

    @NotBlank(message = "Selecciona el medio de pago")
    private String metodoPago = "EFECTIVO";

    private BigDecimal montoRecibido;

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getDocCliente() { return docCliente; }
    public void setDocCliente(String docCliente) { this.docCliente = docCliente; }
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    public String getDireccionCliente() { return direccionCliente; }
    public void setDireccionCliente(String direccionCliente) { this.direccionCliente = direccionCliente; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public BigDecimal getMontoRecibido() { return montoRecibido; }
    public void setMontoRecibido(BigDecimal montoRecibido) { this.montoRecibido = montoRecibido; }
}
