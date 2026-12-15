package com.avialert.usuarios.service;

import com.avialert.usuarios.dto.PermisoResponse;
import com.avialert.usuarios.dto.RolRequest;
import com.avialert.usuarios.dto.RolResponse;
import com.avialert.usuarios.exception.ConflictoException;
import com.avialert.usuarios.exception.RecursoNoEncontradoException;
import com.avialert.usuarios.exception.ReglaNegocioException;
import com.avialert.usuarios.model.Permiso;
import com.avialert.usuarios.model.Rol;
import com.avialert.usuarios.repository.RolRepository;
import com.avialert.usuarios.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class RolService {

    private final RolRepository roles;
    private final UsuarioRepository usuarios;

    public RolService(RolRepository roles, UsuarioRepository usuarios) {
        this.roles = roles;
        this.usuarios = usuarios;
    }

    public List<RolResponse> listar() {
        return roles.findAllByOrderByIdAsc().stream()
                .map(r -> RolResponse.de(r, usuarios.countByRolId(r.getId())))
                .toList();
    }

    public RolResponse obtener(Long id) {
        Rol r = obtenerEntidad(id);
        return RolResponse.de(r, usuarios.countByRolId(id));
    }

    public Rol obtenerEntidad(Long id) {
        return roles.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol " + id + " no existe"));
    }

    public List<PermisoResponse> permisos() {
        return Arrays.stream(Permiso.values()).map(PermisoResponse::de).toList();
    }

    @Transactional
    public RolResponse crear(RolRequest req) {
        String codigo = generarCodigo(req.nombre());
        if (codigo.isEmpty()) {
            throw new ReglaNegocioException("El nombre debe contener letras");
        }
        if (roles.existsByCodigo(codigo)) {
            throw new ConflictoException("Ya existe un rol con ese nombre");
        }
        Rol r = new Rol();
        r.setCodigo(codigo);
        r.setNombre(req.nombre().trim());
        r.setDescripcion(limpiar(req.descripcion()));
        r.setPermisosSet(convertirPermisos(req.permisos()));
        r.setSistema(false);
        return RolResponse.de(roles.save(r), 0);
    }

    /** El codigo no cambia al editar: asi las referencias (y los roles base) se mantienen estables. */
    @Transactional
    public RolResponse actualizar(Long id, RolRequest req) {
        Rol r = obtenerEntidad(id);
        Set<Permiso> permisos = convertirPermisos(req.permisos());
        if (Rol.ADMINISTRADOR.equals(r.getCodigo()) && !permisos.contains(Permiso.GESTIONAR_USUARIOS)) {
            throw new ReglaNegocioException("El rol Administrador debe conservar el permiso de administrar usuarios");
        }
        r.setNombre(req.nombre().trim());
        r.setDescripcion(limpiar(req.descripcion()));
        r.setPermisosSet(permisos);
        return RolResponse.de(roles.save(r), usuarios.countByRolId(id));
    }

    @Transactional
    public void eliminar(Long id) {
        Rol r = obtenerEntidad(id);
        if (r.isSistema()) {
            throw new ReglaNegocioException("Los roles base del sistema no se pueden eliminar");
        }
        long asignados = usuarios.countByRolId(id);
        if (asignados > 0) {
            throw new ConflictoException("El rol tiene " + asignados + " usuario(s) asignado(s). Reasígnalos antes de eliminarlo.");
        }
        roles.delete(r);
    }

    /** "Jefe de turno" -> "JEFE_DE_TURNO" (sin tildes ni simbolos, maximo 30 caracteres). */
    public static String generarCodigo(String nombre) {
        if (nombre == null) return "";
        String sinTildes = Normalizer.normalize(nombre, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String codigo = sinTildes.trim().toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        return codigo.length() > 30 ? codigo.substring(0, 30) : codigo;
    }

    private Set<Permiso> convertirPermisos(List<String> codigos) {
        Set<Permiso> set = EnumSet.noneOf(Permiso.class);
        for (String codigo : codigos) {
            try {
                set.add(Permiso.valueOf(codigo.trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                throw new ReglaNegocioException("Permiso desconocido: " + codigo);
            }
        }
        if (set.isEmpty()) {
            throw new ReglaNegocioException("Selecciona al menos un permiso");
        }
        return set;
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
