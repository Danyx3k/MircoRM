package co.hospital.MicroRM.infrastructure.notifications;

import java.util.List;

/**
 * Puerta de enlace de notificaciones (correo transaccional). Implementación por defecto: SendGrid SMTP.
 */
public interface NotificationGateway {

	/**
	 * Envía un correo en texto plano a uno o más destinatarios (mismo asunto y cuerpo).
	 *
	 * @param to      destinatarios (no vacío)
	 * @param subject asunto
	 * @param text    cuerpo
	 */
	void sendPlainText(List<String> to, String subject, String text);
}
