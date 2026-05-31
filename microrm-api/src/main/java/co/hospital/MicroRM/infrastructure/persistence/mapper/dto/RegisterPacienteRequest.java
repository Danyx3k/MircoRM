package co.hospital.MicroRM.infrastructure.persistence.mapper.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Registro de paciente alineado con {@code microlab.paciente}.
 * Validación de negocio adicional (correo .com/.co, duplicado de documento) en {@code ValidateRegisterNewPatient}.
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
