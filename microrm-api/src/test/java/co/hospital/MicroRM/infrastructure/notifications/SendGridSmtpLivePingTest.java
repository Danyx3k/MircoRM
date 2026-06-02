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
 * Prueba real contra el relay SMTP de SendGrid (no se ejecuta en CI por defecto).
 * <p>
 * Uso (PowerShell, desde la raíz del repo MicroRM):
 * <pre>
 *   $env:SENDGRID_SMTP_INTEGRATION_TEST = 'true'
 *   $env:SENDGRID_SMTP_TEST_TO = 'tu-correo@ejemplo.com'   # destino del ping
 *   cd microrm-api; mvn test -Dtest=SendGridSmtpLivePingTest
 * </pre>
 * Variables: {@code SENDGRID_SMTP_LOGIN} (p. ej. {@code apikey}), {@code SENDGRID_API_KEY},
 * {@code NOTIFICATIONS_FROM_EMAIL}; opcionalmente {@code SENDGRID_SMTP_HOST}, {@code SENDGRID_SMTP_PORT}.
 * Si no defines {@code SENDGRID_SMTP_TEST_TO}, se usa el primer correo de {@code NOTIFICATIONS_MUESTRA_NOTIFY_TO}.
 */
@EnabledIfEnvironmentVariable(named = "SENDGRID_SMTP_INTEGRATION_TEST", matches = "(?i)true|1|yes")
class SendGridSmtpLivePingTest {

	@Test
	void sendPingEmailThroughSendGridSmtp() {
		String login = System.getenv("SENDGRID_SMTP_LOGIN");
		String key = System.getenv("SENDGRID_API_KEY");
		String from = System.getenv("NOTIFICATIONS_FROM_EMAIL");
		String to = firstRecipient(System.getenv("SENDGRID_SMTP_TEST_TO"), System.getenv("NOTIFICATIONS_MUESTRA_NOTIFY_TO"));

		Assumptions.assumeTrue(StringUtils.hasText(login), "Defina SENDGRID_SMTP_LOGIN (p. ej. apikey).");
		Assumptions.assumeTrue(StringUtils.hasText(key), "Defina SENDGRID_API_KEY.");
		Assumptions.assumeTrue(StringUtils.hasText(from), "Defina NOTIFICATIONS_FROM_EMAIL (remitente verificado en SendGrid).");
		Assumptions.assumeTrue(StringUtils.hasText(to), "Defina SENDGRID_SMTP_TEST_TO o NOTIFICATIONS_MUESTRA_NOTIFY_TO con al menos un correo.");

		String host = StringUtils.hasText(System.getenv("SENDGRID_SMTP_HOST"))
				? System.getenv("SENDGRID_SMTP_HOST").trim()
				: "smtp.sendgrid.net";
		int port = 587;
		String portEnv = System.getenv("SENDGRID_SMTP_PORT");
		if (StringUtils.hasText(portEnv)) {
			port = Integer.parseInt(portEnv.trim());
		}

		NotificationGatewayProperties props = new NotificationGatewayProperties();
		props.setFromEmail(from.trim());
		props.getSendgrid().setSmtpHost(host);
		props.getSendgrid().setSmtpPort(port);
		props.getSendgrid().setSmtpLogin(login.trim());
		props.getSendgrid().setApiKey(key);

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

		SendGridSmtpNotificationGateway gateway = new SendGridSmtpNotificationGateway(sender, props);
		List<String> recipients = List.of(to.trim());

		assertDoesNotThrow(() -> gateway.sendPlainText(
				recipients,
				"[MicroRM] Prueba SendGrid SMTP",
				"Mensaje de prueba automática (SendGridSmtpLivePingTest). Si lo recibes, el relay SMTP funciona."));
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
