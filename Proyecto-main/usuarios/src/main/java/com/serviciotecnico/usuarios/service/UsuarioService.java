package com.serviciotecnico.usuarios.service;

import com.serviciotecnico.usuarios.dto.UsuarioRequest;
import com.serviciotecnico.usuarios.dto.UsuarioCompletoResponse;
import com.serviciotecnico.usuarios.dto.ComputadorDTO;
import com.serviciotecnico.usuarios.dto.MantencionDTO;
import com.serviciotecnico.usuarios.dto.TipoServicioDTO;
import com.serviciotecnico.usuarios.model.Usuario;
import com.serviciotecnico.usuarios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * Servicio de Usuario que contiene la logica de negocio.
 * Maneja las operaciones CRUD y validaciones relacionadas con usuarios.
 */
@Service
public class UsuarioService {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioService.class);
    private final UsuarioRepository usuarioRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Obtiene un usuario con el detalle completo de sus computadores y mantenciones.
     *
     * @param rut RUT del usuario
     * @return UsuarioCompletoResponse con todos los detalles
     */
    public UsuarioCompletoResponse obtenerUsuarioCompleto(String rut) {
        logger.info("Obteniendo usuario completo con RUT: {}", rut);
        Usuario usuario = obtenerPorRut(rut); // Valida si el usuario existe

        // Obtener todos los tipos de servicio
        List<TipoServicioDTO> tiposServicio = new java.util.ArrayList<>();
        try {
            String tipoServicioUrl = "http://localhost:8082/api/tiposervicios";
            TipoServicioDTO[] tipos = restTemplate.getForObject(tipoServicioUrl, TipoServicioDTO[].class);
            if (tipos != null) {
                tiposServicio.addAll(java.util.Arrays.asList(tipos));
            }
        } catch (Exception e) {
            logger.error("Error al obtener tipos de servicio: {}", e.getMessage());
        }

        List<ComputadorDTO> computadoresDTO = new java.util.ArrayList<>();
        try {
            // Obtener computadores del servicio de computador
            String computadorUrl = "http://localhost:8080/api/computadores/cliente/" + rut;
            ComputadorDTO[] computadores = restTemplate.getForObject(computadorUrl, ComputadorDTO[].class);
            if (computadores != null) {
                for (ComputadorDTO pc : computadores) {
                    // Obtener tickets de mantencion de cada computador
                    List<MantencionDTO> mantenciones = new java.util.ArrayList<>();
                    try {
                        String mantencionUrl = "http://localhost:8084/api/mantenciones/pc/" + pc.getIdPc();
                        MantencionDTO[] tickets = restTemplate.getForObject(mantencionUrl, MantencionDTO[].class);
                        if (tickets != null) {
                            for (MantencionDTO ticket : tickets) {
                                TipoServicioDTO detalle = encontrarDetalleTipoServicio(ticket.getTipoServicio(), tiposServicio);
                                ticket.setTipoServicioDetalle(detalle);
                                mantenciones.add(ticket);
                            }
                        }
                    } catch (Exception e) {
                        logger.error("Error al obtener mantenciones para PC {}: {}", pc.getIdPc(), e.getMessage());
                    }
                    pc.setMantenciones(mantenciones);
                    computadoresDTO.add(pc);
                }
            }
        } catch (Exception e) {
            logger.error("Error al obtener computadores para RUT {}: {}", rut, e.getMessage());
        }

        return UsuarioCompletoResponse.builder()
                .rut(usuario.getRut())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .gmail(usuario.getGmail())
                .telefono(usuario.getTelefono())
                .computadores(computadoresDTO)
                .build();
    }

    /**
     * Obtiene todos los usuarios con el detalle completo de sus computadores y mantenciones.
     *
     * @return Lista de UsuarioCompletoResponse
     */
    public List<UsuarioCompletoResponse> obtenerTodosCompleto() {
        logger.info("Obteniendo todos los usuarios completos");
        List<Usuario> usuarios = usuarioRepository.findAll();
        List<UsuarioCompletoResponse> responses = new java.util.ArrayList<>();

        // Obtener todos los tipos de servicio una sola vez
        List<TipoServicioDTO> tiposServicio = new java.util.ArrayList<>();
        try {
            String tipoServicioUrl = "http://localhost:8082/api/tiposervicios";
            TipoServicioDTO[] tipos = restTemplate.getForObject(tipoServicioUrl, TipoServicioDTO[].class);
            if (tipos != null) {
                tiposServicio.addAll(java.util.Arrays.asList(tipos));
            }
        } catch (Exception e) {
            logger.error("Error al obtener tipos de servicio: {}", e.getMessage());
        }

        for (Usuario u : usuarios) {
            List<ComputadorDTO> computadoresDTO = new java.util.ArrayList<>();
            try {
                String computadorUrl = "http://localhost:8080/api/computadores/cliente/" + u.getRut();
                ComputadorDTO[] computadores = restTemplate.getForObject(computadorUrl, ComputadorDTO[].class);
                if (computadores != null) {
                    for (ComputadorDTO pc : computadores) {
                        List<MantencionDTO> mantenciones = new java.util.ArrayList<>();
                        try {
                            String mantencionUrl = "http://localhost:8084/api/mantenciones/pc/" + pc.getIdPc();
                            MantencionDTO[] tickets = restTemplate.getForObject(mantencionUrl, MantencionDTO[].class);
                            if (tickets != null) {
                                for (MantencionDTO ticket : tickets) {
                                    TipoServicioDTO detalle = encontrarDetalleTipoServicio(ticket.getTipoServicio(), tiposServicio);
                                    ticket.setTipoServicioDetalle(detalle);
                                    mantenciones.add(ticket);
                                }
                            }
                        } catch (Exception e) {
                            logger.error("Error al obtener mantenciones para PC {}: {}", pc.getIdPc(), e.getMessage());
                        }
                        pc.setMantenciones(mantenciones);
                        computadoresDTO.add(pc);
                    }
                }
            } catch (Exception e) {
                logger.error("Error al obtener computadores para RUT {}: {}", u.getRut(), e.getMessage());
            }

            responses.add(UsuarioCompletoResponse.builder()
                    .rut(u.getRut())
                    .nombre(u.getNombre())
                    .apellido(u.getApellido())
                    .gmail(u.getGmail())
                    .telefono(u.getTelefono())
                    .computadores(computadoresDTO)
                    .build());
        }
        return responses;
    }

    /**
     * Obtiene todos los usuarios registrados.
     * 
     * @return Lista de usuarios
     */
    public List<Usuario> obtenerTodos() {
        logger.info("Obteniendo todos los usuarios");
        return usuarioRepository.findAll();
    }

    /**
     * Obtiene un usuario por su RUT.
     * 
     * @param rut RUT del usuario
     * @return Usuario encontrado
     * @throws ResponseStatusException si no existe el usuario
     */
    public Usuario obtenerPorRut(String rut) {
        logger.info("Obteniendo usuario con RUT: {}", rut);
        return usuarioRepository.findById(rut)
                .orElseThrow(() -> {
                    logger.warn("Usuario no encontrado con RUT: {}", rut);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
                });
    }

    /**
     * Crea un nuevo usuario.
     * 
     * @param request Datos del usuario a crear
     * @return Usuario creado
     * @throws ResponseStatusException si el RUT es invalido o ya existe
     */
    public Usuario crearUsuario(UsuarioRequest request) {
        String rut = request.getRut().toUpperCase();
        if (!esRutValido(rut)) {
            logger.error("Intento de crear usuario con RUT invalido: {}", rut);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "RUT inválido");
        }
        if (usuarioRepository.existsById(rut)) {
            logger.warn("Intento de crear usuario que ya existe: {}", rut);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }
        Usuario usuario = Usuario.builder()
                .rut(rut)
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .gmail(request.getGmail())
                .telefono(request.getTelefono())
                .build();
        Usuario guardado = usuarioRepository.save(usuario);
        logger.info("Usuario creado exitosamente con RUT: {}", guardado.getRut());
        return guardado;
    }

    /**
     * Actualiza los datos de un usuario existente.
     * 
     * @param rut     RUT del usuario
     * @param request Nuevos datos del usuario
     * @return Usuario actualizado
     * @throws ResponseStatusException si no existe, RUT invalido o no coincide
     */
    public Usuario actualizarUsuario(String rut, UsuarioRequest request) {
        logger.info("Actualizando usuario con RUT: {}", rut);
        Usuario usuarioExistente = obtenerPorRut(rut);
        if (!request.getRut().equalsIgnoreCase(rut)) {
            logger.error("RUT de solicitud no coincide con RUT de ruta: {} vs {}", request.getRut(), rut);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El RUT de la solicitud no coincide con el RUT de la ruta");
        }
        if (!esRutValido(rut)) {
            logger.error("Intento de actualizar usuario con RUT invalido: {}", rut);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "RUT inválido");
        }
        usuarioExistente.setNombre(request.getNombre());
        usuarioExistente.setApellido(request.getApellido());
        usuarioExistente.setGmail(request.getGmail());
        usuarioExistente.setTelefono(request.getTelefono());
        usuarioRepository.save(usuarioExistente);
        logger.info("Usuario actualizado exitosamente con RUT: {}", rut);
        return usuarioExistente;
    }

    /**
     * Elimina un usuario por su RUT.
     * 
     * @param rut RUT del usuario a eliminar
     * @throws ResponseStatusException si no existe el usuario
     */
    public void eliminarUsuario(String rut) {
        logger.info("Eliminando usuario con RUT: {}", rut);
        obtenerPorRut(rut); // Valida que exista
        usuarioRepository.deleteById(rut);
        logger.info("Usuario eliminado exitosamente con RUT: {}", rut);
    }

    private boolean esRutValido(String rut) {
        if (rut == null || !rut.matches("^\\d{7,8}-[0-9Kk]$")) {
            return false;
        }
        String[] partes = rut.split("-");
        String cuerpo = partes[0];
        char dv = Character.toUpperCase(partes[1].charAt(0));
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        char dvCalculado = resto == 11 ? '0' : resto == 10 ? 'K' : Character.forDigit(resto, 10);
        return dv == dvCalculado;
    }

    private TipoServicioDTO encontrarDetalleTipoServicio(String enumValue, List<TipoServicioDTO> tiposServicio) {
        if (enumValue == null) return null;
        String mappedDbName = switch (enumValue) {
            case "LIMPIEZA_SUPERFICIAL" -> "Limpieza Superficial";
            case "LIMPIEZA_PROFUNDA" -> "Limpieza Profunda";
            case "REPARACION" -> "Reparación";
            case "MEJORA" -> "Mejora (Upgrade)";
            case "OPTIMIZACION" -> "Optimización";
            default -> enumValue;
        };
        return tiposServicio.stream()
                .filter(t -> t.getNombre() != null && t.getNombre().equalsIgnoreCase(mappedDbName))
                .findFirst()
                .orElse(null);
    }
}
