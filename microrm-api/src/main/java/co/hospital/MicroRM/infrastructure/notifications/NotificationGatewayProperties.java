package co.hospital.MicroRM.infrastructure.notifications;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades del <em>notification gateway</em> (envío vía SMTP SendGrid).
 * <p>
 * En SendGrid: <strong>Settings → API Keys</strong> para la clave SMTP; el usuario SMTP suele ser el literal
 * {@code apikey}. El remitente debe estar verificado en SendGrid.
 */
@ConfigurationProperties(prefix = "app.microrm.notifications")
public class NotificationGatewayProperties {

	private boolean enabled;
	/** Dirección From verificada en SendGrid (p. ej. noreply@fundacion.org). */
	private String fromEmail = "";
	/**
	 * Destinatario(s) fijos para avisos de nueva muestra (correos separados por coma).
	 * Si está vacío y el paciente tiene correo en ficha, se usa ese.
	 */
	private String muestraNotifyTo = "";
	private SendGrid sendgrid = new SendGrid();

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getFromEmail() {
		return fromEmail;
	}

	public void setFromEmail(String fromEmail) {
		this.fromEmail = fromEmail;
	}

	public String getMuestraNotifyTo() {
		return muestraNotifyTo;
	}

	public void setMuestraNotifyTo(String muestraNotifyTo) {
		this.muestraNotifyTo = muestraNotifyTo;
	}

	public SendGrid getSendgrid() {
		return sendgrid;
	}

	public void setSendgrid(SendGrid sendgrid) {
		this.sendgrid = sendgrid;
	}

	public static class SendGrid {

		private String smtpHost = "smtp.sendgrid.net";
		private int smtpPort = 587;
		/** SendGrid SMTP username: suele ser el literal {@code apikey}. */
		private String smtpLogin = "apikey";
		/** Contraseña SMTP = API Key de SendGrid (permiso Mail Send). */
		private String apiKey = "";

		public String getSmtpHost() {
			return smtpHost;
		}

		public void setSmtpHost(String smtpHost) {
			this.smtpHost = smtpHost;
		}

		public int getSmtpPort() {
			return smtpPort;
		}

		public void setSmtpPort(int smtpPort) {
			this.smtpPort = smtpPort;
		}

		public String getSmtpLogin() {
			return smtpLogin;
		}

		public void setSmtpLogin(String smtpLogin) {
			this.smtpLogin = smtpLogin;
		}

		public String getApiKey() {
			return apiKey;
		}

		public void setApiKey(String apiKey) {
			this.apiKey = apiKey;
		}
	}
}
