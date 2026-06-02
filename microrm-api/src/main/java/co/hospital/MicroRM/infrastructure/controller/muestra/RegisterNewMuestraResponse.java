package co.hospital.MicroRM.infrastructure.controller.muestra;

import java.util.UUID;

public record RegisterNewMuestraResponse(String codigo, String mensaje, UUID idMuestra) {
}
