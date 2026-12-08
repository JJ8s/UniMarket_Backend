package cl.duoc.unimarket.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock UsuarioRepository usuarios;
    @Mock ProductoRepository productos;
    @Mock BoletaRepository boletas;
    @Mock CalificacionRepository calificaciones;
    @Mock PasswordEncoder encoder;
    @Mock SesionActual sesion;
    @InjectMocks UsuarioService servicio;

    private Usuario admin() {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Admin");
        u.setCorreo("admin@unimarket.cl");
        u.setRol(Rol.ADMIN);
        return u;
    }

    @Test
    void noSePuedeEliminarAlUnicoAdministrador() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(admin()));
        when(usuarios.countByRol(Rol.ADMIN)).thenReturn(1L);

        assertThatThrownBy(() -> servicio.eliminar(1L))
                .isInstanceOf(ApiException.class)
                .hasMessage("No puedes eliminar al único administrador.");
        verify(usuarios, never()).delete(any());
    }

    @Test
    void noSePuedeQuitarElRolAlUnicoAdministrador() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(admin()));
        when(usuarios.countByRol(Rol.ADMIN)).thenReturn(1L);

        UsuarioAdminRequest cambio = new UsuarioAdminRequest("Admin", "", null, "", "", "cliente");
        assertThatThrownBy(() -> servicio.actualizar(1L, cambio))
                .hasMessage("No puedes quitar el rol al único administrador.");
    }

    @Test
    void crearUsuarioCifraLaContrasenaYAsignaElRol() {
        when(usuarios.existsByCorreoIgnoreCase("vende@correo.cl")).thenReturn(false);
        when(encoder.encode("clave123")).thenReturn("HASH");
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponse r = servicio.crear(
                new UsuarioAdminRequest("Vende", "@v", "  Vende@Correo.cl ", "clave123", "Duoc", "vendedor"));

        assertThat(r.correo()).isEqualTo("vende@correo.cl");
        assertThat(r.rol()).isEqualTo("vendedor");
    }

    @Test
    void crearUsuarioConCorreoRepetidoFalla() {
        when(usuarios.existsByCorreoIgnoreCase("admin@unimarket.cl")).thenReturn(true);

        assertThatThrownBy(() -> servicio.crear(
                new UsuarioAdminRequest("Otro", "", "admin@unimarket.cl", "clave123", "", "cliente")))
                .hasMessage("Ya existe una cuenta con ese correo.");
    }

    @Test
    void crearUsuarioConContrasenaCortaFalla() {
        assertThatThrownBy(() -> servicio.crear(
                new UsuarioAdminRequest("Otro", "", "otro@correo.cl", "123", "", "cliente")))
                .hasMessageContaining("al menos 6");
    }
}
