package com.serviciotecnico.mantencion.service;

import com.serviciotecnico.mantencion.dto.MantencionRequest;
import com.serviciotecnico.mantencion.model.MantencionTicket;
import com.serviciotecnico.mantencion.model.TipoServicioEnum;
import com.serviciotecnico.mantencion.repository.MantencionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Servicio de Mantencion que contiene la logica de negocio.
 * Maneja las operaciones CRUD y cambios de estado de tickets de mantencion.
 */
@Service
public class MantencionService {

	private static final Logger logger = LoggerFactory.getLogger(MantencionService.class);
	private final MantencionRepository mantencionRepository;

	public MantencionService(MantencionRepository mantencionRepository) {
		this.mantencionRepository = mantencionRepository;
	}

	/**
	 * Obtiene todos los tickets de mantencion registrados.
	 * 
	 * @return Lista de tickets
	 */
	public List<MantencionTicket> listarTodos() {
		logger.info("Obteniendo todos los tickets de mantencion");
		return mantencionRepository.findAll();
	}

	/**
	 * Obtiene un ticket por su ID.
	 * 
	 * @param id UUID del ticket
	 * @return Ticket encontrado
	 * @throws ResponseStatusException si no existe el ticket
	 */
	public MantencionTicket obtenerPorId(UUID id) {
		logger.info("Obteniendo ticket de mantencion con ID: {}", id);
		return mantencionRepository.findById(id)
				.orElseThrow(() -> {
					logger.warn("Ticket de mantencion no encontrado con ID: {}", id);
					return new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket de mantención no encontrado");
				});
	}

	/**
	 * Obtiene los tickets de mantencion asociados a un PC.
	 * 
	 * @param idPc UUID del computador
	 * @return Lista de tickets
	 */
	public List<MantencionTicket> obtenerPorIdPc(UUID idPc) {
		logger.info("Obteniendo tickets de mantencion para PC con ID: {}", idPc);
		return mantencionRepository.findByIdPc(idPc);
	}

	/**
	 * Crea un nuevo ticket de mantencion.
	 * 
	 * @param request Datos del ticket
	 * @return Ticket creado
	 */
	public MantencionTicket crearTicket(MantencionRequest request) {
		logger.info("Creando nuevo ticket de mantencion para PC: {}", request.getIdPc());
		double costo = calcularCosto(request.getTipoServicio());
		MantencionTicket ticket = MantencionTicket.builder()
				.idPc(request.getIdPc())
				.motivo(request.getMotivo())
				.tipoServicio(request.getTipoServicio())
				.costoTotal(costo)
				.fechaEntrada(LocalDateTime.now())
				.estado("PENDIENTE")
				.build();
		MantencionTicket guardado = mantencionRepository.save(ticket);
		logger.info("Ticket de mantencion creado exitosamente con ID: {}", guardado.getIdTicket());
		return guardado;
	}

	/**
	 * Marca un ticket como completado.
	 * 
	 * @param id UUID del ticket
	 * @return Ticket actualizado
	 * @throws ResponseStatusException si no existe el ticket
	 */
	public MantencionTicket completarTicket(UUID id) {
		logger.info("Marcando ticket como completado: {}", id);
		MantencionTicket ticket = obtenerPorId(id);
		ticket.setEstado("COMPLETADO");
		mantencionRepository.save(ticket);
		logger.info("Ticket completado exitosamente con ID: {}", id);
		return ticket;
	}

	/**
	 * Actualiza los datos de un ticket existente.
	 * 
	 * @param id      UUID del ticket
	 * @param request Nuevos datos
	 * @return Ticket actualizado
	 * @throws ResponseStatusException si no existe el ticket
	 */
	public MantencionTicket actualizarTicket(UUID id, MantencionRequest request) {
		logger.info("Actualizando ticket de mantencion con ID: {}", id);
		MantencionTicket ticket = obtenerPorId(id);
		double costo = calcularCosto(request.getTipoServicio());
		ticket.setMotivo(request.getMotivo());
		ticket.setTipoServicio(request.getTipoServicio());
		ticket.setCostoTotal(costo);
		mantencionRepository.save(ticket);
		logger.info("Ticket actualizado exitosamente con ID: {}", id);
		return ticket;
	}

	/**
	 * Elimina un ticket de mantencion.
	 * 
	 * @param id UUID del ticket a eliminar
	 * @throws ResponseStatusException si no existe el ticket
	 */
	public void eliminarTicket(UUID id) {
		logger.info("Eliminando ticket de mantencion con ID: {}", id);
		obtenerPorId(id); // Valida que exista
		mantencionRepository.deleteById(id);
		logger.info("Ticket eliminado exitosamente con ID: {}", id);
	}

	private double calcularCosto(TipoServicioEnum tipoServicio) {
		return switch (tipoServicio) {
			case LIMPIEZA_SUPERFICIAL -> 25000.0;
			case LIMPIEZA_PROFUNDA -> 45000.0;
			case REPARACION -> 60000.0;
			case MEJORA -> 80000.0;
			case OPTIMIZACION -> 30000.0;
		};
	}
}
