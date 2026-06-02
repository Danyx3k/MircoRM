package co.hospital.MicroRM.features.paciente.registernewpatient.application.inputport.mapper;

import co.hospital.MicroRM.features.paciente.application.inputport.dto.RegisterPacienteInputTO;
import co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.RegisterNewPatientDomain;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

/**
 * MapStruct: DTO de aplicación ({@link RegisterPacienteInputTO}) → modelo de dominio del caso de uso.
 * <p>
 * {@code patientIdIfUpdate == null} (alta): se genera un id nuevo. Valor no nulo (actualización): se conserva ese id.
 */
@Mapper(componentModel = "spring")
public interface RegisterPacienteInputToDomainMapper {

	@Mapping(target = "id", expression = "java(patientIdIfUpdate != null ? patientIdIfUpdate : java.util.UUID.randomUUID())")
	@Mapping(target = "numeroIdentificacion", source = "numeroIdentificacion", qualifiedByName = "trimRequired")
	@Mapping(target = "nombre", source = "nombre", qualifiedByName = "trimRequired")
	@Mapping(target = "apellido", source = "apellido", qualifiedByName = "trimRequired")
	@Mapping(target = "fechaNacimiento", source = "fechaNacimiento")
	@Mapping(target = "codigoTipoDocumento", source = "codigoTipoDocumento", qualifiedByName = "trimRequired")
	@Mapping(target = "sexo", source = "sexo", qualifiedByName = "trimRequired")
	@Mapping(target = "codigoEps", source = "codigoEps", qualifiedByName = "trimRequired")
	@Mapping(target = "celular", source = "celular", qualifiedByName = "trimOptionalEmptyToNull")
	@Mapping(target = "correo", source = "correo", qualifiedByName = "trimOptionalEmptyToNull")
	@Mapping(target = "observacionClinica", source = "observacionClinica", qualifiedByName = "trimOptionalEmptyToNull")
	RegisterNewPatientDomain toDomain(RegisterPacienteInputTO input, @Context UUID patientIdIfUpdate);

	@Named("trimRequired")
	default String trimRequired(String value) {
		return value == null ? null : value.trim();
	}

	@Named("trimOptionalEmptyToNull")
	default String trimOptionalEmptyToNull(String value) {
		if (value == null) {
			return null;
		}
		String t = value.trim();
		return t.isEmpty() ? null : t;
	}
}
