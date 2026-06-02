package co.hospital.MicroRM.infrastructure.notifications;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Properties;

import jakarta.mail.internet.MimeMessage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;

/**
 * SMTP real contra un servidor de prueba en memoria (GreenMail), sin SendGrid ni credenciales reales.
 */
class SendGridSmtpNotificationGatewayGreenMailTest {

	private GreenMail greenMail;

	@BeforeEach
	void startMailServer() {
		ServerSetup smtp = new ServerSetup(0, "127.0.0.1", ServerSetup.PROTOCOL_SMTP);
		greenMail = new GreenMail(smtp);
		greenMail.start();
		greenMail.setUser("user@localhost", "user", "secret");
	}

	@AfterEach
	void stopMailServer() {
		if (greenMail != null) {
			greenMail.stop();
		}
	}

	@Test
	void enviaCorreoTextoPlano() throws Exception {
		int port = greenMail.getSmtp().getPort();

		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		mailSender.setHost("127.0.0.1");
		mailSender.setPort(port);
		mailSender.setUsername("user");
		mailSender.setPassword("secret");
		Properties p = new Properties();
		p.put("mail.transport.protocol", "smtp");
		p.put("mail.smtp.auth", "true");
		p.put("mail.smtp.starttls.enable", "false");
		p.put("mail.debug", "false");
		mailSender.setJavaMailProperties(p);

		greenMail.setUser("user@localhost", "user", "secret");

		NotificationGatewayProperties props = new NotificationGatewayProperties();
		props.setFromEmail("microrm@test.local");
		props.getSendgrid().setSmtpHost("127.0.0.1");
		props.getSendgrid().setSmtpPort(port);
		props.getSendgrid().setSmtpLogin("user");
		props.getSendgrid().setApiKey("secret");

		SendGridSmtpNotificationGateway gateway = new SendGridSmtpNotificationGateway(mailSender, props);
		gateway.sendPlainText(List.of("destino@test.local"), "Prueba MicroRM", "Cuerpo de prueba");

		assertThat(greenMail.waitForIncomingEmail(5000, 1)).isTrue();
		MimeMessage[] received = greenMail.getReceivedMessages();
		assertThat(received).hasSize(1);
		assertThat(received[0].getSubject()).isEqualTo("Prueba MicroRM");
		assertThat(String.valueOf(received[0].getContent())).contains("Cuerpo de prueba");
	}
}
