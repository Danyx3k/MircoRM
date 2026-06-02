package co.hospital.MicroRM.features.paciente.updatepatient.application.usecase;

import co.hospital.MicroRM.infrastructure.persistence.entity.PacienteEntity;
import co.hospital.MicroRM.features.paciente.application.inputport.dto.RegisterPacienteInputTO;

import java.util.UUID;

public interface UpdatePacienteUseCase {

	PacienteEntity execute(UUID id, RegisterPacienteInputTO request);
}
