package co.hospital.MicroRM.features.muestra.application.inputport.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de entrada del caso de uso para registro/actualización de muestra.
 */
public record RegisterMuestraInputTO(
		UUID idPaciente,
		UUID idTipoMuestra,
		UUID idSitioAnatomico,
		Instant fechaHoraToma) {
}
