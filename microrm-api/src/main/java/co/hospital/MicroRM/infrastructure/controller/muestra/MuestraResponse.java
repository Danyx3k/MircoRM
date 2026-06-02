package co.hospital.MicroRM.infrastructure.controller.muestra;

import co.hospital.MicroRM.crossscutting.time.MicroRMBusinessTime;
import co.hospital.MicroRM.infrastructure.persistence.entity.MuestraEntity;
import co.hospital.MicroRM.infrastructure.persistence.sql.entity.MuestraJPAEntity;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(description = "Muestra de laboratorio (lectura)")
public record MuestraResponse(
		UUID id,
		String numeroLaboratorio,
		UUID idTipoMuestra,
		String tipoMuestra,
		UUID idSitioAnatomico,
		String sitioAnatomico,
		String estado,
		UUID idColaborador,
		@Schema(description = "Recepción en America/Bogota")
		OffsetDateTime fechaRecepcion,
		@Schema(description = "Toma en America/Bogota")
		OffsetDateTime fechaHoraToma,
		String observacionesLaboratorio,
		@Schema(description = "Auditoría: creación en America/Bogota")
		OffsetDateTime fechaCreacion,
		@Schema(description = "Auditoría: última actualización en America/Bogota")
		OffsetDateTime fechaActualizacion) {

	public static MuestraResponse from(MuestraEntity e) {
		return new MuestraResponse(
				e.getId(),
				e.getNumeroLaboratorio(),
				e.getIdTipoMuestra(),
				e.getTipoMuestraNombre(),
				e.getIdSitioAnatomico(),
				e.getSitioAnatomicoNombre(),
				e.getEstadoNombre(),
				e.getIdColaborador(),
				MicroRMBusinessTime.toOffsetDateTime(e.getFechaRecepcion()),
				MicroRMBusinessTime.toOffsetDateTime(e.getFechaHoraToma()),
				e.getObservacionesLaboratorio(),
				MicroRMBusinessTime.toOffsetDateTime(e.getFechaCreacion()),
				MicroRMBusinessTime.toOffsetDateTime(e.getFechaActualizacion()));
	}

	public static MuestraResponse fromJpa(MuestraJPAEntity jpa) {
		return new MuestraResponse(
				jpa.getIdMuestra(),
				jpa.getNumeroLaboratorio(),
				jpa.getTipoMuestra().getIdTipoMuestra(),
				jpa.getTipoMuestra().getNombre(),
				jpa.getSitioAnatomico().getIdSitioAnatomico(),
				jpa.getSitioAnatomico().getNombre(),
				jpa.getEstado().getNombre(),
				jpa.getColaborador().getIdColaborador(),
				MicroRMBusinessTime.toOffsetDateTime(jpa.getFechaRecepcion()),
				MicroRMBusinessTime.toOffsetDateTime(jpa.getFechaHoraToma()),
				jpa.getObservacionesLaboratorio(),
				MicroRMBusinessTime.toOffsetDateTime(jpa.getFechaCreacion()),
				MicroRMBusinessTime.toOffsetDateTime(jpa.getFechaActualizacion()));
	}
}
