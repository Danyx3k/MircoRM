package co.hospital.MicroRM.infrastructure.controller.paciente.mapper;

import co.hospital.MicroRM.features.paciente.application.inputport.dto.RegisterPacienteInputTO;
import co.hospital.MicroRM.infrastructure.controller.paciente.RegisterPacienteRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RegisterPacienteRequestMapper {

	RegisterPacienteInputTO toInputPort(RegisterPacienteRequest request);
}
