package co.hospital.MicroRM.infrastructure.notifications;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import co.hospital.MicroRM.config.MicroRMTimeProperties;
import co.hospital.MicroRM.infrastructure.messaging.domain.MuestraRegistradaEvent;
import co.hospital.MicroRM.infrastructure.persistence.entity.MuestraEntity;
import co.hospital.MicroRM.infrastructure.persistence.entity.PacienteEntity;
import co.hospital.MicroRM.infrastructure.persistence.repository.MuestraRepository;
import co.hospital.MicroRM.infrastructure.persistence.repository.PacienteRepository;

@ExtendWith(MockitoExtension.class)
class MuestraRegistradaMailNotifierTest {

	@Mock
	private ObjectProvider<NotificationGateway> notificationGatewayProvider;

	@Mock
	private NotificationGateway notificationGateway;

	@Mock
	private PacienteRepository pacienteRepository;

	@Mock
	private MuestraRepository muestraRepository;

	private NotificationGatewayProperties notificationProps;
	private MicroRMTimeProperties timeProperties;
	private MuestraRegistradaMailNotifier notifier;

	private final UUID idMuestra = UUID.fromString("11111111-1111-1111-1111-111111111111");
	private final UUID idPaciente = UUID.fromString("22222222-2222-2222-2222-222222222222");

	@BeforeEach
	void setUp() {
		notificationProps = new NotificationGatewayProperties();
		timeProperties = new MicroRMTimeProperties("America/Bogota");
		notifier = new MuestraRegistradaMailNotifier(
				notificationGatewayProvider,
				notificationProps,
				pacienteRepository,
				muestraRepository,
				timeProperties);
	}

	@Test
	void cuandoGatewayDesactivado_noEnviaCorreo() {
		when(notificationGatewayProvider.getIfAvailable()).thenReturn(null);
		MuestraRegistradaEvent event = new MuestraRegistradaEvent(idMuestra, idPaciente, "LAB-001");
		notifier.onMuestraRegistrada(event);
		verify(notificationGatewayProvider).getIfAvailable();
		verify(pacienteRepository, never()).findById(org.mockito.ArgumentMatchers.any());
	}

	@Test
	void conDestinatarioLaboratorio_enviaAlCorreoConfigurado() {
		when(notificationGatewayProvider.getIfAvailable()).thenReturn(notificationGateway);
		notificationProps.setMuestraNotifyTo(" lab@hospital.org , otro@hospital.org ");
		PacienteEntity paciente = new PacienteEntity();
		paciente.setNombre("María");
		paciente.setApellido("López");
		paciente.setNumeroIdentificacion("12345");
		when(pacienteRepository.findById(idPaciente)).thenReturn(Optional.of(paciente));
		MuestraEntity muestra = new MuestraEntity();
		muestra.setTipoMuestraNombre("Hemocultivo");
		muestra.setSitioAnatomicoNombre("Sangre periférica");
		when(muestraRepository.findById(idMuestra)).thenReturn(Optional.of(muestra));

		MuestraRegistradaEvent event = new MuestraRegistradaEvent(idMuestra, idPaciente, "LAB-2025-042");
		notifier.onMuestraRegistrada(event);

		verify(notificationGateway).sendPlainText(
				argThat(list -> list.size() == 2
						&& list.contains("lab@hospital.org")
						&& list.contains("otro@hospital.org")),
				argThat(subject -> subject.contains("LAB-2025-042")),
				argThat(body -> body.contains("María")
						&& body.contains("López")
						&& body.contains("12345")
						&& body.contains("Hemocultivo")));
	}

	@Test
	void sinLaboratorioPeroPacienteConCorreo_enviaAlPaciente() {
		when(notificationGatewayProvider.getIfAvailable()).thenReturn(notificationGateway);
		notificationProps.setMuestraNotifyTo("");
		PacienteEntity paciente = new PacienteEntity();
		paciente.setNombre("Juan");
		paciente.setApellido("Pérez");
		paciente.setNumeroIdentificacion("987");
		paciente.setCorreo(" paciente@correo.com ");
		when(pacienteRepository.findById(idPaciente)).thenReturn(Optional.of(paciente));
		when(muestraRepository.findById(idMuestra)).thenReturn(Optional.empty());

		MuestraRegistradaEvent event = new MuestraRegistradaEvent(idMuestra, idPaciente, "LAB-99");
		notifier.onMuestraRegistrada(event);

		verify(notificationGateway).sendPlainText(
				argThat(list -> list.equals(List.of("paciente@correo.com"))),
				anyString(),
				anyString());
	}

	@Test
	void sinDestinatario_noLlamaAlGateway() {
		when(notificationGatewayProvider.getIfAvailable()).thenReturn(notificationGateway);
		notificationProps.setMuestraNotifyTo("");
		PacienteEntity paciente = new PacienteEntity();
		paciente.setCorreo(null);
		when(pacienteRepository.findById(idPaciente)).thenReturn(Optional.of(paciente));

		MuestraRegistradaEvent event = new MuestraRegistradaEvent(idMuestra, idPaciente, "LAB-X");
		notifier.onMuestraRegistrada(event);

		verify(notificationGateway, never()).sendPlainText(anyList(), anyString(), anyString());
	}
}
