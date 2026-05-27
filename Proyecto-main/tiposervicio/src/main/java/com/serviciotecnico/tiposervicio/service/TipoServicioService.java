package com.serviciotecnico.tiposervicio.service;

import com.serviciotecnico.tiposervicio.dto.TipoServicioRequest;
import com.serviciotecnico.tiposervicio.model.TipoServicio;
import com.serviciotecnico.tiposervicio.repository.TipoServicioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Servicio de TipoServicio que contiene la logica de negocio.
 * Maneja las operaciones CRUD relacionadas con tipos de servicio.
 */
@Service
public class TipoServicioService {

    private static final Logger logger = LoggerFactory.getLogger(TipoServicioService.class);
    private final TipoServicioRepository tipoServicioRepository;

    public TipoServicioService(TipoServicioRepository tipoServicioRepository) {
        this.tipoServicioRepository = tipoServicioRepository;
    }

    /**
     * Obtiene todos los tipos de servicio.
     * 
     * @return Lista de tipos de servicio
     */
    public List<TipoServicio> listarTodos() {
        logger.info("Obteniendo todos los tipos de servicio");
        return tipoServicioRepository.findAll();
    }

    /**
     * Obtiene un tipo de servicio por su ID.
     * 
     * @param id ID del tipo de servicio
     * @return Tipo de servicio encontrado
     * @throws ResponseStatusException si no existe
     */
    public TipoServicio obtenerPorId(Long id) {
        logger.info("Obteniendo tipo de servicio con ID: {}", id);
        return tipoServicioRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Tipo de servicio no encontrado con ID: {}", id);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de servicio no encontrado");
                });
    }

    /**
     * Crea un nuevo tipo de servicio.
     * 
     * @param request Datos del tipo de servicio
     * @return Tipo de servicio creado
     */
    public TipoServicio crearTipoServicio(TipoServicioRequest request) {
        logger.info("Creando nuevo tipo de servicio: {}", request.getNombre());
        TipoServicio tipoServicio = TipoServicio.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .costoBase(request.getCostoBase())
                .build();
        TipoServicio guardado = tipoServicioRepository.save(tipoServicio);
        logger.info("Tipo de servicio creado exitosamente con ID: {}", guardado.getId());
        return guardado;
    }

    /**
     * Actualiza un tipo de servicio existente.
     * 
     * @param id      ID del tipo de servicio
     * @param request Nuevos datos
     * @return Tipo de servicio actualizado
     * @throws ResponseStatusException si no existe
     */
    public TipoServicio actualizarTipoServicio(Long id, TipoServicioRequest request) {
        logger.info("Actualizando tipo de servicio con ID: {}", id);
        TipoServicio existente = obtenerPorId(id);
        existente.setNombre(request.getNombre());
        existente.setDescripcion(request.getDescripcion());
        existente.setCostoBase(request.getCostoBase());
        tipoServicioRepository.save(existente);
        logger.info("Tipo de servicio actualizado exitosamente con ID: {}", id);
        return existente;
    }

    /**
     * Elimina un tipo de servicio por su ID.
     * 
     * @param id ID del tipo de servicio a eliminar
     * @throws ResponseStatusException si no existe
     */
    public void eliminarTipoServicio(Long id) {
        logger.info("Eliminando tipo de servicio con ID: {}", id);
        obtenerPorId(id); // Valida que exista
        tipoServicioRepository.deleteById(id);
        logger.info("Tipo de servicio eliminado exitosamente con ID: {}", id);
    }
}
