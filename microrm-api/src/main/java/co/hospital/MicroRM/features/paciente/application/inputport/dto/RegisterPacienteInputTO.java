package co.hospital.MicroRM.features.paciente.application.inputport.dto;

import java.time.LocalDate;

/**
 * DTO de entrada del caso de uso (capa aplicación). Se obtiene desde el request HTTP vía {@code RegisterPacienteRequestMapper}.
 */
public record RegisterPacienteInputTO(
		String numeroIdentificacion,
		String nombre,
		String apellido,
		LocalDate fechaNacimiento,
		String codigoTipoDocumento,
		String sexo,
		String codigoEps,
		String celular,
		String correo,
		String observacionClinica) {
}
