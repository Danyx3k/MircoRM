package co.hospital.MicroRM.infrastructure.controller.paciente;

import java.util.UUID;

public record PacienteResumenResponse(
		UUID id,
		String numeroIdentificacion,
		String nombre,
		String apellido) {
}
