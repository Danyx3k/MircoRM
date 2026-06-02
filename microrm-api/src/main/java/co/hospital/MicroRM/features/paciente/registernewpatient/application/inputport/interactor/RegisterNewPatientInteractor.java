package co.hospital.MicroRM.features.paciente.registernewpatient.application.inputport.interactor;

import co.hospital.MicroRM.features.paciente.registernewpatient.application.inputport.RegisterNewPatientInputPort;
import co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.RegisterNewPatientDomain;
import co.hospital.MicroRM.features.paciente.registernewpatient.application.usecase.domain.RegisterNewPatientUseCase;
import co.hospital.MicroRM.features.paciente.application.inputport.dto.RegisterPacienteInputTO;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RegisterNewPatientInteractor implements RegisterNewPatientInputPort {

	private final RegisterNewPatientUseCase useCase;

	public RegisterNewPatientInteractor(RegisterNewPatientUseCase useCase) {
		this.useCase = useCase;
	}

	@Override
	public UUID execute(RegisterPacienteInputTO data) {
		RegisterNewPatientDomain domain = RegisterNewPatientDomain.from(data);
		return useCase.execute(domain);
	}
}
