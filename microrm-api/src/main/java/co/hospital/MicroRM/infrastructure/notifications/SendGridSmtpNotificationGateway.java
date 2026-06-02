package co.hospital.MicroRM.infrastructure.notifications;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.util.StringUtils;

/**
 * Envío de correo a través del SMTP de SendGrid (notification gateway).
 */
public final class SendGridSmtpNotificationGateway implements NotificationGateway {

	private static final Logger log = LoggerFactory.getLogger(SendGridSmtpNotificationGateway.class);

	private final JavaMailSender mailSender;
	private final NotificationGatewayProperties props;

	public SendGridSmtpNotificationGateway(JavaMailSender mailSender, NotificationGatewayProperties props) {
		this.mailSender = mailSender;
		this.props = props;
	}

	@Override
	public void sendPlainText(List<String> to, String subject, String text) {
		if (to == null || to.isEmpty()) {
			throw new IllegalArgumentException("Debe indicarse al menos un destinatario.");
		}
		List<String> recipients = new ArrayList<>();
		for (String addr : to) {
			if (StringUtils.hasText(addr)) {
				recipients.add(addr.trim());
			}
		}
		if (recipients.isEmpty()) {
			throw new IllegalArgumentException("Debe indicarse al menos un destinatario.");
		}
		if (!StringUtils.hasText(props.getFromEmail())) {
			throw new IllegalStateException(
					"Configure app.microrm.notifications.from-email / NOTIFICATIONS_FROM_EMAIL (remitente verificado en SendGrid).");
		}
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(props.getFromEmail().trim());
		message.setTo(recipients.toArray(String[]::new));
		message.setSubject(subject != null ? subject : "");
		message.setText(text != null ? text : "");
		try {
			mailSender.send(message);
		} catch (MailException ex) {
			log.error("Fallo al enviar correo vía SendGrid SMTP a={} subject={}", to, subject, ex);
			throw new IllegalStateException("No se pudo enviar el correo de notificación.", ex);
		}
	}
}
