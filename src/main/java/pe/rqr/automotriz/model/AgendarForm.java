package pe.rqr.automotriz.model;

import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

/** Pedido de cita que hace el cliente desde su portal ....el cliente sale de la sesión, no del formulario. */
public class AgendarForm {

    @NotNull(message = "Selecciona tu vehículo")
    private Integer idVehiculo;

    @NotNull(message = "Selecciona un servicio")
    private Integer idServicio;

    @NotNull(message = "Ingresa la fecha")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;

    @NotNull(message = "Ingresa la hora")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime hora;

    public Integer getIdVehiculo() { return idVehiculo; }
    public void setIdVehiculo(Integer idVehiculo) { this.idVehiculo = idVehiculo; }
    public Integer getIdServicio() { return idServicio; }
    public void setIdServicio(Integer idServicio) { this.idServicio = idServicio; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
}
