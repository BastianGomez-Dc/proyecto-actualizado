package com.serviciotecnico.computador.service;

import com.serviciotecnico.computador.dto.ComputadorRequest;
import com.serviciotecnico.computador.model.Computador;
import com.serviciotecnico.computador.repository.ComputadorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/**
 * Servicio de Computador que contiene la logica de negocio.
 * Maneja las operaciones CRUD y validaciones relacionadas con computadores.
 */
@Service
public class ComputadorService {

    private static final Logger logger = LoggerFactory.getLogger(ComputadorService.class);
    private final ComputadorRepository computadorRepository;

    public ComputadorService(ComputadorRepository computadorRepository) {
        this.computadorRepository = computadorRepository;
    }

    /**
     * Obtiene todos los computadores registrados.
     * 
     * @return Lista de computadores
     */
    public List<Computador> obtenerTodos() {
        logger.info("Obteniendo todos los computadores");
        return computadorRepository.findAll();
    }

    /**
     * Obtiene un computador por su ID.
     * 
     * @param id UUID del computador
     * @return Computador encontrado
     * @throws ResponseStatusException si no existe el computador
     */
    public Computador obtenerPorId(UUID id) {
        logger.info("Obteniendo computador con ID: {}", id);
        return computadorRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Computador no encontrado con ID: {}", id);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Computador no encontrado");
                });
    }

    /**
     * Obtiene computadores por RUT del dueno.
     * 
     * @param rutDueno RUT del propietario
     * @return Lista de computadores del dueno
     */
    public List<Computador> obtenerPorRutDueno(String rutDueno) {
        logger.info("Obteniendo computadores del dueno con RUT: {}", rutDueno);
        return computadorRepository.findByRutDueno(rutDueno);
    }

    /**
     * Crea un nuevo computador.
     * 
     * @param request Datos del computador a crear
     * @return Computador creado
     * @throws ResponseStatusException si el RUT es invalido
     */
    public Computador crearComputador(ComputadorRequest request) {
        String rut = request.getRutDueno().toUpperCase();
        if (!esRutValido(rut)) {
            logger.error("Intento de crear computador con RUT invalido: {}", rut);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "RUT inválido");
        }
        Computador computador = Computador.builder()
                .rutDueno(rut)
                .componentes(request.getComponentes())
                .build();
        Computador guardado = computadorRepository.save(computador);
        logger.info("Computador creado exitosamente con ID: {}", guardado.getIdPc());
        return guardado;
    }

    /**
     * Actualiza los datos de un computador existente.
     * 
     * @param id      UUID del computador
     * @param request Nuevos datos del computador
     * @return Computador actualizado
     * @throws ResponseStatusException si no existe o el RUT es invalido
     */
    public Computador actualizarComputador(UUID id, ComputadorRequest request) {
        logger.info("Actualizando computador con ID: {}", id);
        Computador existente = obtenerPorId(id);
        String rut = request.getRutDueno().toUpperCase();
        if (!esRutValido(rut)) {
            logger.error("Intento de actualizar computador {} con RUT invalido: {}", id, rut);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "RUT inválido");
        }
        existente.setRutDueno(rut);
        existente.setComponentes(request.getComponentes());
        computadorRepository.save(existente);
        logger.info("Computador actualizado exitosamente con ID: {}", id);
        return existente;
    }

    /**
     * Elimina un computador por su ID.
     * 
     * @param id UUID del computador a eliminar
     * @throws ResponseStatusException si no existe el computador
     */
    public void eliminarComputador(UUID id) {
        logger.info("Eliminando computador con ID: {}", id);
        obtenerPorId(id); // Valida que exista
        computadorRepository.deleteById(id);
        logger.info("Computador eliminado exitosamente con ID: {}", id);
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
}
