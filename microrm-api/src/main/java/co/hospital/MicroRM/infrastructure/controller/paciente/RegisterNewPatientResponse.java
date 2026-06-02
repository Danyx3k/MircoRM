package co.hospital.MicroRM.infrastructure.controller.paciente;

import java.util.UUID;

public record RegisterNewPatientResponse(String codigo, String mensaje, UUID idPaciente) {
}
