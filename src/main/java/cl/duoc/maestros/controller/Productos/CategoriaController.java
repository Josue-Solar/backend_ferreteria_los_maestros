package cl.duoc.maestros.controller.Productos;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import cl.duoc.maestros.model.Productos.Categoria;
import cl.duoc.maestros.service.Productos.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "http://localhost:5173") // front React (Vite)
@Tag(name = "Categorías", description = "CRUD de categorías. Leer es público; crear, editar y eliminar requiere rol ADMIN")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar todas las categorías")
    @ApiResponse(responseCode = "200", description = "Lista de categorías")
    @GetMapping
    public List<Categoria> listar() {
        return service.obtenerTodas();
    }

    @Operation(summary = "Buscar una categoría por id")
    @ApiResponse(responseCode = "200", description = "Categoría encontrada")
    @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id", content = @io.swagger.v3.oas.annotations.media.Content)
    @GetMapping("/{id}")
    public ResponseEntity<Categoria> buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear una categoría (ADMIN)")
    @ApiResponse(responseCode = "201", description = "Categoría creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @io.swagger.v3.oas.annotations.media.Content)
    @ApiResponse(responseCode = "401", description = "Falta el token JWT", content = @io.swagger.v3.oas.annotations.media.Content)
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @io.swagger.v3.oas.annotations.media.Content)
    @PostMapping
    public ResponseEntity<Categoria> crear(@Valid @RequestBody Categoria body) {
        Categoria creada = service.guardar(body);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creada.getId()).toUri();
        return ResponseEntity.created(location).body(creada);
    }

    @Operation(summary = "Actualizar una categoría (ADMIN)")
    @ApiResponse(responseCode = "200", description = "Categoría actualizada")
    @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id", content = @io.swagger.v3.oas.annotations.media.Content)
    @PutMapping("/{id}")
    public ResponseEntity<Categoria> actualizar(@PathVariable Long id, @Valid @RequestBody Categoria body) {
        return service.actualizar(id, body)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar una categoría (ADMIN)")
    @ApiResponse(responseCode = "204", description = "Categoría eliminada")
    @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id", content = @io.swagger.v3.oas.annotations.media.Content)
    @ApiResponse(responseCode = "409", description = "La categoría tiene productos asociados", content = @io.swagger.v3.oas.annotations.media.Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        return service.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
