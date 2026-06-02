package co.hospital.MicroRM.infrastructure.persistence.mapper;

/**
 * Contrato base para mapeos entidad de dominio ↔ entidad JPA (MapStruct), alineado al arquetipo UcoParking.
 */
public interface MapperJPA<E, J> {

	J toJPAEntity(E entity);

	E toEntity(J jpaEntity);
}
