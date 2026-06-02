package co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.mapper;

import co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.RegisterNewPatientDomain;
import co.hospital.MicroRM.infrastructure.persistence.entity.PacienteEntity;
import co.hospital.MicroRM.infrastructure.persistence.query.MicrolabCatalogResolver;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

/**
 * Mapeo dominio → entidad de persistencia con MapStruct. Los UUID de catálogo se resuelven vía
 * {@link MicrolabCatalogResolver} pasado en cada invocación ({@link Context}).
 */
@Mapper(componentModel = "spring")
public interface RegisterNewPatientDomainToPacienteEntityMapper {

	@Mapping(target = "idTipoDocumento", source = "codigoTipoDocumento", qualifiedByName = "mapTipoDocumento")
	@Mapping(target = "idSexo", source = "sexo", qualifiedByName = "mapSexo")
	@Mapping(target = "idEps", source = "codigoEps", qualifiedByName = "mapEps")
	@Mapping(target = "fechaCreacion", ignore = true)
	@Mapping(target = "fechaActualizacion", ignore = true)
	PacienteEntity toEntity(RegisterNewPatientDomain data, @Context MicrolabCatalogResolver catalogResolver);

	@Named("mapTipoDocumento")
	default UUID mapTipoDocumento(String codigo, @Context MicrolabCatalogResolver catalogResolver) {
		return catalogResolver.resolveTipoDocumento(codigo);
	}

	@Named("mapSexo")
	default UUID mapSexo(String sexo, @Context MicrolabCatalogResolver catalogResolver) {
		return catalogResolver.resolveSexo(sexo);
	}

	@Named("mapEps")
	default UUID mapEps(String codigo, @Context MicrolabCatalogResolver catalogResolver) {
		return catalogResolver.resolveEps(codigo);
	}
}
