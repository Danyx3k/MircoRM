package co.hospital.MicroRM.features.paciente.registernewpatient.application.inputport;

import co.hospital.MicroRM.application.inputport.InputPort;
import co.hospital.MicroRM.features.paciente.application.inputport.dto.RegisterPacienteInputTO;

import java.util.UUID;

public interface RegisterNewPatientInputPort extends InputPort<RegisterPacienteInputTO, UUID> {
}
