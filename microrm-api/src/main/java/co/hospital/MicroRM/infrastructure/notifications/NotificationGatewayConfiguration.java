package co.hospital.MicroRM.infrastructure.notifications;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.util.StringUtils;

@Configuration
@EnableConfigurationProperties(NotificationGatewayProperties.class)
public class NotificationGatewayConfiguration {

	@Bean(name = "notificationGatewayMailSender")
	@ConditionalOnProperty(prefix = "app.microrm.notifications", name = "enabled", havingValue = "true")
	public JavaMailSender notificationGatewayMailSender(NotificationGatewayProperties props) {
		NotificationGatewayProperties.Brevo b = props.getBrevo();
		if (!StringUtils.hasText(b.getSmtpLogin())) {
			throw new IllegalStateException(
					"Con app.microrm.notifications.enabled=true debe definirse BREVO_SMTP_LOGIN / app.microrm.notifications.brevo.smtp-login.");
		}
		if (!StringUtils.hasText(b.getSmtpKey())) {
			throw new IllegalStateException(
					"Con app.microrm.notifications.enabled=true debe definirse BREVO_SMTP_KEY / app.microrm.notifications.brevo.smtp-key.");
		}
		JavaMailSenderImpl sender = new JavaMailSenderImpl();
		sender.setHost(b.getSmtpHost().trim());
		sender.setPort(b.getSmtpPort());
		sender.setUsername(b.getSmtpLogin().trim());
		sender.setPassword(b.getSmtpKey());
		Properties p = new Properties();
		p.put("mail.transport.protocol", "smtp");
		p.put("mail.smtp.auth", "true");
		p.put("mail.smtp.starttls.enable", "true");
		p.put("mail.smtp.starttls.required", "true");
		p.put("mail.debug", "false");
		sender.setJavaMailProperties(p);
		sender.setDefaultEncoding(StandardCharsets.UTF_8.name());
		return sender;
	}

	@Bean
	@ConditionalOnBean(name = "notificationGatewayMailSender")
	public NotificationGateway notificationGateway(
			@Qualifier("notificationGatewayMailSender") JavaMailSender notificationGatewayMailSender,
			NotificationGatewayProperties props) {
		return new BrevoSmtpNotificationGateway(notificationGatewayMailSender, props);
	}
}
