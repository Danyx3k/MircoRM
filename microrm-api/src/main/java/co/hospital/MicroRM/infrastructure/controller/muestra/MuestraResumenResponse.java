package co.hospital.MicroRM.infrastructure.controller.muestra;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MuestraResumenResponse(
		UUID id,
		String numeroLaboratorio,
		String tipoMuestra,
		String estado,
		String sitioAnatomico,
		@Schema(description = "Fecha y hora de toma en America/Bogota (ISO-8601 con offset -05:00)", example = "2026-06-01T00:11:00-05:00")
		OffsetDateTime fechaHoraToma) {
}
