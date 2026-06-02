package co.hospital.MicroRM.features.paciente.application.usecase.mapper;

/**
 * Contrato base dominio ↔ entidad de persistencia (UcoParking / hexagonal).
 */
public interface MapperDomain<D, E> {

	E toEntity(D domain);

	D toDomain(E entity);
}
