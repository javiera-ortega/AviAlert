package com.avialert.usuarios.service;

import com.avialert.usuarios.dto.*;
import com.avialert.usuarios.exception.AccesoDenegadoException;
import com.avialert.usuarios.exception.ConflictoException;
import com.avialert.usuarios.exception.NoAutorizadoException;
import com.avialert.usuarios.exception.ReglaNegocioException;
import com.avialert.usuarios.model.Permiso;
import com.avialert.usuarios.model.Rol;
import com.avialert.usuarios.model.Usuario;
import com.avialert.usuarios.repository.RolRepository;
import com.avialert.usuarios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;

/** Registro, inicio de sesion por token, recuperacion de contraseña y control de permisos. */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    static final int MAX_INTENTOS_CODIGO = 5;
    static final String MENSAJE_RECUPERACION = "Si el correo está registrado, te enviamos un código de 6 dígitos";

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder encoder;
    private final long minutosValidez;
    private final boolean modoDemo;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UsuarioRepository usuarios,
                       RolRepository roles,
                       PasswordEncoder encoder,
                       @Value("${avialert.recuperacion.minutos-validez:15}") long minutosValidez,
                       @Value("${avialert.recuperacion.modo-demo:false}") boolean modoDemo) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.encoder = encoder;
        this.minutosValidez = minutosValidez;
        this.modoDemo = modoDemo;
    }

    /** Registro publico: la cuenta se crea con el rol de menor privilegio (OPERARIO). */
    @Transactional
    public SesionResponse registrar(RegistroRequest req) {
        String email = normalizarEmail(req.email());
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo");
        }
        Rol operario = roles.findByCodigo(Rol.OPERARIO)
                .orElseThrow(() -> new ReglaNegocioException("No existe el rol OPERARIO en la base de datos"));

        Usuario u = new Usuario();
        u.setNombre(req.nombre().trim());
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRol(operario);
        u.setActivo(true);
        u.setCreadoEn(System.currentTimeMillis());
        u.setTokenSesion(nuevoToken());
        Usuario guardado = usuarios.save(u);
        return new SesionResponse(guardado.getTokenSesion(), UsuarioResponse.de(guardado));
    }

    @Transactional
    public SesionResponse login(LoginRequest req) {
        Usuario u = usuarios.findByEmailIgnoreCase(normalizarEmail(req.email()))
                .filter(encontrado -> encoder.matches(req.password(), encontrado.getPasswordHash()))
                .orElseThrow(() -> new NoAutorizadoException("Correo o contraseña incorrectos"));
        if (!u.isActivo()) {
            throw new AccesoDenegadoException("Tu cuenta está desactivada. Contacta al administrador.");
        }
        u.setTokenSesion(nuevoToken());
        usuarios.save(u);
        return new SesionResponse(u.getTokenSesion(), UsuarioResponse.de(u));
    }

    @Transactional
    public void logout(Usuario usuario) {
        usuarios.findById(usuario.getId()).ifPresent(u -> {
            u.setTokenSesion(null);
            usuarios.save(u);
        });
    }

    /**
     * Genera un codigo de 6 digitos valido por unos minutos. La respuesta es la misma exista o no
     * el correo (asi nadie puede averiguar que correos estan registrados).
     */
    @Transactional
    public RecuperacionResponse solicitarRecuperacion(RecuperarRequest req) {
        String email = normalizarEmail(req.email());
        Optional<Usuario> encontrado = usuarios.findByEmailIgnoreCase(email).filter(Usuario::isActivo);
        if (encontrado.isEmpty()) {
            return new RecuperacionResponse(MENSAJE_RECUPERACION, null);
        }
        Usuario u = encontrado.get();
        String codigo = String.format("%06d", random.nextInt(1_000_000));
        u.setCodigoRecuperacionHash(encoder.encode(codigo));
        u.setCodigoRecuperacionExpira(System.currentTimeMillis() + minutosValidez * 60_000L);
        u.setIntentosRecuperacion(0);
        usuarios.save(u);

        if (modoDemo) {
            // Simula el envio del correo: en produccion aqui se llamaria a un servicio de email.
            log.info("[RECUPERACION] Código para {}: {} (válido {} min)", email, codigo, minutosValidez);
            return new RecuperacionResponse(MENSAJE_RECUPERACION, codigo);
        }
        return new RecuperacionResponse(MENSAJE_RECUPERACION, null);
    }

    /** noRollbackFor: aunque el codigo sea incorrecto, el contador de intentos debe quedar guardado. */
    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public void restablecer(RestablecerRequest req) {
        Usuario u = usuarios.findByEmailIgnoreCase(normalizarEmail(req.email()))
                .orElseThrow(() -> new ReglaNegocioException("Código inválido o vencido"));

        Long expira = u.getCodigoRecuperacionExpira();
        if (u.getCodigoRecuperacionHash() == null || expira == null || expira < System.currentTimeMillis()) {
            throw new ReglaNegocioException("Código inválido o vencido. Solicita uno nuevo.");
        }
        if (u.getIntentosRecuperacion() >= MAX_INTENTOS_CODIGO) {
            limpiarCodigo(u);
            usuarios.save(u);
            throw new ReglaNegocioException("Demasiados intentos. Solicita un código nuevo.");
        }
        if (!encoder.matches(req.codigo(), u.getCodigoRecuperacionHash())) {
            u.setIntentosRecuperacion(u.getIntentosRecuperacion() + 1);
            usuarios.save(u);
            throw new ReglaNegocioException("Código incorrecto");
        }
        u.setPasswordHash(encoder.encode(req.nuevaPassword()));
        limpiarCodigo(u);
        u.setTokenSesion(null); // cierra cualquier sesion abierta con la contraseña anterior
        usuarios.save(u);
    }

    /** Lee el header "Authorization: Bearer <token>" y devuelve el usuario dueño de la sesion. */
    public Usuario autenticar(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new NoAutorizadoException("Debes iniciar sesión");
        }
        String token = authorization.substring("Bearer ".length()).trim();
        Usuario u = usuarios.findByTokenSesion(token)
                .orElseThrow(() -> new NoAutorizadoException("Sesión expirada. Vuelve a iniciar sesión."));
        if (!u.isActivo()) {
            throw new AccesoDenegadoException("Tu cuenta está desactivada. Contacta al administrador.");
        }
        return u;
    }

    /** Autentica y ademas exige que el rol del usuario tenga el permiso indicado. */
    public Usuario exigirPermiso(String authorization, Permiso permiso) {
        Usuario u = autenticar(authorization);
        if (!u.getRol().tiene(permiso)) {
            throw new AccesoDenegadoException("Tu rol no tiene permiso para esta acción");
        }
        return u;
    }

    public static String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private void limpiarCodigo(Usuario u) {
        u.setCodigoRecuperacionHash(null);
        u.setCodigoRecuperacionExpira(null);
        u.setIntentosRecuperacion(0);
    }

    private String nuevoToken() {
        byte[] bytes = new byte[24];
        random.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
