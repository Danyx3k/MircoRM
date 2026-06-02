package co.hospital.MicroRM.infrastructure.controller.muestra.mapper;

import co.hospital.MicroRM.features.muestra.application.inputport.dto.RegisterMuestraInputTO;
import co.hospital.MicroRM.infrastructure.controller.muestra.RegisterMuestraRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RegisterMuestraRequestMapper {

	RegisterMuestraInputTO toInputPort(RegisterMuestraRequest request);
}
