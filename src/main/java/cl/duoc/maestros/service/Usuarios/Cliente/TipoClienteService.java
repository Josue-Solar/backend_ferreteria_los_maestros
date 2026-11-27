package cl.duoc.maestros.service.Usuarios.Cliente;

import java.util.List;

import org.springframework.stereotype.Service;

import cl.duoc.maestros.model.Usuarios.Cliente.TipoCliente;
import cl.duoc.maestros.repository.Usuarios.Cliente.TipoClienteRepository;

@Service
public class TipoClienteService {

    private final TipoClienteRepository repository;

    public TipoClienteService(TipoClienteRepository repository) {
        this.repository = repository;
    }

    public List<TipoCliente> obtenerTodos() {
        return repository.findAll();
    }
}
