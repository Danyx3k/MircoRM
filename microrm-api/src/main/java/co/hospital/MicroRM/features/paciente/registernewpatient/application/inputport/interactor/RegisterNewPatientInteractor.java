package co.hospital.MicroRM.features.paciente.registernewpatient.application.inputport.interactor;

import co.hospital.MicroRM.features.paciente.application.inputport.dto.RegisterPacienteInputTO;
import co.hospital.MicroRM.features.paciente.registernewpatient.application.inputport.RegisterNewPatientInputPort;
import co.hospital.MicroRM.features.paciente.registernewpatient.application.inputport.mapper.RegisterPacienteInputToDomainMapper;
import co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.RegisterNewPatientDomain;
import co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.domain.RegisterNewPatientUseCase;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RegisterNewPatientInteractor implements RegisterNewPatientInputPort {

	private final RegisterNewPatientUseCase useCase;
	private final RegisterPacienteInputToDomainMapper inputToDomainMapper;

	public RegisterNewPatientInteractor(
			RegisterNewPatientUseCase useCase,
			RegisterPacienteInputToDomainMapper inputToDomainMapper) {
		this.useCase = useCase;
		this.inputToDomainMapper = inputToDomainMapper;
	}

	@Override
	public UUID execute(RegisterPacienteInputTO data) {
		RegisterNewPatientDomain domain = inputToDomainMapper.toDomain(data, null);
		return useCase.execute(domain);
	}
}
