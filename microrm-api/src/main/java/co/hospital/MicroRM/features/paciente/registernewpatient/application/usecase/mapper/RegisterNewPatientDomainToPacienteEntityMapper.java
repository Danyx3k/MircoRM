package co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.mapper;

import co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.RegisterNewPatientDomain;
import co.hospital.MicroRM.infrastructure.persistence.entity.PacienteEntity;
import co.hospital.MicroRM.infrastructure.persistence.query.MicrolabCatalogResolver;
import org.springframework.stereotype.Component;

@Component
public class RegisterNewPatientDomainToPacienteEntityMapper {

	private final MicrolabCatalogResolver catalogResolver;

	public RegisterNewPatientDomainToPacienteEntityMapper(MicrolabCatalogResolver catalogResolver) {
		this.catalogResolver = catalogResolver;
	}

	public PacienteEntity toEntity(RegisterNewPatientDomain data) {
		PacienteEntity entity = new PacienteEntity();
		entity.setId(data.getId());
		entity.setNumeroIdentificacion(data.getNumeroIdentificacion());
		entity.setIdTipoDocumento(catalogResolver.resolveTipoDocumento(data.getCodigoTipoDocumento()));
		entity.setIdSexo(catalogResolver.resolveSexo(data.getSexo()));
		entity.setIdEps(catalogResolver.resolveEps(data.getCodigoEps()));
		entity.setNombre(data.getNombre());
		entity.setApellido(data.getApellido());
		entity.setFechaNacimiento(data.getFechaNacimiento());
		entity.setCelular(data.getCelular());
		entity.setCorreo(data.getCorreo());
		entity.setObservacionClinica(data.getObservacionClinica());
		return entity;
	}
}
