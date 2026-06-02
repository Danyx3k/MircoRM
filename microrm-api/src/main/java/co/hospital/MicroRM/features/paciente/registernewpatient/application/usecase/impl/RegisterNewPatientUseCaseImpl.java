package co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.impl;

import co.hospital.MicroRM.crossscutting.exception.MicroRMException;
import co.hospital.MicroRM.crossscutting.messagescatalog.MessagesEnum;
import co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.RegisterNewPatientDomain;
import co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.domain.RegisterNewPatientUseCase;
import co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.domain.validator.ValidateRegisterNewPatient;
import co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.mapper.RegisterNewPatientDomainToPacienteEntityMapper;
import co.hospital.MicroRM.infrastructure.persistence.entity.PacienteEntity;
import co.hospital.MicroRM.infrastructure.messaging.domain.PacienteRegistradoEvent;
import co.hospital.MicroRM.infrastructure.persistence.query.MicrolabCatalogResolver;
import co.hospital.MicroRM.infrastructure.persistence.repository.PacienteRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegisterNewPatientUseCaseImpl implements RegisterNewPatientUseCase {

	private final PacienteRepository pacienteRepository;
	private final ValidateRegisterNewPatient validateRegisterNewPatient;
	private final RegisterNewPatientDomainToPacienteEntityMapper domainToPacienteEntityMapper;
	private final MicrolabCatalogResolver microlabCatalogResolver;
	private final ApplicationEventPublisher applicationEventPublisher;

	public RegisterNewPatientUseCaseImpl(
			PacienteRepository pacienteRepository,
			ValidateRegisterNewPatient validateRegisterNewPatient,
			RegisterNewPatientDomainToPacienteEntityMapper domainToPacienteEntityMapper,
			MicrolabCatalogResolver microlabCatalogResolver,
			ApplicationEventPublisher applicationEventPublisher) {
		this.pacienteRepository = pacienteRepository;
		this.validateRegisterNewPatient = validateRegisterNewPatient;
		this.domainToPacienteEntityMapper = domainToPacienteEntityMapper;
		this.microlabCatalogResolver = microlabCatalogResolver;
		this.applicationEventPublisher = applicationEventPublisher;
	}

	@Override
	@Transactional
	public UUID execute(RegisterNewPatientDomain data) {
		validateRegisterNewPatient.validate(data);
		if (pacienteRepository.existsByNumeroIdentificacionIgnoreCase(data.getNumeroIdentificacion())) {
			throw MicroRMException.of(MessagesEnum.PACIENTE_IDENTIFICACION_DUPLICADA);
		}
		PacienteEntity entity = domainToPacienteEntityMapper.toEntity(data, microlabCatalogResolver);
		pacienteRepository.create(entity);
		applicationEventPublisher.publishEvent(
				new PacienteRegistradoEvent(data.getId(), data.getNumeroIdentificacion()));
		return data.getId();
	}

}
