package co.hospital.MicroRM.infrastructure.controller.muestra;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

/**
 * Cuerpo HTTP para registro/actualización de muestra (capa presentación).
 */
public record RegisterMuestraRequest(
		@NotNull UUID idPaciente,
		@NotNull UUID idTipoMuestra,
		@NotNull UUID idSitioAnatomico,
		@NotNull
		@Schema(description = "Instante de toma (ISO-8601 con Z u offset). Se persiste como un solo instante en el tiempo (UTC en BD).")
		Instant fechaHoraToma) {
}
