package cl.duoc.maestros.service.Auth;

import java.util.Optional;

import org.springframework.stereotype.Service;

import cl.duoc.maestros.dto.PerfilRequest;
import cl.duoc.maestros.dto.PerfilResponse;
import cl.duoc.maestros.model.Usuarios.Usuario;
import cl.duoc.maestros.repository.Usuarios.Admin.AdminRespository;
import cl.duoc.maestros.repository.Usuarios.Admin.CargoRepository;
import cl.duoc.maestros.repository.Usuarios.Admin.SucursalRepository;
import cl.duoc.maestros.repository.Usuarios.Cliente.ClienteRepository;
import cl.duoc.maestros.repository.Usuarios.Cliente.TipoClienteRepository;
import cl.duoc.maestros.repository.Usuarios.UsuarioRepository;

// Perfil del propio usuario: lo usa la página "Mi perfil" del frontend
@Service
public class PerfilService {

    private final UsuarioRepository usuarioRepository;
    private final AdminRespository adminRepository;
    private final ClienteRepository clienteRepository;
    private final TipoClienteRepository tipoClienteRepository;
    private final CargoRepository cargoRepository;
    private final SucursalRepository sucursalRepository;

    public PerfilService(UsuarioRepository usuarioRepository,
                         AdminRespository adminRepository,
                         ClienteRepository clienteRepository,
                         TipoClienteRepository tipoClienteRepository,
                         CargoRepository cargoRepository,
                         SucursalRepository sucursalRepository) {
        this.usuarioRepository = usuarioRepository;
        this.adminRepository = adminRepository;
        this.clienteRepository = clienteRepository;
        this.tipoClienteRepository = tipoClienteRepository;
        this.cargoRepository = cargoRepository;
        this.sucursalRepository = sucursalRepository;
    }

    public Optional<PerfilResponse> obtener(Long idUsuario) {
        return usuarioRepository.findById(idUsuario).map(this::construir);
    }

    // Optional vacío si el usuario ya no existe
    public Optional<PerfilResponse> actualizar(Long idUsuario, PerfilRequest datos) {
        return usuarioRepository.findById(idUsuario).map(usuario -> {
            usuario.setPrimerNombre(datos.primerNombre().trim());
            usuario.setApePaterno(datos.apePaterno().trim());
            String telefono = datos.telefono();
            usuario.setTelefono(telefono == null || telefono.isBlank() ? null : telefono.trim());
            return construir(usuarioRepository.save(usuario));
        });
    }

    private PerfilResponse construir(Usuario u) {
        String rol = "USUARIO";
        String tipoCliente = null, region = null, comuna = null, cargo = null, sucursal = null;

        var admin = adminRepository.findById(u.getId());
        var cliente = clienteRepository.findById(u.getId());
        if (admin.isPresent()) {
            rol = "ADMIN";
            cargo = cargoRepository.findById(admin.get().getIdCargo()).map(c -> c.getNombre()).orElse(null);
            sucursal = sucursalRepository.findById(admin.get().getIdSucursal()).map(s -> s.getNombre()).orElse(null);
        } else if (cliente.isPresent()) {
            rol = "CLIENTE";
            tipoCliente = tipoClienteRepository.findById(cliente.get().getIdTipoCliente())
                    .map(t -> t.getNombre()).orElse(null);
            region = cliente.get().getRegion();
            comuna = cliente.get().getComuna();
        }

        return new PerfilResponse(u.getId(), u.getNombreUsuario(), u.getPrimerNombre(), u.getApePaterno(),
                u.getTelefono(), u.getCorreo(), u.getFechaNacimiento(), rol,
                tipoCliente, region, comuna, cargo, sucursal);
    }
}
