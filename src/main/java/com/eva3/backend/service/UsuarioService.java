package com.eva3.backend.service;

import com.eva3.backend.model.Rol;
import com.eva3.backend.model.Usuario;
import com.eva3.backend.repository.BoletaRepository;
import com.eva3.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BoletaRepository boletaRepository;
    private final PasswordEncoder passwordEncoder;

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario obtener(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario obtenerPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    /** Registro público: siempre crea un CLIENTE. */
    public Usuario registrar(Usuario usuario) {
        usuario.setRol(Rol.CLIENTE);
        return guardarNuevo(usuario);
    }

    /** Creación por el ADMIN: puede asignar cualquier rol. */
    public Usuario crear(Usuario usuario) {
        if (usuario.getRol() == null) {
            usuario.setRol(Rol.CLIENTE);
        }
        return guardarNuevo(usuario);
    }

    /**
     * Actualiza los datos de un usuario. Los campos opcionales nuevos solo se
     * modifican si vienen en la petición, para no borrar datos por accidente
     * cuando el frontend envía únicamente nombre y rol.
     */
    public Usuario actualizar(Long id, Usuario datos) {
        Usuario existente = obtener(id);
        existente.setNombre(datos.getNombre());
        existente.setRol(datos.getRol());

        if (datos.getRun() != null && !datos.getRun().isBlank()) {
            String run = normalizarRun(datos.getRun());
            if (!run.equals(existente.getRun()) && usuarioRepository.existsByRun(run)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El RUN ya está registrado");
            }
            existente.setRun(run);
        }
        if (datos.getApellidos() != null)
            existente.setApellidos(datos.getApellidos());
        if (datos.getFechaNacimiento() != null)
            existente.setFechaNacimiento(datos.getFechaNacimiento());
        if (datos.getTelefono() != null)
            existente.setTelefono(datos.getTelefono());
        if (datos.getRegion() != null)
            existente.setRegion(datos.getRegion());
        if (datos.getComuna() != null)
            existente.setComuna(datos.getComuna());
        if (datos.getDireccion() != null)
            existente.setDireccion(datos.getDireccion());

        if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
            existente.setPassword(passwordEncoder.encode(datos.getPassword()));
        }
        return usuarioRepository.save(existente);
    }

    public void eliminar(Long id) {
        obtener(id);
        if (boletaRepository.existsByUsuarioId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar: el usuario tiene boletas registradas");
        }
        usuarioRepository.deleteById(id);
    }

    private Usuario guardarNuevo(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "El email ya está registrado");
        }
        if (usuario.getRun() != null && !usuario.getRun().isBlank()) {
            usuario.setRun(normalizarRun(usuario.getRun()));
            if (usuarioRepository.existsByRun(usuario.getRun())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "El RUN ya está registrado");
            }
        } else {
            usuario.setRun(null); // evita guardar "" y chocar con la restricción unique
        }
        usuario.setId(null);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return usuarioRepository.save(usuario);
    }

    private String normalizarRun(String run) {
        return run.trim().toUpperCase();
    }
}