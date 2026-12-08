package cl.duoc.unimarket.service;

import cl.duoc.unimarket.dto.PerfilRequest;
import cl.duoc.unimarket.dto.UsuarioAdminRequest;
import cl.duoc.unimarket.dto.UsuarioResponse;
import cl.duoc.unimarket.exception.ApiException;
import cl.duoc.unimarket.model.Rol;
import cl.duoc.unimarket.model.Usuario;
import cl.duoc.unimarket.repository.BoletaRepository;
import cl.duoc.unimarket.repository.CalificacionRepository;
import cl.duoc.unimarket.repository.ProductoRepository;
import cl.duoc.unimarket.repository.UsuarioRepository;
import cl.duoc.unimarket.security.SesionActual;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    static final int LARGO_MINIMO_CONTRASENA = 6;

    private final UsuarioRepository usuarios;
    private final ProductoRepository productos;
    private final BoletaRepository boletas;
    private final CalificacionRepository calificaciones;
    private final PasswordEncoder encoder;
    private final SesionActual sesion;

    public UsuarioService(UsuarioRepository usuarios, ProductoRepository productos, BoletaRepository boletas,
                          CalificacionRepository calificaciones, PasswordEncoder encoder, SesionActual sesion) {
        this.usuarios = usuarios;
        this.productos = productos;
        this.boletas = boletas;
        this.calificaciones = calificaciones;
        this.encoder = encoder;
        this.sesion = sesion;
    }

    public List<UsuarioResponse> listar() {
        return usuarios.findAllByOrderByCreadoEnAsc().stream().map(UsuarioResponse::desde).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    public UsuarioResponse obtenerPorCorreo(String correo) {
        return usuarios.findByCorreoIgnoreCase(Textos.correo(correo))
                .map(UsuarioResponse::desde)
                .orElseThrow(() -> ApiException.noEncontrado("No se encontró la cuenta."));
    }

    /** Alta desde el panel de administracion (puede asignar cualquier rol). */
    @Transactional
    public UsuarioResponse crear(UsuarioAdminRequest datos) {
        String correo = Textos.correo(datos.correo());
        if (!Textos.correoValido(correo)) throw ApiException.datosInvalidos("Ingresa un correo válido.");
        String contrasena = datos.contrasena() == null ? "" : datos.contrasena();
        if (contrasena.length() < LARGO_MINIMO_CONTRASENA) {
            throw ApiException.datosInvalidos("La contraseña debe tener al menos 6 caracteres.");
        }
        if (usuarios.existsByCorreoIgnoreCase(correo)) throw ApiException.conflicto("Ya existe una cuenta con ese correo.");

        Usuario nuevo = new Usuario();
        nuevo.setNombre(Textos.limpio(datos.nombre()));
        nuevo.setNombreUsuario(Textos.limpio(datos.nombreUsuario()));
        nuevo.setCorreo(correo);
        nuevo.setContrasena(encoder.encode(contrasena));
        nuevo.setUniversidad(Textos.limpio(datos.universidad()));
        nuevo.setRol(Rol.desdeTexto(datos.rol()));
        return UsuarioResponse.desde(usuarios.save(nuevo));
    }

    /** Edicion desde el panel. El correo no se cambia; la contraseña solo si viene con texto. */
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioAdminRequest datos) {
        Usuario usuario = buscar(id);
        Rol rolNuevo = Rol.desdeTexto(datos.rol());
        if (usuario.getRol() == Rol.ADMIN && rolNuevo != Rol.ADMIN && usuarios.countByRol(Rol.ADMIN) <= 1) {
            throw ApiException.conflicto("No puedes quitar el rol al único administrador.");
        }
        String contrasena = datos.contrasena() == null ? "" : datos.contrasena();
        if (!contrasena.isEmpty()) {
            if (contrasena.length() < LARGO_MINIMO_CONTRASENA) {
                throw ApiException.datosInvalidos("La contraseña debe tener al menos 6 caracteres.");
            }
            usuario.setContrasena(encoder.encode(contrasena));
        }
        String nombreAnterior = usuario.getNombre();
        usuario.setNombre(Textos.limpio(datos.nombre()));
        usuario.setNombreUsuario(Textos.limpio(datos.nombreUsuario()));
        usuario.setUniversidad(Textos.limpio(datos.universidad()));
        usuario.setRol(rolNuevo);
        Usuario guardado = usuarios.save(usuario);
        if (!guardado.getNombre().equals(nombreAnterior)) {
            productos.actualizarNombreVendedor(guardado.getId(), guardado.getNombre());
        }
        return UsuarioResponse.desde(guardado);
    }

    /** Elimina la cuenta. Sus productos y boletas se conservan sin el vinculo al usuario. */
    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = buscar(id);
        if (usuario.getRol() == Rol.ADMIN && usuarios.countByRol(Rol.ADMIN) <= 1) {
            throw ApiException.conflicto("No puedes eliminar al único administrador.");
        }
        productos.desvincularVendedor(id);
        boletas.desvincularUsuario(id);
        calificaciones.borrarDeUsuario(id);
        usuarios.delete(usuario);
    }

    /** Cada usuario edita su propio perfil (no puede cambiar su rol). */
    @Transactional
    public UsuarioResponse actualizarPerfil(PerfilRequest datos) {
        Usuario usuario = sesion.usuario();
        usuario.setNombre(Textos.limpio(datos.nombre()));
        usuario.setNombreUsuario(Textos.limpio(datos.nombreUsuario()));
        usuario.setUniversidad(Textos.limpio(datos.universidad()));
        Usuario guardado = usuarios.save(usuario);
        productos.actualizarNombreVendedor(guardado.getId(), guardado.getNombre());
        return UsuarioResponse.desde(guardado);
    }

    @Transactional
    public UsuarioResponse cambiarFoto(String foto) {
        Usuario usuario = sesion.usuario();
        usuario.setFoto(foto);
        return UsuarioResponse.desde(usuarios.save(usuario));
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> ApiException.noEncontrado("No se encontró la cuenta."));
    }
}
