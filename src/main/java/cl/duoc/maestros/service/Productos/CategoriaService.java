package cl.duoc.maestros.service.Productos;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import cl.duoc.maestros.model.Productos.Categoria;
import cl.duoc.maestros.repository.Productos.CategoriaRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> obtenerTodas() {
        return categoriaRepository.findAll();
    }

    public Optional<Categoria> buscarPorId(Long id) {
        return categoriaRepository.findById(id);
    }

    public Categoria guardar(Categoria categoria) {
        categoria.setId(null); // el id lo genera MySQL
        return categoriaRepository.save(categoria);
    }

    // Optional vacío si el id no existe
    public Optional<Categoria> actualizar(Long id, Categoria datos) {
        return categoriaRepository.findById(id).map(existente -> {
            existente.setNombre(datos.getNombre());
            existente.setDescripcion(datos.getDescripcion());
            return categoriaRepository.save(existente);
        });
    }

    // true si existía y se eliminó
    public boolean eliminar(Long id) {
        if (categoriaRepository.existsById(id)) {
            categoriaRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
