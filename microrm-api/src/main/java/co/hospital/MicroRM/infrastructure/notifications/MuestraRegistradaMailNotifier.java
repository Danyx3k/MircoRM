package co.hospital.MicroRM.infrastructure.notifications;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.util.StringUtils;

import co.hospital.MicroRM.config.MicroRMTimeProperties;
import co.hospital.MicroRM.infrastructure.messaging.domain.MuestraRegistradaEvent;
import co.hospital.MicroRM.infrastructure.persistence.entity.MuestraEntity;
import co.hospital.MicroRM.infrastructure.persistence.entity.PacienteEntity;
import co.hospital.MicroRM.infrastructure.persistence.repository.MuestraRepository;
import co.hospital.MicroRM.infrastructure.persistence.repository.PacienteRepository;

/**
 * Tras confirmar el registro de una muestra, envía un correo (SendGrid SMTP) si el notification gateway está activo.
 */
@Component
public class MuestraRegistradaMailNotifier {

	private static final Logger log = LoggerFactory.getLogger(MuestraRegistradaMailNotifier.class);

	private final ObjectProvider<NotificationGateway> notificationGatewayProvider;
	private final NotificationGatewayProperties notificationProps;
	private final PacienteRepository pacienteRepository;
	private final MuestraRepository muestraRepository;
	private final MicroRMTimeProperties timeProperties;

	public MuestraRegistradaMailNotifier(
			ObjectProvider<NotificationGateway> notificationGatewayProvider,
			NotificationGatewayProperties notificationProps,
			PacienteRepository pacienteRepository,
			MuestraRepository muestraRepository,
			MicroRMTimeProperties timeProperties) {
		this.notificationGatewayProvider = notificationGatewayProvider;
		this.notificationProps = notificationProps;
		this.pacienteRepository = pacienteRepository;
		this.muestraRepository = muestraRepository;
		this.timeProperties = timeProperties;
	}

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onMuestraRegistrada(MuestraRegistradaEvent event) {
		NotificationGateway gateway = notificationGatewayProvider.getIfAvailable();
		if (gateway == null) {
			log.info(
					"Correo de nueva muestra no enviado (laboratorio {}): notification gateway inactivo. Defina NOTIFICATIONS_ENABLED=true y SENDGRID_API_KEY (Infisical o docker/.env; ver application.properties spring.config.import).",
					event.numeroLaboratorio());
			return;
		}
		List<String> to = resolveRecipients(event.idPaciente());
		if (to.isEmpty()) {
			log.info(
					"Omitido correo de nueva muestra (laboratorio {}): defina NOTIFICATIONS_MUESTRA_NOTIFY_TO o correo del paciente.",
					event.numeroLaboratorio());
			return;
		}
		PacienteEntity paciente = pacienteRepository.findById(event.idPaciente()).orElse(null);
		MuestraEntity muestra = muestraRepository.findById(event.idMuestra()).orElse(null);
		String subject = "MicroRM — Nueva muestra " + event.numeroLaboratorio();
		String body = buildBody(event, paciente, muestra);
		try {
			gateway.sendPlainText(to, subject, body);
			log.info("Correo de nueva muestra enviado a {} (laboratorio {}).", to, event.numeroLaboratorio());
		} catch (Exception ex) {
			log.error("No se pudo enviar correo de nueva muestra (laboratorio {}): {}", event.numeroLaboratorio(),
					ex.getMessage(), ex);
		}
	}

	private List<String> resolveRecipients(UUID idPaciente) {
		List<String> out = new ArrayList<>();
		if (StringUtils.hasText(notificationProps.getMuestraNotifyTo())) {
			Arrays.stream(notificationProps.getMuestraNotifyTo().split(","))
					.map(String::trim)
					.filter(StringUtils::hasText)
					.forEach(out::add);
		} else {
			pacienteRepository.findById(idPaciente)
					.map(PacienteEntity::getCorreo)
					.filter(StringUtils::hasText)
					.map(String::trim)
					.ifPresent(out::add);
		}
		return out;
	}

	private String buildBody(MuestraRegistradaEvent event, PacienteEntity paciente, MuestraEntity muestra) {
		StringBuilder sb = new StringBuilder();
		sb.append("Se registró una nueva muestra en MicroRM.\n\n");
		sb.append("N.º laboratorio: ").append(event.numeroLaboratorio()).append('\n');
		if (paciente != null) {
			sb.append("Paciente: ")
					.append(nullSafe(paciente.getNombre()))
					.append(' ')
					.append(nullSafe(paciente.getApellido()))
					.append('\n');
			sb.append("Documento: ").append(nullSafe(paciente.getNumeroIdentificacion())).append('\n');
		}
		if (muestra != null) {
			sb.append("Tipo de muestra: ").append(nullSafe(muestra.getTipoMuestraNombre())).append('\n');
			sb.append("Sitio anatómico: ").append(nullSafe(muestra.getSitioAnatomicoNombre())).append('\n');
			sb.append("Fecha y hora de toma: ").append(formatInstant(muestra.getFechaHoraToma())).append('\n');
		}
		sb.append("\nIdentificador de la muestra: ").append(event.idMuestra()).append('\n');
		return sb.toString();
	}

	private static String nullSafe(String s) {
		return s != null ? s : "—";
	}

	private String formatInstant(Instant instant) {
		if (instant == null) {
			return "—";
		}
		ZoneId z = ZoneId.of(timeProperties.businessTimezone());
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm z", Locale.forLanguageTag("es-CO"));
		return fmt.format(instant.atZone(z));
	}
}
