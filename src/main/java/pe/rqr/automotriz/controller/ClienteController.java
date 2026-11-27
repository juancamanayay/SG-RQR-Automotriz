package pe.rqr.automotriz.controller;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.rqr.automotriz.model.Ciudad;
import pe.rqr.automotriz.model.Cliente;
import pe.rqr.automotriz.model.ClienteForm;
import pe.rqr.automotriz.model.Vehiculo;
import pe.rqr.automotriz.repository.CiudadRepository;
import pe.rqr.automotriz.repository.CitaRepository;
import pe.rqr.automotriz.repository.ClienteRepository;
import pe.rqr.automotriz.repository.UsuarioRepository;
import pe.rqr.automotriz.repository.VehiculoRepository;

import java.util.ArrayList;
import java.util.Optional;

/** clientes y sus vehículos */
@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteRepository clientes;
    private final VehiculoRepository vehiculos;
    private final CitaRepository citas;
    private final CiudadRepository ciudades;
    private final UsuarioRepository usuarios;

    public ClienteController(ClienteRepository clientes, VehiculoRepository vehiculos, CitaRepository citas,
                             CiudadRepository ciudades, UsuarioRepository usuarios) {
        this.clientes = clientes;
        this.vehiculos = vehiculos;
        this.citas = citas;
        this.ciudades = ciudades;
        this.usuarios = usuarios;
    }

    /** lista todos los clientes */
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", clientes.findAll(Sort.by("idCliente")));
        return "clientes/lista";
    }

    /** muestra el formulario vacío */
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("cliente", new ClienteForm());
        model.addAttribute("vehiculos", new ArrayList<Vehiculo>());
        cargarCiudades(model);
        return "clientes/form";
    }

    /**  guarda el formulario  */
    @PostMapping
    public String guardar(@Valid @ModelAttribute("cliente") ClienteForm form, BindingResult resultado,
                          Model model, RedirectAttributes ra) {
        Optional<Ciudad> ciudad = Optional.empty();
        if (form.getIdCiudad() != null) {
            ciudad = ciudades.findById(form.getIdCiudad());
            if (ciudad.isEmpty()) {
                resultado.rejectValue("idCiudad", "ciudad.invalida", "La ciudad seleccionada no existe");
            }
        }
        if (resultado.hasErrors()) {
            cargarVehiculos(form.getIdCliente(), model);
            cargarCiudades(model);
            return "clientes/form";
        }
        boolean esNuevo = form.getIdCliente() == null;
        Cliente destino = esNuevo ? new Cliente() : clientes.findById(form.getIdCliente()).orElse(new Cliente());
        destino.setNombre(form.getNombre());
        destino.setTelefono(form.getTelefono());
        destino.setEmail(form.getEmail());
        destino.setCiudad(ciudad.get());
        clientes.save(destino);
        ra.addFlashAttribute("mensaje", esNuevo ? "Cliente guardado correctamente." : "Cliente actualizado correctamente.");
        return esNuevo ? "redirect:/clientes/" + destino.getIdCliente() + "/editar" : "redirect:/clientes";
    }

    /** carga el cliente en el formulario */
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Optional<Cliente> c = clientes.findById(id);
        if (c.isEmpty()) {
            ra.addFlashAttribute("error", "El cliente no existe.");
            return "redirect:/clientes";
        }
        ClienteForm form = new ClienteForm();
        form.setIdCliente(c.get().getIdCliente());
        form.setNombre(c.get().getNombre());
        form.setTelefono(c.get().getTelefono());
        form.setEmail(c.get().getEmail());
        form.setIdCiudad(c.get().getCiudad() == null ? null : c.get().getCiudad().getIdCiudad());
        model.addAttribute("cliente", form);
        model.addAttribute("vehiculos", c.get().getVehiculos());
        cargarCiudades(model);
        return "clientes/form";
    }

    /** elimina el cliente (no se permite si tiene citas o un usuario asociado). */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        if (citas.existsByCliente_IdCliente(id)) {
            ra.addFlashAttribute("error", "El cliente tiene citas registradas. Elimina primero sus citas.");
            return "redirect:/clientes";
        }
        if (usuarios.existsByCliente_IdCliente(id)) {
            ra.addFlashAttribute("error", "El cliente tiene un usuario de acceso asociado. Elimina primero ese usuario.");
            return "redirect:/clientes";
        }
        try {
            clientes.deleteById(id);
            ra.addFlashAttribute("mensaje", "Cliente eliminado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo eliminar el cliente porque tiene datos relacionados.");
        }
        return "redirect:/clientes";
    }

    /** Agrega un vehículo al cliente. */
    @PostMapping("/{id}/vehiculos")
    public String agregarVehiculo(@PathVariable Integer id, @RequestParam String placa,
                                  @RequestParam(required = false) String marca,
                                  @RequestParam(required = false) String modelo, RedirectAttributes ra) {
        Optional<Cliente> c = clientes.findById(id);
        if (c.isEmpty()) {
            ra.addFlashAttribute("error", "El cliente no existe.");
            return "redirect:/clientes";
        }
        String p = placa == null ? "" : placa.trim().toUpperCase();
        if (p.isEmpty() || p.length() > 10) {
            ra.addFlashAttribute("error", "Escribe una placa válida (máximo 10 caracteres).");
            return "redirect:/clientes/" + id + "/editar";
        }
        Vehiculo v = new Vehiculo();
        v.setCliente(c.get());
        v.setPlaca(p);
        v.setMarca(marca == null ? null : marca.trim());
        v.setModelo(modelo == null ? null : modelo.trim());
        try {
            vehiculos.save(v);
            ra.addFlashAttribute("mensaje", "Vehículo agregado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Ya existe un vehículo con esa placa.");
        }
        return "redirect:/clientes/" + id + "/editar";
    }

    private void cargarCiudades(Model model) {
        model.addAttribute("listaCiudades", ciudades.findAll(Sort.by("nombre")));
    }

    private void cargarVehiculos(Integer idCliente, Model model) {
        if (idCliente != null) {
            clientes.findById(idCliente).ifPresent(c -> model.addAttribute("vehiculos", c.getVehiculos()));
        }
        if (!model.containsAttribute("vehiculos")) {
            model.addAttribute("vehiculos", new ArrayList<Vehiculo>());
        }
    }
}
