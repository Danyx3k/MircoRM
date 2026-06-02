package co.hospital.MicroRM.infrastructure.controller.paciente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Cuerpo HTTP para registro/actualización de paciente (capa presentación), alineado con UcoParking {@code RegisterNewStudentRequest}.
 */
public record RegisterPacienteRequest(
		@NotBlank @Size(max = 20) String numeroIdentificacion,
		@NotBlank @Size(min = 1, max = 20) String nombre,
		@NotBlank @Size(min = 1, max = 20) String apellido,
		@NotNull @PastOrPresent LocalDate fechaNacimiento,
		@NotBlank @Size(max = 10) String codigoTipoDocumento,
		@NotBlank @Size(max = 100) String sexo,
		@NotBlank @Size(max = 10) String codigoEps,
		@Size(max = 15) String celular,
		@Size(max = 100) String correo,
		@Size(max = 100) String observacionClinica) {
}
