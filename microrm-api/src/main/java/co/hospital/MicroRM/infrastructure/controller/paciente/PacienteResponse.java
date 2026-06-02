package co.hospital.MicroRM.infrastructure.controller.paciente;

import co.hospital.MicroRM.crossscutting.helper.PacienteEdadCalculator;
import co.hospital.MicroRM.crossscutting.time.MicroRMBusinessTime;
import co.hospital.MicroRM.infrastructure.persistence.entity.PacienteEntity;
import co.hospital.MicroRM.infrastructure.persistence.sql.entity.PacienteJPAEntity;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(description = "Paciente (lectura)")
public record PacienteResponse(
		UUID id,
		String numeroIdentificacion,
		String codigoTipoDocumento,
		String nombre,
		String apellido,
		LocalDate fechaNacimiento,
		Integer edad,
		String sexo,
		String codigoEps,
		String celular,
		String correo,
		String observacionClinica,
		@Schema(description = "Auditoría: creación en America/Bogota")
		OffsetDateTime fechaCreacion,
		@Schema(description = "Auditoría: última actualización en America/Bogota")
		OffsetDateTime fechaActualizacion) {

	public static PacienteResponse from(PacienteEntity e, Clock clock) {
		return new PacienteResponse(
				e.getId(),
				e.getNumeroIdentificacion(),
				null,
				e.getNombre(),
				e.getApellido(),
				e.getFechaNacimiento(),
				PacienteEdadCalculator.edadEnAnios(e.getFechaNacimiento(), clock),
				null,
				null,
				e.getCelular(),
				e.getCorreo(),
				e.getObservacionClinica(),
				MicroRMBusinessTime.toOffsetDateTime(e.getFechaCreacion()),
				MicroRMBusinessTime.toOffsetDateTime(e.getFechaActualizacion()));
	}

	public static PacienteResponse fromJpa(PacienteJPAEntity jpa, Clock clock) {
		LocalDate fechaNacimiento = jpa.getFechaNacimiento();
		return new PacienteResponse(
				jpa.getIdPaciente(),
				jpa.getNumeroIdentificacion(),
				jpa.getTipoDocumento().getCodigo(),
				jpa.getNombre(),
				jpa.getApellido(),
				fechaNacimiento,
				PacienteEdadCalculator.edadEnAnios(fechaNacimiento, clock),
				jpa.getSexo().getNombre(),
				jpa.getEps().getCodigo(),
				jpa.getCelular(),
				jpa.getCorreo(),
				jpa.getObservacionClinica(),
				MicroRMBusinessTime.toOffsetDateTime(jpa.getFechaCreacion()),
				MicroRMBusinessTime.toOffsetDateTime(jpa.getFechaActualizacion()));
	}
}
