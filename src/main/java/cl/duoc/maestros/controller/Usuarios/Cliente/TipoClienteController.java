package cl.duoc.maestros.controller.Usuarios.Cliente;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.maestros.model.Usuarios.Cliente.TipoCliente;
import cl.duoc.maestros.service.Usuarios.Cliente.TipoClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

// Catálogo de solo lectura: el formulario de registro lo usa para elegir el tipo de cliente
@RestController
@RequestMapping("/api/tipos-cliente")
@CrossOrigin(origins = "http://localhost:5173") // front React (Vite)
@Tag(name = "Tipos de cliente", description = "Catálogo público de tipos de cliente (solo lectura)")
public class TipoClienteController {

    private final TipoClienteService service;

    public TipoClienteController(TipoClienteService service) {
        this.service = service;
    }

    @Operation(summary = "Listar los tipos de cliente")
    @GetMapping
    public List<TipoCliente> listar() {
        return service.obtenerTodos();
    }
}
