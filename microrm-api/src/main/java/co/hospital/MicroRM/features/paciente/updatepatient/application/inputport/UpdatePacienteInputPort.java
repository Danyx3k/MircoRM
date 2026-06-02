package co.hospital.MicroRM.features.paciente.updatepatient.application.inputport;

import co.hospital.MicroRM.infrastructure.persistence.entity.PacienteEntity;
import co.hospital.MicroRM.features.paciente.application.inputport.dto.RegisterPacienteInputTO;

import java.util.UUID;

public interface UpdatePacienteInputPort {

	PacienteEntity execute(UUID id, RegisterPacienteInputTO request);
}
