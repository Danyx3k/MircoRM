package co.hospital.MicroRM.infrastructure.notifications;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.util.StringUtils;

/**
 * Prueba real contra el relay SMTP de Brevo (no se ejecuta en CI por defecto).
 * <p>
 * Uso (PowerShell, desde la raíz del repo MicroRM):
 * <pre>
 *   $env:BREVO_SMTP_INTEGRATION_TEST = 'true'
 *   # Cargar docker/.env en el proceso (sin imprimir valores)
 *   $env:BREVO_SMTP_TEST_TO = 'tu-correo@ejemplo.com'   # destino del ping
 *   cd microrm-api; mvn test -Dtest=BrevoSmtpLivePingTest
 * </pre>
 * Variables: {@code BREVO_SMTP_LOGIN}, {@code BREVO_SMTP_KEY}, {@code NOTIFICATIONS_FROM_EMAIL};
 * opcionalmente {@code BREVO_SMTP_HOST}, {@code BREVO_SMTP_PORT}. Si no defines
 * {@code BREVO_SMTP_TEST_TO}, se usa el primer correo de {@code NOTIFICATIONS_MUESTRA_NOTIFY_TO}.
 */
@EnabledIfEnvironmentVariable(named = "BREVO_SMTP_INTEGRATION_TEST", matches = "(?i)true|1|yes")
class BrevoSmtpLivePingTest {

	@Test
	void sendPingEmailThroughBrevoSmtp() {
		String login = System.getenv("BREVO_SMTP_LOGIN");
		String key = System.getenv("BREVO_SMTP_KEY");
		String from = System.getenv("NOTIFICATIONS_FROM_EMAIL");
		String to = firstRecipient(System.getenv("BREVO_SMTP_TEST_TO"), System.getenv("NOTIFICATIONS_MUESTRA_NOTIFY_TO"));

		Assumptions.assumeTrue(StringUtils.hasText(login), "Defina BREVO_SMTP_LOGIN (cargue docker/.env o exporte la variable).");
		Assumptions.assumeTrue(StringUtils.hasText(key), "Defina BREVO_SMTP_KEY.");
		Assumptions.assumeTrue(StringUtils.hasText(from), "Defina NOTIFICATIONS_FROM_EMAIL (remitente verificado en Brevo).");
		Assumptions.assumeTrue(StringUtils.hasText(to), "Defina BREVO_SMTP_TEST_TO o NOTIFICATIONS_MUESTRA_NOTIFY_TO con al menos un correo.");

		String host = StringUtils.hasText(System.getenv("BREVO_SMTP_HOST"))
				? System.getenv("BREVO_SMTP_HOST").trim()
				: "smtp-relay.brevo.com";
		int port = 587;
		String portEnv = System.getenv("BREVO_SMTP_PORT");
		if (StringUtils.hasText(portEnv)) {
			port = Integer.parseInt(portEnv.trim());
		}

		NotificationGatewayProperties props = new NotificationGatewayProperties();
		props.setFromEmail(from.trim());
		props.getBrevo().setSmtpHost(host);
		props.getBrevo().setSmtpPort(port);
		props.getBrevo().setSmtpLogin(login.trim());
		props.getBrevo().setSmtpKey(key);

		JavaMailSenderImpl sender = new JavaMailSenderImpl();
		sender.setHost(host);
		sender.setPort(port);
		sender.setUsername(login.trim());
		sender.setPassword(key);
		Properties p = new Properties();
		p.put("mail.transport.protocol", "smtp");
		p.put("mail.smtp.auth", "true");
		p.put("mail.smtp.starttls.enable", "true");
		p.put("mail.smtp.starttls.required", "true");
		p.put("mail.debug", "false");
		sender.setJavaMailProperties(p);
		sender.setDefaultEncoding(StandardCharsets.UTF_8.name());

		BrevoSmtpNotificationGateway gateway = new BrevoSmtpNotificationGateway(sender, props);
		List<String> recipients = List.of(to.trim());

		assertDoesNotThrow(() -> gateway.sendPlainText(
				recipients,
				"[MicroRM] Prueba Brevo SMTP",
				"Mensaje de prueba automática (BrevoSmtpLivePingTest). Si lo recibes, el relay SMTP funciona."));
	}

	private static String firstRecipient(String explicitTo, String muestraNotifyTo) {
		if (StringUtils.hasText(explicitTo)) {
			return explicitTo.trim();
		}
		if (!StringUtils.hasText(muestraNotifyTo)) {
			return "";
		}
		return Arrays.stream(muestraNotifyTo.split(","))
				.map(String::trim)
				.filter(StringUtils::hasText)
				.findFirst()
				.orElse("");
	}
}
