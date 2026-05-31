package co.hospital.MicroRM.infrastructure.notifications;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades del <em>notification gateway</em> (envío vía Brevo SMTP relay).
 * <p>
 * En Brevo: <strong>SMTP &amp; API</strong> → generar usuario/clave SMTP; el remitente debe estar
 * verificado en <strong>Senders</strong>.
 */
@ConfigurationProperties(prefix = "app.microrm.notifications")
public class NotificationGatewayProperties {

	private boolean enabled;
	/** Dirección From verificada en Brevo (p. ej. noreply@fundacion.org). */
	private String fromEmail = "";
	/**
	 * Destinatario(s) fijos para avisos de nueva muestra (correos separados por coma).
	 * Si está vacío y el paciente tiene correo en ficha, se usa ese.
	 */
	private String muestraNotifyTo = "";
	private Brevo brevo = new Brevo();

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

	public Brevo getBrevo() {
		return brevo;
	}

	public void setBrevo(Brevo brevo) {
		this.brevo = brevo;
	}

	public static class Brevo {

		private String smtpHost = "smtp-relay.brevo.com";
		private int smtpPort = 587;
		/** Usuario SMTP que muestra Brevo (suele ser un correo o identificador SMTP). */
		private String smtpLogin = "";
		/** Clave SMTP (no confundir con la API key REST xkeysib-… salvo que Brevo unifique). */
		private String smtpKey = "";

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

		public String getSmtpKey() {
			return smtpKey;
		}

		public void setSmtpKey(String smtpKey) {
			this.smtpKey = smtpKey;
		}
	}
}
